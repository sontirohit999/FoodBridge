import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import AuthLayout from "../components/AuthLayout";
import { EyeIcon, EyeOffIcon } from "../components/Icons";
import { useToast } from "../context/ToastContext";
import { authApi, getErrorMessage } from "../services/api";

const ROLES = [
  { value: "DONOR", title: "Donor", desc: "Share surplus food" },
  { value: "RECIPIENT", title: "Recipient", desc: "Reserve meals" },
  { value: "VOLUNTEER", title: "Volunteer", desc: "Handle pickups" },
];

export default function Register() {
  const toast = useToast();
  const navigate = useNavigate();
  const [form, setForm] = useState({ name: "", email: "", password: "", role: "DONOR" });
  const [showPassword, setShowPassword] = useState(false);
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  const lengthOk = form.password.length >= 8;

  function update(e) {
    setForm((prev) => ({ ...prev, [e.target.name]: e.target.value }));
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setError("");
    if (!lengthOk) {
      setError("Password must be at least 8 characters.");
      return;
    }
    setBusy(true);
    try {
      await authApi.register(form);
      toast.success("Account created", "Sign in with your new credentials.");
      navigate("/login");
    } catch (err) {
      setError(getErrorMessage(err, "Registration failed. Please try again."));
    } finally {
      setBusy(false);
    }
  }

  return (
    <AuthLayout heading="Create your account" subheading="Join the network rescuing surplus food.">
      <form className="auth-form" onSubmit={handleSubmit}>
        <div className="field">
          <label className="field-label" htmlFor="name">
            Full name <span className="required-mark">*</span>
          </label>
          <input id="name" name="name" className="input" value={form.name} onChange={update} required />
        </div>
        <div className="field">
          <label className="field-label" htmlFor="email">
            Email address <span className="required-mark">*</span>
          </label>
          <input id="email" name="email" type="email" className="input" value={form.email} onChange={update} required />
        </div>
        <div className="field">
          <label className="field-label" htmlFor="password">
            Password <span className="required-mark">*</span>
          </label>
          <div className="input-with-action">
            <input
              id="password"
              name="password"
              className="input"
              type={showPassword ? "text" : "password"}
              minLength={8}
              value={form.password}
              onChange={update}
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
          <ul className="rules-list">
            <li className={lengthOk ? "met" : ""}>At least 8 characters</li>
          </ul>
        </div>
        <fieldset className="role-picker">
          <legend>I want to join as</legend>
          <div className="role-options">
            {ROLES.map((role) => (
              <label key={role.value} className="role-card">
                <input
                  className="visually-hidden"
                  type="radio"
                  name="role"
                  value={role.value}
                  checked={form.role === role.value}
                  onChange={update}
                />
                <span className="role-card-title">{role.title}</span>
                <span className="role-card-desc">{role.desc}</span>
              </label>
            ))}
          </div>
        </fieldset>
        {error ? <div className="banner banner-danger">{error}</div> : null}
        <button className="btn btn-primary btn-lg btn-full" type="submit" disabled={busy}>
          {busy ? "Creating account…" : "Create account"}
        </button>
      </form>
      <p className="auth-footer">
        Already have an account? <Link to="/login">Sign in</Link>
      </p>
    </AuthLayout>
  );
}
