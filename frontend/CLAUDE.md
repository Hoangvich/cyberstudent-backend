# Frontend Development Guidelines (CyberStudent)

## 📌 OVERVIEW
This directory contains the entire frontend application. It is built purely with HTML, Vanilla CSS, and Vanilla JavaScript. 
Do NOT introduce external libraries like jQuery, React, Vue, or Tailwind CSS unless explicitly requested.

## 🔒 AUTHENTICATION RULES
- The system is protected by JWT. 
- ALWAYS include the JWT token in your `fetch()` calls. Use the helper method `CyberAuth.authHeaders()` from `js/auth.js`.
  ```javascript
  // Correct way to fetch:
  fetch("/api/endpoint", {
      headers: CyberAuth.authHeaders()
  });
  ```
- All fetch responses must handle the `401 Unauthorized` status code. If a 401 is received, call `CyberAuth.logout()` to clear local storage and redirect to `login.html`.

## 🎨 UI/UX RULES
- The UI must hide mutating actions (Add, Edit, Delete buttons) if the current user has the `GIAO_VIEN` role. Use the CSS utility class `.admin-only` or the attribute `[data-admin-only]` and conditionally hide them in `app.js` using `CyberAuth.isAdmin()`.
- Use the central `#toast-container` to show error/success messages. Do not use standard `alert()` boxes for success/error handling.

## 📝 CODE STRUCTURE
- `index.html`: The main dashboard SPA structure.
- `login.html`, `register.html`: Public authentication pages.
- `js/app.js`: Main application logic, DOM manipulation, and data fetching.
- `js/auth.js`: JWT session management and user role checking.
