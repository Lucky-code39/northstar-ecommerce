import axios from "axios";

const configuredApiBaseUrl = import.meta.env.VITE_API_BASE_URL?.trim();
const apiBaseUrl = configuredApiBaseUrl || (import.meta.env.DEV ? "http://localhost:8080" : "");

if (!apiBaseUrl) {
  throw new Error(
    "VITE_API_BASE_URL must be configured for a production build."
  );
}

const api = axios.create({
  baseURL: apiBaseUrl,
  withCredentials: true,
  headers: { "Content-Type": "application/json" }
});

let csrfToken = null;
let refreshing = null;

function readCookie(name) {
  const prefix = `${name}=`;
  const item = document.cookie.split("; ").find((row) => row.startsWith(prefix));
  return item ? decodeURIComponent(item.slice(prefix.length)) : null;
}

export async function loadCsrf() {
  const response = await api.get("/api/auth/csrf");
  csrfToken = readCookie("XSRF-TOKEN") || response.data?.token || null;
  return csrfToken;
}

api.interceptors.request.use((config) => {
  const token = localStorage.getItem("accessToken");
  if (token) config.headers.Authorization = `Bearer ${token}`;

  const method = (config.method || "get").toLowerCase();
  if (["post", "put", "patch", "delete"].includes(method)) {
    const cookieToken = readCookie("XSRF-TOKEN");
    const activeToken = cookieToken || csrfToken;
    if (activeToken) config.headers["X-XSRF-TOKEN"] = activeToken;
  }
  return config;
});

api.interceptors.response.use(
  (response) => response,
  async (error) => {
    const original = error.config;
    const url = original?.url || "";
    const shouldRefresh =
      error.response?.status === 401 &&
      !original?._retry &&
      !url.includes("/api/auth/login") &&
      !url.includes("/api/auth/refresh") &&
      !url.includes("/api/auth/register");

    if (!shouldRefresh) return Promise.reject(error);

    original._retry = true;
    try {
      if (!refreshing) {
        refreshing = (async () => {
          await loadCsrf();
          const response = await api.post("/api/auth/refresh");
          localStorage.setItem("accessToken", response.data.accessToken);
          return response.data.accessToken;
        })().finally(() => { refreshing = null; });
      }
      const newToken = await refreshing;
      original.headers = original.headers || {};
      original.headers.Authorization = `Bearer ${newToken}`;
      return api(original);
    } catch (refreshError) {
      localStorage.removeItem("accessToken");
      localStorage.removeItem("user");
      window.dispatchEvent(new Event("auth:expired"));
      return Promise.reject(refreshError);
    }
  }
);

export function getErrorMessage(error) {
  const data = error?.response?.data;
  if (data?.fieldErrors) {
    const first = Object.values(data.fieldErrors)[0];
    if (first) return first;
  }
  return data?.message || data?.error || error?.message || "Something went wrong.";
}

export default api;
