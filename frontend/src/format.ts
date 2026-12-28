import type { Row, User } from "./api";
export const label = (s: string) =>
  (
    ({
      available: "Available food",
      received: "Received food",
      assignments: "Open assignments",
      ngos: "NGOs",
      ngoId: "NGO ID",
      id: "ID",
    }) as Row
  )[s] ||
  s
    .replace(/([A-Z])/g, " $1")
    .replace(/^./, (c) => c.toUpperCase())
    .replace("Ngo", "NGO")
    .replace(/ Id$/, " ID");
export const home = (u: User) => "/" + u.role.toLowerCase() + "/overview";

// Spring uses LocalDateTime. Keep its wall time intact instead of assuming UTC.
export const zone = import.meta.env.VITE_SERVER_ZONE || "Asia/Kolkata";
export function future(value: string) {
  const current = new Intl.DateTimeFormat("sv-SE", {
    dateStyle: "short",
    timeStyle: "medium",
    timeZone: zone,
  })
    .format(new Date())
    .replace(" ", "T");
  return value > current;
}
export function stamp(value: string) {
  return value.slice(0, 16).replace("T", " · ");
}
