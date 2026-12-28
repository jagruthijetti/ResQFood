export type Role = "DONOR" | "NGO" | "VOLUNTEER" | "ADMIN";
export type User = {
  id: string;
  role: Role;
  name: string;
  email: string;
  phone: string;
};
type LoginResult = Omit<User, "phone"> & { message: string; token: string };
type Verification = "PENDING" | "APPROVED" | "REJECTED";
type Profile = {
  id: string;
  userId: string;
  verificationStatus: Verification;
  address: string;
  phone: string;
  city: string;
};
type Organization = Profile & {
  organizationName: string;
  registrationNumber: string;
  contactPerson: string;
  email: string;
};
type Volunteer = Profile & {
  fullName: string;
  availability: "AVAILABLE" | "UNAVAILABLE";
  vehicleType: "BICYCLE" | "MOTORCYCLE" | "CAR" | "VAN" | "NONE";
};
type Donation = {
  id: string;
  donorId: string;
  foodName: string;
  foodType: string;
  quantity: string;
  description: string;
  pickupAddress: string;
  expiryDate: string;
  status: "AVAILABLE" | "CLAIMED" | "COMPLETED" | "EXPIRED";
};
type Claim = {
  id: string;
  donorId: string;
  donationId: string;
  ngoId: string;
  message: string;
  requestDate: string;
  requestedQuantity: string;
  status: Verification;
};
type Delivery = {
  id: string;
  requestId: string;
  donationId: string;
  donorId: string;
  ngoId: string;
  volunteerId: string | null;
  pickupAddress: string;
  deliveryAddress: string;
  assignedDate: string | null;
  pickupDate: string | null;
  deliveredDate: string | null;
  status:
    | "AVAILABLE"
    | "ASSIGNED"
    | "PICKED_UP"
    | "IN_TRANSIT"
    | "DELIVERED"
    | "CANCELLED";
};
type Collections = {
  users: User;
  ngos: Organization;
  volunteers: Volunteer;
  donations: Donation;
  available: Donation;
  received: Donation;
  requests: Claim;
  deliveries: Delivery;
  assignments: Delivery;
};
type ListName = keyof Collections;
// Inputs and display rows shared by the different record types.
export type Row = Record<string, string>;
export class Failure extends Error {
  constructor(
    public status: number,
    message: string,
  ) {
    super(message);
  }
}
let bearer = "";
export function session(value: string) {
  bearer = value;
  try {
    if (value) sessionStorage.setItem("access", value);
    else sessionStorage.removeItem("access");
  } catch {
    /* memory only */
  }
}
export function restore() {
  try {
    return sessionStorage.getItem("access") || "";
  } catch {
    return "";
  }
}
export function expiration(token: string) {
  // For local expiry only. Identity and permissions always come from Spring.
  try {
    const parts = token.split(".");
    if (parts.length !== 3) return 0;
    const { exp } = JSON.parse(
      atob(parts[1].replace(/-/g, "+").replace(/_/g, "/")),
    );
    return Number.isSafeInteger(exp) ? exp * 1000 : 0;
  } catch {
    return 0;
  }
}
export const expiresAt = () => expiration(bearer);

const base = (import.meta.env.VITE_API_BASE || "/api").replace(/\/+$/, "");
async function request<T>(
  path: string,
  method = "GET",
  body?: Row,
): Promise<T> {
  const token =
    path.startsWith("auth/") || path === "users/register" ? "" : bearer;
  const headers: Row = { "Content-Type": "application/json" };
  if (token) headers.Authorization = "Bearer " + token;
  let response: Response, raw: string;
  try {
    response = await fetch(base + "/" + path, {
      method,
      headers,
      body: body && JSON.stringify(body),
      signal: AbortSignal.timeout(20000),
      redirect: "error",
    });
    raw = await response.text();
  } catch {
    throw new Failure(
      0,
      "Cannot reach ResQFood. Check your connection and try again.",
    );
  }
  if (response.status === 401 && token && bearer === token)
    window.dispatchEvent(new Event("expired"));
  let data;
  try {
    data = raw ? JSON.parse(raw) : null;
  } catch {
    throw new Failure(
      response.status,
      "Unexpected server response. Try again.",
    );
  }
  if (!response.ok) {
    const fallback: Record<number, string> = {
      401: "Check your email and password.",
      403: "You do not have permission for this action.",
      404: "Record not found. Refresh this page.",
      409: "This record already exists or has changed. Refresh and try again.",
    };
    const message =
      response.status >= 500
        ? "Server unavailable. Please retry."
        : response.status === 403
          ? fallback[403]
          : data?.message ||
            fallback[response.status] ||
            "Request failed. Please refresh.";
    throw new Failure(response.status, message);
  }
  return data;
}
export const accounts = {
  register: (fields: Row) => request<User>("users/register", "POST", fields),
  login: (fields: Row, admin: boolean) =>
    request<LoginResult>(
      admin ? "auth/admin/login" : "auth/login",
      "POST",
      fields,
    ),
  current: () => request<User>("users/me"),
};
export const modules: Record<Role, ListName[]> = {
  ADMIN: ["users", "ngos", "volunteers", "donations", "requests", "deliveries"],
  DONOR: ["donations", "requests", "deliveries"],
  NGO: ["available", "requests", "deliveries", "received"],
  VOLUNTEER: ["assignments", "deliveries"],
};
export const profilePath = {
  NGO: "ngos",
  VOLUNTEER: "volunteers",
  ADMIN: "",
  DONOR: "",
};
const paths: Partial<Record<ListName, string>> = {
  available: "donations/available",
  received: "donations/received",
  assignments: "deliveries/available",
};
function records<K extends ListName>(role: Role, key: K) {
  return request<Collections[K][]>(
    (role === "ADMIN" ? "admin/" : "") + (paths[key] || key),
  );
}
export async function load(role: Role) {
  const profile = profilePath[role];
  const me = profile
    ? await request<Volunteer | Organization>(profile + "/me").catch((e) => {
        if (e.status !== 404) throw e;
        return null;
      })
    : null;
  const stats =
    role === "ADMIN"
      ? await request<Record<string, number>>("admin/statistics")
      : {};
  const eligible =
    me?.verificationStatus === "APPROVED" &&
    "availability" in me &&
    me.availability === "AVAILABLE";
  const keys = modules[role].filter(
    (key) =>
      (!profile || me || key === "available") &&
      (key !== "assignments" || eligible),
  );
  const lists: Record<string, Row[]> = {};
  await Promise.all(
    keys.map(async (key) => {
      const items = await records(role, key);
      // Omit unset delivery timestamps and unassigned volunteer IDs for display.
      lists[key] = items.map((item) =>
        Object.fromEntries(
          Object.entries(item).filter(
            (pair): pair is [string, string] => typeof pair[1] === "string",
          ),
        ),
      );
    }),
  );
  return { me: me as Row | null, lists, stats, eligible };
}
export function mutate(
  kind: string,
  role: Role,
  row: Row,
  path: string,
  fields: Row,
) {
  switch (kind) {
    case "Edit":
      return request<Donation>("donations/" + row.id, "PUT", fields);
    case "New donation":
      return request<Donation>("donations", "POST", fields);
    case "Request food":
      return request<Claim>("requests", "POST", {
        ...fields,
        donationId: row.id,
      });
    case "Create profile":
      return request<Volunteer | Organization>(
        profilePath[role],
        "POST",
        fields,
      );
    case "Set available":
    case "Set unavailable":
      return request<Volunteer>("volunteers/me/availability", "PUT", {
        availability: kind === "Set available" ? "AVAILABLE" : "UNAVAILABLE",
      });
    case "delete":
      return request<void>(path, "DELETE");
    default:
      if (!path) throw new Error("Action unavailable");
      return request<Claim | Delivery | Organization | Volunteer>(path, "PUT");
  }
}
