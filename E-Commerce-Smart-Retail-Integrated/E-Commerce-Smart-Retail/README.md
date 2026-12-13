# E-Commerce Smart Retail — integrated source

## Run locally (Docker Desktop)
1. Extract this folder. Open a terminal in the project root.
2. PowerShell: `Copy-Item .env.example .env` (Linux/macOS: `cp .env.example .env`). Set DB_PASSWORD in .env. For an existing PostgreSQL volume use its existing password.
3. Run `docker compose up --build -d`, then `docker compose ps` and `docker compose logs -f api-gateway frontend` if needed.
4. Open http://localhost:3000. Admin: http://localhost:3000/admin. Gateway: http://localhost:8080. Eureka: http://localhost:8761.
5. Add a product in Admin > Products with name, description, price and stock. The database starts empty. Shop and checkout; each cart line creates one backend order.
6. Stop with `docker compose down` (preserves data). Do not delete volumes unless you intend to erase the database.

For frontend development, start backend services with `docker compose up -d --build api-gateway`, then in luxe-retail-frontend run `npm ci` and `npm run dev`. Vite proxies /api to localhost:8080. Docker Nginx proxies /api to api-gateway:8080 and supports browser route refreshes.

This is a local assessment/demo configuration, not production-ready. No authentication or customer isolation is provided by the original backend. Do not expose publicly.
