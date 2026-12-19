import { useState } from "react";
import { Link, useNavigate, useSearchParams } from "react-router-dom";
import AuthLayout from "../components/AuthLayout";
import { EyeIcon, EyeOffIcon } from "../components/Icons";
import { useAuth } from "../context/AuthContext";
import { useToast } from "../context/ToastContext";
import { authApi, getErrorMessage } from "../services/api";
import { getDashboardPath } from "../utils/format";

export default function Login() {
  const { login } = useAuth();
  const toast = useToast();
  const navigate = useNavigate();
  const [params] = useSearchParams();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [showPassword, setShowPassword] = useState(false);
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  async function handleSubmit(e) {
    e.preventDefault();
    setError("");
    setBusy(true);
    try {
      const data = await authApi.login({ email, password });
      login(data);
      toast.success("Welcome back", `Signed in as ${data.name}`);
      navigate(getDashboardPath(data.role), { replace: true });
    } catch (err) {
      setError(getErrorMessage(err, "Invalid email or password"));
    } finally {
      setBusy(false);
    }
  }

  return (
    <AuthLayout heading="Welcome back" subheading="Sign in to your FoodBridge workspace.">
      {params.get("expired") ? (
        <div className="banner banner-warning">Your session expired. Please sign in again.</div>
      ) : null}
      <form className="auth-form" onSubmit={handleSubmit}>
        <div className="field">
          <label className="field-label" htmlFor="email">
            Email address <span className="required-mark">*</span>
          </label>
          <input
            id="email"
            className="input"
            type="email"
            autoComplete="email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            placeholder="you@organization.org"
            required
          />
        </div>
        <div className="field">
          <label className="field-label" htmlFor="password">
            Password <span className="required-mark">*</span>
          </label>
          <div className="input-with-action">
            <input
              id="password"
              className="input"
              type={showPassword ? "text" : "password"}
              autoComplete="current-password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="Enter your password"
              required
            />
            <button
              type="button"
              className="input-action-btn"
              onClick={() => setShowPassword((v) => !v)}
              aria-label={showPassword ? "Hide password" : "Show password"}
            >
              {showPassword ? <EyeOffIcon size={16} /> : <EyeIcon size={16} />}
            </button>
          </div>
        </div>
        {error ? <div className="banner banner-danger">{error}</div> : null}
        <button className="btn btn-primary btn-lg btn-full" type="submit" disabled={busy}>
          {busy ? "Signing in…" : "Sign in"}
        </button>
      </form>
      <p className="auth-footer">
        New to FoodBridge? <Link to="/register">Create an account</Link>
      </p>
    </AuthLayout>
  );
}
