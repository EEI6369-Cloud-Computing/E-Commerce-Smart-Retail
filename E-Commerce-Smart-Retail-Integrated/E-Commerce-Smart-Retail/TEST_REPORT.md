# Verification

Passed: TypeScript parser syntax check of 12 frontend JS/JSX source files; Node mock assertions for product/order payloads, numeric price conversion, POST request serialization, HTTP 409 message and HTTP 204 response; YAML parsing and frontend Compose context/dependency check; byte-for-byte comparison of 62 backend files against original archive.

Blocked: npm ci offline failed because dependency tarballs were not cached; online attempt timed out. Docker and Maven executables are unavailable in this environment. No actual frontend production build, lint run, live service test, browser test or database test was completed. The supplied package versions and lockfile are unchanged and still require installation verification.

## Local acceptance tests (not yet executed)
- docker compose up --build -d; verify services healthy.
- Admin create product (price 100, stock 5); reload page and confirm persistence; edit description/price/stock; verify catalogue and home reflect changes.
- Add quantity 2 to cart, checkout; verify order status CONFIRMED, total equals backend price times quantity, stock drops by 2. Reload order history and verify persistence.
- Try order with insufficient stock via API; expect 409 and no confirmed order for that request.
- Add two different products and checkout; expect two distinct orders. Force second line to fail and verify successful first line is removed, remaining line retained.
- Delete a test product via admin and verify it disappears after reload.
- Refresh /admin and /orders directly; confirm Nginx SPA fallback works.
