import { useState } from "react";
import { Link, useLocation, useNavigate, useSearchParams } from "react-router-dom";
import { Eye, EyeOff } from "lucide-react";
import { useAuth } from "../context/AuthContext";
import api, { getErrorMessage } from "../api/client";
import { passwordResetEnabled } from "../config/features";

export function Login() {
  const { login } = useAuth(); const navigate = useNavigate(); const location = useLocation();
  const [form, setForm] = useState({ email: "", password: "" }); const [error, setError] = useState(""); const [busy, setBusy] = useState(false);
  async function submit(e) {
    e.preventDefault(); setBusy(true); setError("");
    try { const user = await login(form.email.trim(), form.password); navigate(location.state?.from?.pathname || (user.role === "ADMIN" ? "/admin" : "/"), { replace: true }); }
    catch (err) { setError(getErrorMessage(err)); } finally { setBusy(false); }
  }
  return <AuthShell title="Welcome back." subtitle="Sign in to continue where you left off."><form onSubmit={submit} className="form-stack">
    {location.state?.message && <p className="form-notice" role="status">{location.state.message}</p>}
    <Field label="Email address" type="email" autoComplete="email" value={form.email} onChange={v => setForm({...form,email:v})}/><Field label="Password" type="password" autoComplete="current-password" value={form.password} onChange={v => setForm({...form,password:v})}/>{passwordResetEnabled && <p className="form-foot form-forgot-link"><Link to="/forgot-password">Forgot password?</Link></p>}{error && <p className="form-error" role="alert">{error}</p>}<button className="button button-dark button-full" disabled={busy}>{busy ? "Signing in…" : "Sign in"}</button><p className="form-foot">New here? <Link to="/register">Create an account</Link></p>
  </form></AuthShell>;
}

export function Register() {
  const { register } = useAuth(); const navigate = useNavigate();
  const [form, setForm] = useState({ name: "", email: "", password: "" }); const [error, setError] = useState(""); const [busy, setBusy] = useState(false);
  async function submit(e) {
    e.preventDefault(); setBusy(true); setError("");
    try { await register(form.name.trim(), form.email.trim(), form.password); navigate("/"); }
    catch (err) { setError(getErrorMessage(err)); } finally { setBusy(false); }
  }
  return <AuthShell title="Make yourself at home." subtitle="Create an account and get started."><form onSubmit={submit} className="form-stack"><Field label="Full name" autoComplete="name" value={form.name} onChange={v => setForm({...form,name:v})}/><Field label="Email address" type="email" autoComplete="email" value={form.email} onChange={v => setForm({...form,email:v})}/><Field label="Password (minimum 8 characters)" type="password" autoComplete="new-password" minLength={8} value={form.password} onChange={v => setForm({...form,password:v})}/>{error && <p className="form-error" role="alert">{error}</p>}<button className="button button-dark button-full" disabled={busy}>{busy ? "Creating account…" : "Create account"}</button><p className="form-foot">Already registered? <Link to="/login">Sign in</Link></p></form></AuthShell>;
}

function Field({ label, type = "text", value, onChange, autoComplete, minLength }) {
  const [visible, setVisible] = useState(false);
  const isPassword = type === "password";
  return <label className="field"><span>{label}</span>{isPassword ? <span className="password-input-wrap"><input required type={visible ? "text" : "password"} minLength={minLength} autoComplete={autoComplete} value={value} onChange={e => onChange(e.target.value)}/><button className="password-visibility-toggle" type="button" onClick={() => setVisible(v => !v)} aria-label={visible ? "Hide password" : "Show password"} aria-pressed={visible}>{visible ? <EyeOff/> : <Eye/>}</button></span> : <input required type={type} minLength={minLength} autoComplete={autoComplete} value={value} onChange={e => onChange(e.target.value)}/>}</label>;
}
function AuthShell({ title, subtitle, children }) {
  return <div className="auth-page"><div className="auth-panel"><p className="eyebrow">NORTHSTAR ACCOUNT</p><h1>{title}</h1><p className="muted">{subtitle}</p>{children}</div><div className="auth-art"><div className="auth-art-circle">N<span>.</span></div><p>Thoughtful essentials.<br/>Everyday value.</p></div></div>;
}


export function ForgotPassword() {
  const [email, setEmail] = useState("");
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");
  const [busy, setBusy] = useState(false);

  async function submit(event) {
    event.preventDefault(); setBusy(true); setError(""); setNotice("");
    try {
      const response = await api.post("/api/auth/forgot-password", { email: email.trim() });
      setNotice(response.data?.message || "If an account exists for that email, reset instructions will be sent.");
    } catch (requestError) {
      setError(getErrorMessage(requestError));
    } finally { setBusy(false); }
  }

  return <AuthShell title="Reset your password." subtitle="Enter the email address linked to your Northstar account.">
    <form onSubmit={submit} className="form-stack">
      <Field label="Email address" type="email" autoComplete="email" value={email} onChange={setEmail}/>
      {error && <p className="form-error" role="alert">{error}</p>}
      {notice && <p className="form-notice" role="status">{notice}</p>}
      <button className="button button-dark button-full" disabled={busy}>{busy ? "Sending…" : "Send reset link"}</button>
      <p className="form-foot"><Link to="/login">Back to sign in</Link></p>
    </form>
  </AuthShell>;
}

export function ResetPassword() {
  const [params] = useSearchParams();
  const navigate = useNavigate();
  const token = params.get("token") || "";
  const [form, setForm] = useState({ newPassword: "", confirmNewPassword: "" });
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  async function submit(event) {
    event.preventDefault(); setError("");
    if (!token) { setError("This password reset link is missing its token. Request a new link."); return; }
    if (form.newPassword !== form.confirmNewPassword) { setError("New password and confirmation do not match."); return; }
    setBusy(true);
    try {
      await api.post("/api/auth/reset-password", { token, ...form });
      navigate("/login", { replace: true, state: { message: "Password reset successfully. Sign in using your new password." } });
    } catch (requestError) { setError(getErrorMessage(requestError)); }
    finally { setBusy(false); }
  }

  return <AuthShell title="Choose a new password." subtitle="Use at least 8 characters. This reset link can only be used once.">
    <form onSubmit={submit} className="form-stack">
      <Field label="New password (minimum 8 characters)" type="password" autoComplete="new-password" minLength={8} value={form.newPassword} onChange={v => setForm(previous => ({ ...previous, newPassword: v }))}/>
      <Field label="Confirm new password" type="password" autoComplete="new-password" minLength={8} value={form.confirmNewPassword} onChange={v => setForm(previous => ({ ...previous, confirmNewPassword: v }))}/>
      {error && <p className="form-error" role="alert">{error}</p>}
      <button className="button button-dark button-full" disabled={busy || !token}>{busy ? "Updating password…" : "Reset password"}</button>
      <p className="form-foot"><Link to="/login">Back to sign in</Link></p>
    </form>
  </AuthShell>;
}
