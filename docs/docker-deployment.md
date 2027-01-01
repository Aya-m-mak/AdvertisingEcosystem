# Docker 部署说明（课程演示）
## Architecture
- Five application containers: shop (8081), advertising (8082), news (8083), video (8084), student login (8085).
- PostgreSQL 17 is a separate, internal-only container. Five logical databases and five application roles; the student module retains H2 support for local IDE use but uses PostgreSQL in Compose. The named volume persists demo data.
- Nginx is the only container with published ports. The advertising integration endpoints remain internal.
- The demonstration uses virtual users and simulated charges only. The existing IDE databases are not imported or modified. Fresh Compose databases contain the supplied demo seed data, not previously recorded activity.
- The application is a classroom prototype, not production-ready: no real users, payments, or personal data. The visitor event endpoints are not hardened against fraud.
- Default binding is localhost only. HTTPS or a private tunnel/restricted access is needed before entering credentials remotely; do not reuse real passwords. Do not expose PostgreSQL, Docker API or management interfaces to the Internet.
## First run on Windows
1. Restart Windows after WSL installation; install and start Docker Desktop (Linux containers, WSL 2 backend).
2. From the project root, stop the IDE's existing five applications (to avoid port conflicts). Keep the existing local database.
3. Generate a private .env file (do not send it or commit it):
   ```powershell
   powershell -ExecutionPolicy Bypass -File .\docker\New-Env.ps1
   docker compose config --quiet
   $env:COMPOSE_PARALLEL_LIMIT=1
   docker compose build
   docker compose up -d
   docker compose ps
   ```
4. Wait for the Java applications to finish startup. Visit http://localhost:8081, http://localhost:8082, http://localhost:8083, http://localhost:8084 and http://localhost:8085.
5. View the new demo account passwords locally from .env (DEMO_ADMIN_PASSWORD, DEMO_SHOP_PASSWORD, DEMO_NEWS_PASSWORD, DEMO_VIDEO_PASSWORD, TEST_STUDENT_PASSWORD). Do not screenshot or share the file. The usernames are admin-demo, shop-demo, news-demo, video-demo, and demo-student.
## Linux server
- Install Docker Engine with Compose plugin via official installation documentation. Use a Linux server with enough resources (4 GiB RAM is a starting estimate, not a tested capacity guarantee).
- Upload the verified project or clone the matching Git commit. Create a new .env using `bash docker/create-env.sh SERVER_HOST` from the project root; SERVER_HOST is the externally reached host name or IP without port.
- Keep localhost binding while testing from an SSH tunnel. For teacher-facing pages, use a TLS-capable proxy or appropriately restricted access; change BIND_ADDRESS only after reviewing this. Open only intended web ports, not database or Docker ports. Set PUBLIC_HOST to the same hostname used in the browser. The current cross-site links assume the five application ports share a hostname and scheme; if terminating HTTPS, configure the relevant public ports and SHOP_BASE_URL accordingly.
- Build sequentially: `COMPOSE_PARALLEL_LIMIT=1 docker compose build`, then `docker compose up -d`. Alternatively transfer already-built Linux x86-64 images from Docker Desktop.
- Check `docker compose ps` and `docker compose logs --tail=60 SERVICE`; restart gateway after recreating the application containers if needed.
- `docker compose down` stops the stack without deleting the database volume. Never use `down -v` on a deployment whose data must be kept.
- If initialization failed on a completely fresh volume, inspect logs before retrying; do not delete existing data.
## Verification checklist
- Five services respond; PostgreSQL has no published port.
- Shop: demo product list and detail, consent, visit event, links to news/video.
- News and video: personalized recommendation, click to exact product; verify video playback.
- Merchant: create/edit demo product, submit a campaign; admin: approve, check interests, events, CTR and simulated settlement.
- Media/merchant access isolation; student test login and invalid password.
- Outside-browser access using the server address (not localhost), review security, GitHub README and teacher's submission fields.
This configuration was statically inspected; real Docker build/run and external browser testing are still required.
