import { Link } from "react-router-dom";
import {
  ArrowRight,
  Building2,
  ClipboardList,
  HandHeart,
  PackageOpen,
  Truck,
  Users,
  LayoutDashboard,
  UserRound,
  ShoppingBasket,
  History,
  Route,
  PackageCheck,
} from "lucide-react";
import { modules, type Row, type Role } from "../api";
import { label } from "../format";
const icons: Record<string, typeof Truck> = {
  overview: LayoutDashboard,
  users: Users,
  ngos: Building2,
  volunteers: HandHeart,
  donations: PackageOpen,
  requests: ClipboardList,
  deliveries: Truck,
  account: UserRound,
  available: ShoppingBasket,
  received: History,
  assignments: Route,
};
export function TabIcon({ tab }: { tab: string }) {
  const Icon = icons[tab] || PackageCheck;
  return <Icon aria-hidden="true" />;
}
const groups = [
  ["Accounts", ["totalDonors", "totalNgos", "totalVolunteers"]],
  [
    "Awaiting review",
    [
      "pendingNgoVerifications",
      "pendingVolunteerVerifications",
      "pendingRequests",
    ],
  ],
  [
    "Donations",
    [
      "totalDonations",
      "availableDonations",
      "claimedDonations",
      "completedDonations",
      "expiredDonations",
    ],
  ],
  ["Deliveries", ["activeDeliveries", "completedDeliveries"]],
] as const;
function target(key: string) {
  if (key.includes("Ngo")) return "ngos";
  if (key.includes("Volunteer")) return "volunteers";
  if (key.includes("Deliveries")) return "deliveries";
  if (key.includes("Donations")) return "donations";
  if (key.includes("Requests")) return "requests";
  return "users";
}
export function Summary({
  role,
  lists,
  stats,
  root,
}: {
  role: Role;
  lists: Record<string, Row[]>;
  stats: Record<string, number>;
  root: string;
}) {
  if (role === "ADMIN")
    return groups.map(([heading, keys]) => (
      <section key={heading} className="summary">
        <h3>{heading}</h3>
        <div className="metrics">
          {keys.map((k) => (
            <Link key={k} to={root + target(k)}>
              <span>{label(k)}</span>
              <strong>{stats[k]}</strong>
              <ArrowRight />
            </Link>
          ))}
        </div>
      </section>
    ));
  return (
    <div className="grid">
      {modules[role]
        .filter((k) => lists[k])
        .map((k) => {
          const items = lists[k];
          const count = items.filter((x) =>
            [
              "PENDING",
              "AVAILABLE",
              "ASSIGNED",
              "PICKED_UP",
              "IN_TRANSIT",
            ].includes(x.status),
          ).length;
          return (
            <Link className="tile" to={root + k} key={k}>
              <TabIcon tab={k} />
              {label(k)}
              <ArrowRight />
              <h2>{items.length}</h2>
              <small>
                {k === "received"
                  ? "Completed"
                  : k === "requests"
                    ? count + " pending"
                    : count + " open"}
              </small>
            </Link>
          );
        })}
    </div>
  );
}
