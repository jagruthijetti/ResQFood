import { chromium } from "playwright";
import { createServer } from "vite";
import { spawn, execFileSync } from "node:child_process";
import { randomUUID } from "node:crypto";
import { existsSync } from "node:fs";
import { createInterface } from "node:readline";
import assert from "node:assert/strict";
import { once } from "node:events";

const id = randomUUID().slice(0, 8),
  password = randomUUID(),
  adminEmail = "admin-" + id + "@example.test";
const errors = [];
let app, server, browser;
const base = "http://localhost:5173";
const click = (p, name) => p.getByRole("button", { name, exact: true }).click();
const text = (p, s) =>
  p
    .getByText(s, { exact: true })
    .and(p.locator(":not(option)"))
    .first()
    .waitFor();
const fill = async (p, values) => {
  for (const [key, value] of Object.entries(values))
    await p.locator('[name="' + key + '"]').fill(value);
};
const theme = (p) =>
  p.evaluate(() => document.documentElement.dataset.theme || "dark");
async function page(width = 1440, reduced = false) {
  const p = await browser.newPage({
    viewport: { width, height: 900 },
    colorScheme: "light",
    reducedMotion: reduced ? "reduce" : "no-preference",
  });
  p.setDefaultTimeout(26000);
  p.on("pageerror", (e) => errors.push("script " + e.name));
  p.on("console", (msg) => {
    if (
      msg.type() === "error" &&
      !msg.text().startsWith("Failed to load resource:")
    )
      errors.push("console error");
  });
  p.on("requestfailed", (req) => {
    if (!req.failure()?.errorText.includes("ABORTED"))
      errors.push("network " + new URL(req.url()).pathname);
  });
  p.on("response", (res) => {
    const path = new URL(res.url()).pathname;
    if (path.startsWith("/api/") && res.request().method() === "POST")
      console.log(path, res.status());
    if (
      res.status() >= 400 &&
      !(res.status() === 403 && path === "/api/admin/ngos") &&
      !(
        res.status() === 404 &&
        ["/api/ngos/me", "/api/volunteers/me"].includes(path)
      ) &&
      !(res.status() === 401 && path === "/api/auth/login")
    )
      errors.push(path + " " + res.status());
  });
  return p;
}
async function layout(p, name) {
  await p.evaluate(() => document.fonts.ready);
  assert(
    await p.evaluate(() => document.documentElement.scrollWidth <= innerWidth),
  );
  await p.screenshot({ path: "../target/" + name + ".png" });
}
async function publicChecks() {
  const p = await page();
  await p.goto(base);
  await p.locator("h1").waitFor();
  assert.equal(await theme(p), "dark");
  await p.mouse.move(180, 360);
  await layout(p, "desktop");
  console.log(
    "WebGL canvas initialized:",
    await p.locator("canvas").evaluate((c) => c.width > 300),
  );
  await click(p, "Switch theme");
  assert.equal(await theme(p), "light");
  await p.reload();
  await p.locator("h1").waitFor();
  assert.equal(await theme(p), "light");
  await layout(p, "day");
  await p.locator(".hero a.button").click();
  await p.waitForURL("**/#how");
  await p.locator("header a.primary").click();
  await p.waitForURL("**/signup");
  await fill(p, { name: "Preserved" });
  await click(p, "Switch theme");
  assert.equal(await p.locator("[name=name]").inputValue(), "Preserved");
  await click(p, "Sign up");
  assert((await p.locator("input:invalid").count()) > 0);
  await p.goto(base + "/donor/overview");
  await p.waitForURL("**/login");
  await p.evaluate(() => sessionStorage.setItem("access", "malformed"));
  await p.goto(base + "/donor/overview");
  await text(p, "Session expired. Log in again.");
  assert.equal(await p.evaluate(() => sessionStorage.getItem("access")), null);
  await fill(p, { email: "invalid@example.test", password });
  if (app) {
    await click(p, "Log in");
    await text(p, "Invalid email or password");
    console.log("PASS invalid login feedback");
  }
  await p.close();
  for (const w of [375, 768]) {
    const m = await page(w, w === 375);
    if (w === 768)
      await m.addInitScript(() => {
        const original = HTMLCanvasElement.prototype.getContext;
        HTMLCanvasElement.prototype.getContext = function (type, ...args) {
          return type === "webgl" ? null : original.call(this, type, ...args);
        };
      });
    await m.goto(base);
    await m.locator("h1").waitFor();
    await layout(m, "mobile" + w);
    assert.equal(await m.locator("canvas").evaluate((c) => c.width), 300);
    await click(m, "Menu");
    await m.locator('nav a[href="/#about"]').click();
    await m.waitForURL("**/#about");
    await m.locator('footer a[href="/admin/login"]').click();
    await m.waitForURL("**/admin/login");
    await m.close();
  }
  console.log(
    "PASS public, guards, theme persistence, reduced motion, fallback, layouts",
  );
}
async function start() {
  const options = { cwd: "..", encoding: "utf8" };
  const cp = execFileSync(
    "python3",
    [
      "-c",
      `import xml.etree.ElementTree as ET
import pathlib
report=next(pathlib.Path("target/surefire-reports").glob("TEST-*AoopProjectApplicationTests.xml"))
print(ET.parse(report).find('.//property[@name="java.class.path"]').get("value"))`,
    ],
    options,
  ).trim();
  execFileSync(
    "javac",
    [
      "-cp",
      cp,
      "-d",
      "target/test-classes",
      "frontend/tests/BrowserBackend.java",
    ],
    options,
  );
  app = spawn(
    "java",
    [
      "-XX:TieredStopAtLevel=1",
      "-XX:ActiveProcessorCount=2",
      "-Xmx350m",
      "-cp",
      cp,
      "com.aoop.project.BrowserBackend",
    ],
    {
      cwd: "..",
      env: {
        PATH: process.env.PATH,
        HOME: process.env.HOME,
        MONGOD_BINARY: process.env.MONGOD_BINARY,
        ADMIN_EMAIL: adminEmail,
        ADMIN_PASSWORD: password,
        ADMIN_PHONE: "1234567890",
        ADMIN_NAME: "Admin",
      },
    },
  );
  app.stderr.resume();
  const lines = createInterface({ input: app.stdout });
  await new Promise((resolve, reject) => {
    const timer = setTimeout(
      () => reject(Error("Backend startup timeout")),
      120000,
    );
    app.once("exit", () => {
      clearTimeout(timer);
      reject(Error("Backend startup failed. Check ports and mongod."));
    });
    lines.on("line", (l) => {
      if (l === "RESQ_TEST_READY") {
        clearTimeout(timer);
        resolve();
      }
    });
  });
  console.log("Spring Boot ready on isolated MongoDB");
}
try {
  process.env.VITE_API_BASE = "/api";
  server = await createServer({
    server: { port: 5173, strictPort: true, hmr: false },
  });
  await server.listen();
  browser = await chromium.launch({
    executablePath:
      process.env.CHROME_BIN ||
      (existsSync("/usr/bin/google-chrome")
        ? "/usr/bin/google-chrome"
        : undefined),
    args: ["--enable-unsafe-swiftshader"],
  });
  if (!process.argv.includes("--public")) await start();
  if (app) await workflow();
  await publicChecks();
  assert.deepEqual(errors, []);
  console.log("PASS no unexpected browser errors");
} catch (e) {
  console.error(
    "FAIL",
    e.name,
    e.message.split("\n")[0].replaceAll(password, "[redacted]"),
    e.stack
      .split("\n")
      .filter((s) => s.includes("tests.mjs:"))
      .join(" "),
    errors,
  );
  process.exitCode = 1;
} finally {
  await browser?.close();
  await server?.close();
  if (app && app.exitCode === null) {
    const exit = once(app, "exit");
    app.stdin.end();
    await exit;
  }
}

async function workflow() {
  const go = async (p, link) => {
    await p
      .locator("aside")
      .getByRole("link", { name: link, exact: true })
      .click();
    await p.getByRole("heading", { name: link, exact: true }).waitFor();
  };
  async function submit(p, name = "Submit") {
    await click(p, name);
    await p.getByRole("dialog").waitFor({ state: "hidden" });
    await text(p, "Saved successfully");
  }
  async function decide(p, action) {
    await click(p, action);
    await submit(p, "Confirm");
  }
  async function account(role) {
    const p = await page(1260, true),
      email =
        role === "ADMIN"
          ? adminEmail
          : role.toLowerCase() + id + "@example.test";
    if (role === "ADMIN") await p.goto(base + "/admin/login");
    else {
      await p.goto(base + "/signup?role=" + role);
      await p.locator("select").waitFor();
      assert.equal(await p.locator("select").inputValue(), role);
      assert.equal(await p.locator("option").count(), 3);
      await fill(p, {
        name: role + " Tester",
        email,
        password,
        phone: "1234567890",
      });
      await click(p, "Sign up");
      await p.waitForURL("**/login?created");
      await text(p, "Welcome back");
    }
    await fill(p, { email, password });
    await click(p, "Log in");
    await p
      .waitForURL("**/" + role.toLowerCase() + "/overview")
      .catch(async (e) => {
        console.log(
          "Login failure",
          new URL(p.url()).pathname,
          await p.locator("input:invalid").count(),
        );
        throw e;
      });
    await text(
      p,
      "Welcome, " + (role === "ADMIN" ? "Admin" : role + " Tester"),
    );
    await click(p, "Switch theme");
    assert.equal(await theme(p), "light");
    await click(p, "Switch theme");
    assert.equal(await theme(p), "dark");
    console.log("PASS " + role + " sign-in and navigation");
    if (role !== "ADMIN") {
      assert.equal(await p.locator('aside a[href*="/admin/"]').count(), 0);
      const denied = await p.evaluate(
        async () =>
          (
            await fetch("/api/admin/ngos", {
              headers: { Authorization: "Bearer " + sessionStorage.access },
            })
          ).status,
      );
      assert.equal(denied, 403);
    }
    return p;
  }
  const d = await account("DONOR");
  await d.goto(base + "/admin/users");
  await d.waitForURL("**/donor/overview");
  await go(d, "Donations");
  await text(d, "No records yet.");
  const slow = async (route) => {
    await new Promise((resolve) => setTimeout(resolve, 450));
    await route.continue();
  };
  await d.route("**/api/donations", slow);
  await click(d, "Refresh");
  await text(d, "Loading…");
  await text(d, "No records yet.");
  await d.unroute("**/api/donations", slow);
  await click(d, "New donation");
  const date = new Date(Date.now() + 86400000).toISOString().slice(0, 16);
  await fill(d, {
    foodName: "Rice portions",
    description: "Sealed",
    foodType: "Cooked",
    quantity: "0",
    pickupAddress: "Market Road",
    expiryDate: date,
  });
  await click(d, "Submit");
  await d.getByRole("alert").waitFor();
  await fill(d, { quantity: "12" });
  await submit(d);
  await text(d, "AVAILABLE");
  await click(d, "Edit");
  await fill(d, { quantity: "10" });
  await submit(d);
  await d.reload();
  await text(d, "AVAILABLE");
  await layout(d, "donor");
  await click(d, "Details");
  await text(d, "Sealed");
  await click(d, "Close");
  await click(d, "New donation");
  await fill(d, {
    foodName: "Extra portions",
    foodType: "Cooked",
    quantity: "1",
    pickupAddress: "Market Road",
    expiryDate: date,
  });
  await submit(d);
  await d
    .getByRole("row")
    .filter({ hasText: "Extra portions" })
    .getByText("Delete")
    .click();
  await submit(d, "Confirm");
  await text(d, "AVAILABLE");
  assert.equal(await d.locator("tbody tr").count(), 1);
  await d
    .locator('select[aria-label="Filter records"]')
    .selectOption("AVAILABLE");
  const n = await account("NGO"),
    v = await account("VOLUNTEER");
  for (const p of [n, v]) {
    await click(p, "Create profile");
    await fill(p, {
      phone: "1234567890",
      address: "Kitchen Road",
      city: "Pune",
      ...(p === n
        ? {
            contactPerson: "Sam",
            registrationNumber: "REG" + id,
            organizationName: "Community kitchen",
            email: id + "@example.test",
          }
        : { fullName: "Local Courier" }),
    });
    await submit(p);
    await text(p, "PENDING");
  }
  const a = await account("ADMIN");
  await layout(a, "admin");
  for (const name of ["NGOs", "Volunteers"]) {
    await go(a, name);
    await text(a, "PENDING");
    await decide(a, "Approve");
    await text(a, "APPROVED");
  }
  console.log("PASS onboarding, admin verification, server permissions");
  await go(n, "Available food");
  await click(n, "Request food");
  await fill(n, { requestedQuantity: "10", message: "Community meal" });
  await submit(n);
  await go(d, "Requests");
  await text(d, "PENDING");
  await decide(d, "Approve");
  await text(d, "APPROVED");
  await go(v, "Open assignments");
  await text(v, "APPROVED");
  await decide(v, "Set unavailable");
  await text(v, "An approved, available profile is required.");
  await decide(v, "Set available");
  await decide(v, "Accept delivery");
  await go(v, "Deliveries");
  for (const [status, action] of [
    ["ASSIGNED", "Mark picked up"],
    ["PICKED_UP", "Start transit"],
    ["IN_TRANSIT", "Mark delivered"],
  ]) {
    await text(v, status);
    await decide(v, action);
  }
  await v.reload();
  await text(v, "DELIVERED");
  await v.setViewportSize({ width: 375, height: 820 });
  await layout(v, "volunteer");
  await click(v, "Menu");
  await go(v, "Account");
  await text(v, "Local Courier");
  await go(n, "Received food");
  await text(n, "COMPLETED");
  await go(d, "Donations");
  await text(d, "COMPLETED");
  await go(a, "Deliveries");
  await text(a, "DELIVERED");
  await a.locator("input[type=search]").fill("unrelated");
  await text(a, "No matching records.");
  await click(a, "Switch theme");
  await click(a, "Sign out");
  await a.waitForURL("**/admin/login");
  assert.equal(await theme(a), "light");
  assert.equal(await a.evaluate(() => sessionStorage.getItem("access")), null);
  assert.equal((await a.request.get(base + "/api/admin/ngos")).status(), 401);
  await d.evaluate(() => sessionStorage.setItem("access", "malformed"));
  await d.reload();
  await text(d, "Session expired. Log in again.");
  assert.equal(await d.evaluate(() => sessionStorage.getItem("access")), null);
  await n.evaluate(() =>
    sessionStorage.setItem(
      "access",
      "x." + btoa(JSON.stringify({ exp: 100 })) + ".y",
    ),
  );
  await n.reload();
  await text(n, "Session expired. Log in again.");
  assert.equal(await n.evaluate(() => sessionStorage.getItem("access")), null);
  console.log(
    "PASS availability, delete, details, filter and malformed/expired session cleanup",
  );
  console.log(
    "PASS donation → request → approval → assignment → pickup → transit → delivery, receipt history, reload and logout",
  );
}
