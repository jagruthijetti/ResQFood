import { Link, useSearchParams, useNavigate } from "react-router-dom";
import { accounts } from "../api";
import { Form } from "../components/Form";
export function Auth({
  path,
  login,
  expired,
}: {
  path: string;
  expired: boolean;
  login: (token: string, admin: boolean) => Promise<void>;
}) {
  const [q] = useSearchParams(),
    nav = useNavigate(),
    signup = path === "signup",
    admin = path === "admin/login";
  return (
    <main className="center">
      <article>
        <small>{admin ? "Administration" : "ResQFood"}</small>
        <h2>
          {signup ? "Create account" : admin ? "Admin login" : "Welcome back"}
        </h2>
        {q.has("created") && <p>Account created. Log in to continue.</p>}
        {expired && !signup && !q.has("created") && (
          <p>Session expired. Log in again.</p>
        )}
        <Form
          fields={signup ? "role name phone email password" : "email password"}
          initial={{ role: q.get("role") || "" }}
          action={signup ? "Sign up" : "Log in"}
          submit={async (b) => {
            if (signup) {
              await accounts.register(b);
              nav("/login?created");
            } else {
              const r = await accounts.login(b, admin);
              await login(r.token, admin);
            }
          }}
        />
        <Link to={signup || admin ? "/login" : "/signup"}>
          {signup || admin ? "Member login" : "Create an account"}
        </Link>
      </article>
    </main>
  );
}
