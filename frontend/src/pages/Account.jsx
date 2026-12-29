import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { Eye, EyeOff, LockKeyhole } from "lucide-react";
import api, { getErrorMessage } from "../api/client";
import { useAuth } from "../context/AuthContext";

export default function Account() {
  const { user, clearSession } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({ currentPassword: "", newPassword: "", confirmNewPassword: "" });
  const [visible, setVisible] = useState({ current: false, next: false, confirm: false });
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");
  const [busy, setBusy] = useState(false);

  function update(field, value) {
    setForm(previous => ({ ...previous, [field]: value }));
  }

  async function submit(event) {
    event.preventDefault();
    setError("");
    setNotice("");
    if (form.newPassword !== form.confirmNewPassword) {
      setError("New password and confirmation do not match.");
      return;
    }
    if (form.newPassword.length < 8) {
      setError("New password must contain at least 8 characters.");
      return;
    }
    setBusy(true);
    try {
      await api.post("/api/auth/change-password", form);
      clearSession();
      navigate("/login", {
        replace: true,
        state: { message: "Password changed successfully. Sign in with your new password." }
      });
    } catch (requestError) {
      setError(getErrorMessage(requestError));
    } finally {
      setBusy(false);
    }
  }



  return <div className="page-wrap narrow account-page">
    <div className="page-title">
      <p className="eyebrow">ACCOUNT SETTINGS</p>
      <h1>Your account</h1>
      <p className="muted">Signed in as {user?.email}. Manage your account security here.</p>
    </div>
    <section className="account-security-card">
      <div className="account-security-heading"><span><LockKeyhole size={18}/></span><div><h2>Change password</h2><p className="muted">Confirm your current password before choosing a new one.</p></div></div>
      <form className="form-stack" onSubmit={submit}>
        <PasswordField label="Current password" field="currentPassword" visibilityKey="current" autoComplete="current-password" form={form} visible={visible} setVisible={setVisible} update={update} />
        <PasswordField label="New password (minimum 8 characters)" field="newPassword" visibilityKey="next" autoComplete="new-password" form={form} visible={visible} setVisible={setVisible} update={update} />
        <PasswordField label="Confirm new password" field="confirmNewPassword" visibilityKey="confirm" autoComplete="new-password" form={form} visible={visible} setVisible={setVisible} update={update} />
        {error && <p className="form-error" role="alert">{error}</p>}
        {notice && <p className="form-notice" role="status">{notice}</p>}
        <p className="account-security-note">For security, your refresh-token sessions are revoked. This browser signs out, and you must sign in again. Previously issued access tokens expire on their normal schedule.</p>
        <button className="button button-dark" disabled={busy}>{busy ? "Updating password…" : "Update password"}</button>
      </form>
    </section>
  </div>;
}


function PasswordField({ label, field, visibilityKey, autoComplete, form, visible, setVisible, update }) {
  return <label className="field">
    <span>{label}</span>
    <span className="password-input-wrap">
      <input required minLength={field === "currentPassword" ? undefined : 8}
        type={visible[visibilityKey] ? "text" : "password"} autoComplete={autoComplete}
        value={form[field]} onChange={event => update(field, event.target.value)} />
      <button className="password-visibility-toggle" type="button"
        onClick={() => setVisible(previous => ({ ...previous, [visibilityKey]: !previous[visibilityKey] }))}
        aria-label={visible[visibilityKey] ? "Hide password" : "Show password"}>
        {visible[visibilityKey] ? <EyeOff /> : <Eye />}
      </button>
    </span>
  </label>;
}
