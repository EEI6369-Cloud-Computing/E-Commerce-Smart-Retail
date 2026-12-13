# Integration report

All 62 files in the four original backend service folders were verified byte-for-byte against the uploaded ZIP. No backend Java, database schema, Maven, Dockerfile or service configuration was changed. init-db.sql was also left unchanged. No lecturer specification was provided, so compliance beyond preservation of the supplied implementation is unverified.

## Changes
- React product context uses GET/POST /api/products, PUT/DELETE /api/products/{id}; database IDs and stock are authoritative. Product payload is name, description, price, stockQuantity. Product images use a local placeholder; no unsupported image/category/old price fields are stored.
- Home and catalogue use real inventory. Cart quantities are bounded by last loaded stock; backend still performs final stock validation.
- Checkout uses POST /api/orders with productId and quantity per cart line. Confirmed lines are removed; unsuccessful lines remain. No automatic retry; ambiguous network failures require checking order history before retrying. Checkout is not atomic across products. The existing backend also has no distributed transaction or idempotency guarantee.
- Order history and admin orders use GET /api/orders and backend fields id, productName, quantity, totalPrice, status, createdAt. All orders are visible because no customer authentication/filter exists. Removed customer management, delivery form and status editing rather than inventing unsupported backend functions. Dashboard shows confirmed order value, not actual payment revenue.
- Compose frontend context corrected; added frontend Dockerfile, Nginx reverse proxy, Vite dev proxy, environment example. No backend CORS changes needed for same-origin proxy.
- Original .git directory omitted from delivered ZIP; original repository history is not modified. Copy files into your own clone after reviewing changes if you want to commit them.
- Existing visual styling largely retained; checkout and order views simplified. Search/mobile menu and promotional UI were prototype elements, not implemented as backend features.
