import { useState, useEffect } from "react";
import { Link, NavLink, Navigate, useParams } from "react-router-dom";
import { Plus, RefreshCw, X } from "lucide-react";
import {
  load,
  modules,
  mutate,
  profilePath,
  type Row,
  type User,
} from "../api";
import { label, home, future, stamp, zone } from "../format";
import { Summary, TabIcon } from "../components/Summary";
import { Form } from "../components/Form";
const next: Row = {
  AVAILABLE: "accept",
  ASSIGNED: "pickup",
  PICKED_UP: "transit",
  IN_TRANSIT: "complete",
};
const titles: Row = {
  accept: "Accept delivery",
  pickup: "Mark picked up",
  transit: "Start transit",
  complete: "Mark delivered",
  approve: "Approve",
  reject: "Reject",
  delete: "Delete",
};
function details(row: Row) {
  return (
    <dl>
      {Object.entries(row).map(
        ([k, v]) =>
          v != null &&
          v !== "" && (
            <div key={k}>
              <dt>{label(k)}</dt>
              <dd>{k.endsWith("Date") ? stamp(v) + " " + zone : v}</dd>
            </div>
          ),
      )}
    </dl>
  );
}
export function Dashboard({
  user,
  menu,
  close,
}: {
  user: User;
  menu: boolean;
  close: () => void;
}) {
  const { page = "", role } = useParams(),
    r = user.role,
    root = "/" + r.toLowerCase() + "/",
    tabs = ["overview", ...modules[r], "account"];
  const [data, set] = useState<Awaited<ReturnType<typeof load>>>(),
    [error, fail] = useState(""),
    [notice, tell] = useState(""),
    [version, refresh] = useState(0),
    [search, query] = useState(""),
    [modal, open] = useState<{ kind: string; row: Row; path: string } | null>(
      null,
    );
  const [filter, choose] = useState("");
  const valid = role === r.toLowerCase() && tabs.includes(page);
  useEffect(() => {
    let active = true;
    set(undefined);
    fail("");
    query("");
    choose("");
    open(null);
    if (valid)
      load(r)
        .then((d) => {
          if (active) set(d);
        })
        .catch((e) => {
          if (active) fail(e.message);
        });
    return () => {
      active = false;
    };
  }, [version, page, r, valid]);
  if (!valid) return <Navigate replace to={home(user)} />;
  const p = profilePath[r],
    me = data?.me,
    lists = data?.lists || {},
    rows = lists[page] || [];
  const names = new Map(
    [
      ...(lists.donations || []),
      ...(lists.received || []),
      ...(lists.available || []),
    ].map((d) => [d.id, d.foodName]),
  );
  const match = (id: string) => names.get(id);
  function button(kind: string, row: Row = {}, path = "") {
    return (
      <button
        className={
          kind === "Details"
            ? ""
            : kind === "delete" || kind === "reject"
              ? "danger"
              : "accent"
        }
        onClick={() => open({ kind, row, path })}
      >
        {titles[kind] || kind}
      </button>
    );
  }
  function actions(row: Row) {
    const status = row.status || row.verificationStatus,
      path = page + "/" + row.id + "/";
    if (
      (r === "ADMIN" &&
        ["ngos", "volunteers"].includes(page) &&
        status === "PENDING") ||
      (r === "DONOR" && page === "requests" && status === "PENDING")
    ) {
      const base = (r === "ADMIN" ? "admin/" : "") + path;
      return (
        <>
          {button("approve", row, base + "approve")}
          {button("reject", row, base + "reject")}
        </>
      );
    }
    if (
      r === "DONOR" &&
      page === "donations" &&
      status === "AVAILABLE" &&
      future(row.expiryDate)
    ) {
      const related = lists.requests.filter((q) => q.donationId === row.id);
      return related.some((q) => q.status === "PENDING") ? (
        <Link to={root + "requests"}>Review requests</Link>
      ) : (
        <>
          {button("Edit", row)}
          {!related.length && button("delete", row, "donations/" + row.id)}
        </>
      );
    }
    if (page === "available" && me?.verificationStatus === "APPROVED") {
      if (
        lists.requests?.some(
          (q) => q.donationId === row.id && q.status === "PENDING",
        )
      )
        return <Link to={root + "requests"}>View request</Link>;
      return future(row.expiryDate) ? button("Request food", row) : null;
    }
    if (
      r === "VOLUNTEER" &&
      next[status] &&
      me?.verificationStatus === "APPROVED"
    )
      return button(
        next[status],
        row,
        "deliveries/" + row.id + "/" + next[status],
      );
  }
  function dialog() {
    if (!modal) return;
    const { kind, row, path } = modal,
      food = ["Edit", "New donation"].includes(kind),
      request = kind === "Request food",
      create = kind === "Create profile";
    const fields = food
      ? "foodName description foodType quantity pickupAddress expiryDate"
      : request
        ? "requestedQuantity message"
        : create
          ? r === "NGO"
            ? "organizationName registrationNumber contactPerson address city phone email"
            : "fullName phone city address availability vehicleType"
          : "";
    async function submit(body: Row) {
      await mutate(kind, r, row, path, body);
      open(null);
      tell("Saved successfully");
      refresh((v) => v + 1);
    }
    return (
      <dialog
        ref={(el) => {
          if (el && !el.open) el.showModal();
        }}
        onCancel={() => open(null)}
        aria-label={kind}
      >
        <button
          className="icon close"
          aria-label="Close"
          onClick={() => open(null)}
        >
          <X />
        </button>
        <h3>{titles[kind] || kind}</h3>
        {fields ? (
          <Form fields={fields} initial={row} action="Submit" submit={submit}>
            {food && (
              <p>
                Use a positive amount and a future expiry. Approval reserves the
                entire listing.
              </p>
            )}
            {request && (
              <p>
                {row.foodName} · Up to {row.quantity}
              </p>
            )}
          </Form>
        ) : (
          <>
            {details(row)}
            {path && (
              <Form fields="" action="Confirm" submit={submit}>
                {kind === "approve" && page === "requests" && (
                  <p>
                    Approval closes this listing and rejects competing requests.
                  </p>
                )}
              </Form>
            )}
          </>
        )}
      </dialog>
    );
  }
  const statuses = [
    ...new Set(rows.map((x) => x.role || x.status || x.verificationStatus)),
  ];
  const filtered = rows
    .filter(
      (x) => !filter || filter === (x.role || x.status || x.verificationStatus),
    )
    .filter((row) =>
      Object.values(row)
        .concat(match(row.donationId) || "")
        .join(" ")
        .toLowerCase()
        .includes(search.toLowerCase()),
    );
  return (
    <div className="shell">
      <aside className={menu ? "open" : ""}>
        <small>{r}</small>
        {tabs.map((t) => (
          <NavLink
            key={t}
            to={root + t}
            onClick={() => {
              close();
              tell("");
            }}
          >
            <TabIcon tab={t} />
            {label(t)}
          </NavLink>
        ))}
      </aside>
      <main>
        <div className="row">
          <h2>{label(page)}</h2>
          <button
            className="icon"
            aria-label="Refresh"
            onClick={() => refresh((v) => v + 1)}
          >
            <RefreshCw />
          </button>
          {r === "DONOR" && ["overview", "donations"].includes(page) && (
            <button
              className="primary"
              onClick={() => open({ kind: "New donation", row: {}, path: "" })}
            >
              <Plus />
              New donation
            </button>
          )}
        </div>
        {notice && <p role="status">{notice}</p>}
        {error ? (
          <p role="alert">
            {error} <button onClick={() => refresh((v) => v + 1)}>Retry</button>
          </p>
        ) : !data ? (
          <p role="status">Loading…</p>
        ) : (
          <>
            {p && (
              <article>
                <div className="row">
                  <strong>
                    {me?.organizationName ||
                      me?.fullName ||
                      "Complete your profile"}
                  </strong>
                  <small>{me?.verificationStatus}</small>
                  {!me && button("Create profile")}
                  {r === "VOLUNTEER" &&
                    me &&
                    button(
                      me.availability === "AVAILABLE"
                        ? "Set unavailable"
                        : "Set available",
                      { availability: me.availability },
                      "volunteers/me/availability",
                    )}
                </div>
                {me?.verificationStatus !== "APPROVED" && (
                  <p>
                    {!me
                      ? "Submit your details for administrator verification."
                      : me.verificationStatus === "PENDING"
                        ? "Waiting for administrator approval."
                        : "Verification rejected. Contact the administrator."}
                  </p>
                )}
                {me?.availability && <p>Availability · {me.availability}</p>}
              </article>
            )}
            {page === "overview" ? (
              <>
                <p>Welcome, {user.name}</p>
                <Summary
                  role={r}
                  lists={lists}
                  stats={data.stats}
                  root={root}
                />
              </>
            ) : page === "account" ? (
              <article>
                {details(user)}
                {me && details(me)}
              </article>
            ) : (
              <>
                <div className="row filters">
                  <input
                    type="search"
                    placeholder="Search records"
                    aria-label="Search records"
                    value={search}
                    onChange={(e) => query(e.target.value)}
                  />
                  {statuses.length > 0 && (
                    <select
                      aria-label="Filter records"
                      value={filter}
                      onChange={(e) => choose(e.target.value)}
                    >
                      <option value="">
                        All {page === "users" ? "roles" : "statuses"}
                      </option>
                      {statuses.map((s) => (
                        <option key={s}>{s}</option>
                      ))}
                    </select>
                  )}
                </div>
                {!filtered.length ? (
                  <p>
                    {page === "assignments" && !data.eligible
                      ? "An approved, available profile is required."
                      : search || filter
                        ? "No matching records."
                        : "No records yet."}
                  </p>
                ) : (
                  <div className="scroll">
                    <table>
                      <thead>
                        <tr>
                          <th>Record</th>
                          <th>Status / role</th>
                          <th>Actions</th>
                        </tr>
                      </thead>
                      <tbody>
                        {filtered.map((row) => (
                          <tr key={row.id}>
                            <td>
                              {row.foodName ||
                                row.name ||
                                row.organizationName ||
                                row.fullName ||
                                match(row.donationId) ||
                                row.pickupAddress ||
                                "Donation " + row.donationId?.slice(-6)}
                              <p>
                                {[
                                  row.email,
                                  row.deliveryAddress &&
                                    "To " + row.deliveryAddress,
                                  row.message,
                                  row.pickupAddress &&
                                  row.deliveryAddress &&
                                  match(row.donationId)
                                    ? "From " + row.pickupAddress
                                    : !row.deliveryAddress
                                      ? row.pickupAddress
                                      : null,
                                ]
                                  .filter(Boolean)
                                  .join(" · ")}
                              </p>
                              {(row.quantity || row.requestedQuantity) && (
                                <p>
                                  Quantity ·{" "}
                                  {row.quantity || row.requestedQuantity}
                                </p>
                              )}
                              {row.expiryDate && (
                                <p>
                                  Expires {stamp(row.expiryDate)} ({zone})
                                </p>
                              )}
                              {row.deliveredDate && (
                                <p>
                                  Delivered {stamp(row.deliveredDate)} ({zone})
                                </p>
                              )}
                            </td>
                            <td>
                              <small
                                className="badge"
                                data-status={
                                  row.status || row.verificationStatus
                                }
                              >
                                {row.role ||
                                  row.status ||
                                  row.verificationStatus}
                              </small>
                            </td>
                            <td>
                              <div className="row">
                                {button("Details", row)}
                                {actions(row)}
                              </div>
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                )}
              </>
            )}
            {dialog()}
          </>
        )}
      </main>
    </div>
  );
}
