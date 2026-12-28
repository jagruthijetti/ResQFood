import { useState, type ReactNode } from "react";
import { Eye, EyeOff } from "lucide-react";
import { label, future, zone } from "../format";
import type { Row } from "../api";
const roles = ["DONOR", "NGO", "VOLUNTEER"];
const choices: Record<string, string[]> = {
  role: roles,
  availability: ["AVAILABLE", "UNAVAILABLE"],
  vehicleType: ["BICYCLE", "MOTORCYCLE", "CAR", "VAN", "NONE"],
};
const lengths: Record<string, number> = {
  description: 2000,
  message: 1000,
  foodType: 80,
  registrationNumber: 80,
  address: 500,
  pickupAddress: 500,
  city: 100,
  foodName: 150,
  organizationName: 150,
};
export function Form({
  fields,
  initial = {},
  submit,
  action,
  children,
}: {
  fields: string;
  initial?: Row;
  submit: (body: Row) => Promise<void>;
  action: string;
  children?: ReactNode;
}) {
  const [show, view] = useState(false),
    [busy, wait] = useState(false),
    [error, fail] = useState("");
  return (
    <form
      onSubmit={async (e) => {
        e.preventDefault();
        if (busy) return;
        const body = Object.fromEntries(new FormData(e.currentTarget)) as Row;
        for (const key in body)
          if (key !== "password") body[key] = body[key].trim();
        if (
          Object.entries(body).some(
            ([k, v]) => !["description", "message"].includes(k) && !v.trim(),
          )
        )
          return fail("Complete all required fields.");
        if (
          body.password &&
          new TextEncoder().encode(body.password).length > 72
        )
          return fail("Password exceeds 72 bytes");
        if (body.expiryDate && !future(body.expiryDate))
          return fail("Choose a future expiry time");
        if (
          (body.requestedQuantity &&
            (+body.requestedQuantity > +initial.quantity ||
              +body.requestedQuantity <= 0)) ||
          (body.quantity && +body.quantity <= 0)
        )
          return fail("Enter a positive quantity within the offer");
        wait(true);
        fail("");
        try {
          await submit(body);
        } catch (e) {
          fail((e as Error).message);
        } finally {
          wait(false);
        }
      }}
    >
      {children}
      {fields
        .split(" ")
        .filter(Boolean)
        .map((k) => (
          <label key={k}>
            {label(k)}
            {["description", "message"].includes(k)
              ? " (optional)"
              : k === "expiryDate"
                ? " (" + zone + ")"
                : ""}
            {choices[k] ? (
              <select name={k} defaultValue={initial[k]}>
                {choices[k].map((v) => (
                  <option key={v}>{v}</option>
                ))}
              </select>
            ) : (
              <input
                name={k}
                autoComplete={
                  k === "password"
                    ? fields.includes("role")
                      ? "new-password"
                      : "current-password"
                    : k === "email"
                      ? "email"
                      : undefined
                }
                inputMode={
                  k === "phone"
                    ? "numeric"
                    : k.toLowerCase().includes("quantity")
                      ? "decimal"
                      : undefined
                }
                defaultValue={
                  k === "expiryDate" ? initial[k]?.slice(0, 16) : initial[k]
                }
                required={!["description", "message"].includes(k)}
                maxLength={lengths[k] || (k === "email" ? 254 : 120)}
                minLength={
                  k === "password" && fields.includes("role") ? 8 : undefined
                }
                type={
                  k === "email"
                    ? "email"
                    : k === "password" && !show
                      ? "password"
                      : k === "expiryDate"
                        ? "datetime-local"
                        : "text"
                }
                pattern={
                  k === "phone"
                    ? "[0-9]{10}"
                    : k.toLowerCase().includes("quantity")
                      ? "[0-9]{1,12}([.][0-9]{1,6})?"
                      : undefined
                }
                placeholder={
                  k === "phone"
                    ? "10 digits"
                    : k === "password" && fields.includes("role")
                      ? "At least 8 characters"
                      : ""
                }
              />
            )}
            {k === "password" && (
              <button
                className="eye"
                type="button"
                aria-label={show ? "Hide password" : "Show password"}
                onClick={() => view(!show)}
              >
                {show ? <EyeOff /> : <Eye />}
              </button>
            )}
          </label>
        ))}
      {error && <p role="alert">{error}</p>}
      <button className="primary" disabled={busy}>
        {busy ? "Please wait…" : action}
      </button>
    </form>
  );
}
