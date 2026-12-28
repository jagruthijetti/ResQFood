import { StrictMode, useState, useEffect, useRef } from "react";
import { createRoot } from "react-dom/client";
import {
  BrowserRouter,
  Routes,
  Route,
  Link,
  NavLink,
  Navigate,
  useNavigate,
  useLocation,
} from "react-router-dom";
import {
  Sun,
  Moon,
  Menu,
  X,
  ArrowRight,
  HeartHandshake,
  Truck,
  PackageOpen,
  Soup,
  ArrowDown,
  LogOut,
} from "lucide-react";
import "@fontsource-variable/manrope";
import ParticleDrift from "./components/ParticleDrift";
import {
  accounts,
  expiresAt,
  expiration,
  restore,
  session,
  modules,
  type User,
} from "./api";
import { home } from "./format";
import { Auth } from "./pages/Auth";
import { Dashboard } from "./pages/Dashboard";
import "./style.css";
const roles = ["DONOR", "NGO", "VOLUNTEER"];
const steps = [
  [
    PackageOpen,
    "Share surplus food",
    "List extra portions, a pickup address and an expiry time.",
    "Donate food",
  ],
  [
    HeartHandshake,
    "Request a donation",
    "Verified NGOs request food for their community. Donors approve a match.",
    "Join as an NGO",
  ],
  [
    Truck,
    "Make the delivery",
    "Collect an approved donation and bring it to the receiving NGO.",
    "Become a volunteer",
  ],
] as const;
function App() {
  const [light, theme] = useState(
    document.documentElement.dataset.theme === "light",
  );
  const [user, set] = useState<User | null>(null),
    [state, status] = useState("loading"),
    [menu, toggle] = useState(false);
  const nav = useNavigate();
  const [expired, markExpired] = useState(false);
  const restoring = useRef(false);
  const { hash, pathname } = useLocation();
  useEffect(() => {
    toggle(false);
    if (!state && hash)
      document.getElementById(hash.slice(1))?.scrollIntoView();
    else if (!hash) window.scrollTo(0, 0);
  }, [pathname, hash, state]);
  function logout(timeout = false) {
    const admin = user?.role === "ADMIN" || pathname.startsWith("/admin/");
    markExpired(timeout);
    session("");
    set(null);
    status("");
    toggle(false);
    nav(admin ? "/admin/login" : "/login", { replace: true });
  }
  async function authenticate(token: string, admin?: boolean) {
    if (!(expiration(token) > Date.now())) {
      session("");
      throw Error("Session expired. Log in again.");
    }
    session(token);
    const me = await accounts.current();
    if (
      !Object.hasOwn(modules, me.role) ||
      (admin !== undefined && admin !== (me.role === "ADMIN"))
    ) {
      session("");
      throw Error("Invalid account type");
    }
    markExpired(false);
    set(me);
    status("");
  }
  useEffect(() => {
    if (restoring.current) return;
    restoring.current = true;
    const token = restore();
    if (!token) {
      status("");
      return;
    }
    authenticate(token).catch(() => {
      if (restore()) status("retry");
      else {
        markExpired(true);
        status("");
      }
    });
  }, []);
  useEffect(() => {
    function end() {
      logout(true);
    }
    window.addEventListener("expired", end);
    const timer = user ? setTimeout(end, expiresAt() - Date.now()) : undefined;
    return () => {
      clearTimeout(timer);
      window.removeEventListener("expired", end);
    };
  }, [user]);
  const brand = (
    <Link className="brand" to="/">
      <Soup />
      ResQ<span>Food</span>
    </Link>
  );
  const switcher = (
    <button
      aria-label="Switch theme"
      className="icon"
      onClick={() => {
        const next = light ? "dark" : "light";
        theme(!light);
        document.documentElement.dataset.theme = next;
        try {
          localStorage.setItem("resqfood-theme", next);
        } catch {
          return;
        }
      }}
    >
      {light ? <Moon /> : <Sun />}
    </button>
  );
  const hamburger = (
    <button
      className="icon mobile"
      aria-label="Menu"
      aria-expanded={menu}
      onClick={() => toggle(!menu)}
    >
      {menu ? <X /> : <Menu />}
    </button>
  );
  if (state)
    return (
      <main className="center">
        {state === "loading" ? (
          "Loading account…"
        ) : (
          <>
            <p>Unable to restore session</p>
            <button onClick={() => location.reload()}>Retry</button>
            <button onClick={() => logout()}>Sign out</button>
          </>
        )}
      </main>
    );
  const dashboard = user && home(user);
  const header = (
    <header>
      {brand}
      <nav className={menu ? "open" : ""} onClick={() => toggle(false)}>
        <NavLink to="/">Home</NavLink>
        <a href="/#how">How it works</a>
        <a href="/#about">About</a>
        <Link className="mobile" to={dashboard || "/signup"}>
          {user ? "Dashboard" : "Get started"}
        </Link>
      </nav>
      {switcher}
      {!user && <Link to="/login">Log in</Link>}
      <Link className="primary" to={dashboard || "/signup"}>
        {user ? "Dashboard" : "Get started"} <ArrowRight />
      </Link>
      {hamburger}
    </header>
  );
  return (
    <Routes>
      <Route
        path="/"
        element={
          <>
            {header}
            <section className="hero" id="home">
              <ParticleDrift
                style={{ position: "absolute", inset: 0, zIndex: -2 }}
                background={light ? "#F7F8FA" : "#030509"}
                baseColor={light ? "#475569" : "#FFFFFF"}
                dotSize={4}
              />
              <small>
                <i /> Community food rescue network
              </small>
              <h1>
                Rescue food.
                <br />
                <em>Feed hope.</em>
              </h1>
              <p>
                ResQFood connects donors, NGOs and volunteers to turn surplus
                food into meals for people who need them.
              </p>
              <div className="row">
                <Link
                  className="primary"
                  to={dashboard || "/signup?role=DONOR"}
                >
                  Donate food <ArrowRight />
                </Link>
                <a className="button" href="#how">
                  How it works <ArrowDown />
                </a>
              </div>
            </section>
            <main id="how">
              <small>How it works</small>
              <h2>From surplus to served</h2>
              <div className="grid">
                {steps.map(([Icon, title, copy, cta], i) => (
                  <article key={title}>
                    <div className="row">
                      <Icon />
                      <b>0{i + 1}</b>
                    </div>
                    <h3>{title}</h3>
                    <p>{copy}</p>
                    <Link to={dashboard || "/signup?role=" + roles[i]}>
                      {cta} <ArrowRight />
                    </Link>
                  </article>
                ))}
              </div>
              <section id="about">
                <small>Our mission</small>
                <h2>Good food deserves a second chance.</h2>
                <p>
                  Surplus meals can go to waste while nearby organizations need
                  food. ResQFood brings listing, approval and delivery into one
                  shared process.
                </p>
              </section>
              <footer>
                {brand}
                <a href="#how">How it works</a>
                <Link to="/admin/login">Admin login</Link>
              </footer>
            </main>
          </>
        }
      />
      {["signup", "login", "admin/login"].map((path) => (
        <Route
          key={path}
          path={path}
          element={
            dashboard ? (
              <Navigate to={dashboard} />
            ) : (
              <>
                {header}
                <Auth
                  key={path}
                  path={path}
                  expired={expired}
                  login={authenticate}
                />
              </>
            )
          }
        />
      ))}
      <Route
        path="/:role/:page"
        element={
          user ? (
            <>
              <header>
                {brand}
                {switcher}
                <Link
                  to={"/" + user.role.toLowerCase() + "/account"}
                  aria-label="My account"
                  className="username"
                >
                  {user.name}
                </Link>
                <button
                  className="icon"
                  aria-label="Sign out"
                  onClick={() => logout()}
                >
                  <LogOut />
                </button>
                {hamburger}
              </header>
              <Dashboard user={user} menu={menu} close={() => toggle(false)} />
            </>
          ) : (
            <Navigate
              to={pathname.startsWith("/admin/") ? "/admin/login" : "/login"}
            />
          )
        }
      />
      <Route
        path="*"
        element={
          <main className="center">
            {switcher}Page not found<Link to="/">Return home</Link>
          </main>
        }
      />
    </Routes>
  );
}
createRoot(document.getElementById("root")!).render(
  <StrictMode>
    <BrowserRouter>
      <App />
    </BrowserRouter>
  </StrictMode>,
);
