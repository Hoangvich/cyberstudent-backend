(function (global) {
  "use strict";

  const TOKEN_KEY = "cyberstudent_token";
  const USER_KEY = "cyberstudent_user";
  const API_BASE = window.CYBER_API_BASE || "http://localhost:8080/api";

  function parseJwt(token) {
    try {
      const base64 = token.split(".")[1].replace(/-/g, "+").replace(/_/g, "/");
      const json = decodeURIComponent(
        atob(base64)
          .split("")
          .map((c) => "%" + ("00" + c.charCodeAt(0).toString(16)).slice(-2))
          .join("")
      );
      return JSON.parse(json);
    } catch {
      return null;
    }
  }

  function saveSession(auth) {
    localStorage.setItem(TOKEN_KEY, auth.token);
    const role = typeof auth.role === "string" ? auth.role : (auth.role?.name ?? "");
    localStorage.setItem(
      USER_KEY,
      JSON.stringify({
        username: auth.username,
        role: role,
        maGv: auth.maGv,
        tenGv: auth.tenGv,
        permissions: auth.permissions || [],
      })
    );
  }

  function getToken() {
    return localStorage.getItem(TOKEN_KEY);
  }

  function getUser() {
    const raw = localStorage.getItem(USER_KEY);
    if (!raw) return null;
    try {
      return JSON.parse(raw);
    } catch {
      return null;
    }
  }

  function isLoggedIn() {
    const token = getToken();
    if (!token) return false;
    const payload = parseJwt(token);
    if (!payload || !payload.exp) return false;
    return payload.exp * 1000 > Date.now();
  }

  function isAdmin() {
    const user = getUser();
    return user && user.role === "ADMIN";
  }

  function isTeacher() {
    const user = getUser();
    return user && user.role === "GIAO_VIEN";
  }

  function roleLabel() {
    const user = getUser();
    if (!user) return "";
    return user.role;
  }

  function hasPermission(perm) {
    const user = getUser();
    if (isAdmin()) return true; // Admin có mọi quyền
    return user && user.permissions && user.permissions.includes(perm);
  }

  function logout() {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USER_KEY);
    window.location.href = "/login.html";
  }

  function requireAuth() {
    if (!isLoggedIn()) {
      window.location.href = "/login.html";
      return false;
    }
    return true;
  }

  function authHeaders(extra) {
    const headers = { Accept: "application/json", ...extra };
    const token = getToken();
    if (token) {
      headers.Authorization = "Bearer " + token;
    }
    return headers;
  }

  global.CyberAuth = {
    saveSession,
    getToken,
    getUser,
    isLoggedIn,
    isAdmin,
    isTeacher,
    roleLabel,
    hasPermission,
    logout,
    requireAuth,
    authHeaders,
    apiBase: API_BASE,
  };
})(window);
