import { createContext, useContext, useEffect, useMemo, useState } from "react";
import api, { loadCsrf } from "../api/client";

const AuthContext = createContext(null);
let sessionRestorePromise = null;

function restoreSession() {
  if (!sessionRestorePromise) {
    sessionRestorePromise = (async () => {
      await loadCsrf();
      const { data } = await api.post("/api/auth/refresh");
      const user = { userId: data.userId, name: data.name, email: data.email, role: data.role };
      return { accessToken: data.accessToken, user };
    })().finally(() => { sessionRestorePromise = null; });
  }
  return sessionRestorePromise;
}

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    try { return JSON.parse(localStorage.getItem("user") || "null"); }
    catch { return null; }
  });
  const [ready, setReady] = useState(false);

  useEffect(() => {
    const expired = () => { setUser(null); };
    window.addEventListener("auth:expired", expired);
    let active = true;
    (async () => {
      try {
        const session = await restoreSession();
        if (!active) return;
        localStorage.setItem("accessToken", session.accessToken);
        localStorage.setItem("user", JSON.stringify(session.user));
        setUser(session.user);
      } catch {
        if (!active) return;
        localStorage.removeItem("accessToken");
        localStorage.removeItem("user");
        setUser(null);
      } finally { if (active) setReady(true); }
    })();
    return () => { active = false; window.removeEventListener("auth:expired", expired); };
  }, []);

  async function login(email, password) {
    await loadCsrf();
    const { data } = await api.post("/api/auth/login", { email, password });
    const nextUser = { userId: data.userId, name: data.name, email: data.email, role: data.role };
    localStorage.setItem("accessToken", data.accessToken);
    localStorage.setItem("user", JSON.stringify(nextUser));
    setUser(nextUser);
    return nextUser;
  }
  async function register(name, email, password) {
    await api.post("/api/auth/register", { name, email, password });
    return login(email, password);
  }
  function clearSession() {
    localStorage.removeItem("accessToken");
    localStorage.removeItem("user");
    setUser(null);
  }
  async function logout() {
    try { await loadCsrf(); await api.post("/api/auth/logout"); }
    finally { clearSession(); }
  }
  const value = useMemo(() => ({ user, ready, login, register, logout, clearSession }), [user, ready]);
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}
export function useAuth() {
  const value = useContext(AuthContext);
  if (!value) throw new Error("useAuth must be used inside AuthProvider");
  return value;
}
