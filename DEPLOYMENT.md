# Deploying SmartJojo Water Monitor to Render

The web app runs in Docker on **Payara Micro** (a lightweight, GlassFish-compatible server).
Render has no free MySQL, so the database is hosted separately on **TiDB Cloud Starter**
(free, MySQL-compatible, no card needed). TiDB has no stored procedures, so the old
`sp_CalculateTankHistory` logic now lives in Java (`AnalyticsService.calculateTankHistory`).

```
Browser ──► Render (Docker: Payara Micro + ROOT.war) ──TLS──► TiDB Cloud (smartjojo)
```

Files involved: `pom.xml` (Maven build), `Dockerfile`, `deploy/start.sh`, `render.yaml`.
NetBeans/GlassFish still works locally exactly as before.

## 1. Create the database (TiDB Cloud Starter, free)

1. Sign up at https://tidbcloud.com → create a **Starter** cluster (free).
2. Click **Connect** → choose *General* / *MySQL CLI*, then **Generate Password**. Note the
   **Host**, **Port** (`4000`), **User** (looks like `xxxxxxxx.root`) and **Password**.
3. Create the database and import the data (PowerShell, from the project folder; it asks for the password):

   ```powershell
   $mysql = "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"
   & $mysql -h <HOST> -P 4000 -u <USER> -p --ssl-mode=REQUIRED -e "CREATE DATABASE smartjojo;"
   cmd /c "`"$mysql`" --default-character-set=utf8mb4 -h <HOST> -P 4000 -u <USER> -p --ssl-mode=REQUIRED smartjojo < db-export\smartjojo-tidb.dump.sql"
   ```

   `--default-character-set=utf8mb4` matters: without it the Windows client sends `cp850`, which TiDB rejects.

   To re-export from your local MySQL later (no procedures, so TiDB accepts it):

   ```powershell
   cmd /c "`"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysqldump.exe`" -u root -p --skip-routines --skip-triggers --single-transaction --no-tablespaces --set-gtid-purged=OFF smartjojo > db-export\smartjojo-tidb.dump.sql"
   ```

> `db-export/` is git-ignored. It contains real user data — never commit it to the public repo.

## 2. Deploy on Render

1. Push this repo to GitHub.
2. In Render: **New → Blueprint** → pick the `WaterMonitorWebApp` repo (it reads `render.yaml`).
   (Or **New → Web Service** → the repo → Language **Docker**, Instance type **Free**.)
3. Fill in the environment variables:

   | Variable | Value |
   |---|---|
   | `DB_HOST` | TiDB host |
   | `DB_PORT` | `4000` |
   | `DB_NAME` | `smartjojo` |
   | `DB_USER` | TiDB user (`xxxxxxxx.root`) |
   | `DB_PASSWORD` | TiDB password |
   | `DB_SSL_MODE` | `REQUIRED` (already set) |
   | `BREVO_API_KEY`, `BREVO_FROM_EMAIL` | optional — password-recovery emails; leave empty to just log them |

4. Deploy. The first build takes about 5–10 minutes. The site is then at `https://<service-name>.onrender.com`.

## Notes

- **Free tier sleeps** after 15 minutes without visitors; the first visit after that takes about a minute
  while the server starts. Open the site once before you demo it.
- **No hardware connected:** the dashboards show the stored history; analytics will say
  "No data is currently being received" because there are no live readings.
  If the Arduino is ever reconnected, point it at `https://<your-site>/SensorReadingServlet.do`
  (same parameters as before: `tankId`, `type`, `distance`, `quality`, `tdsValue`).
- **Render's own MySQL is paid** — ignore it; only the web service runs on Render (free).
- **Table names are lowercase** in the entities (`@Table(name = "users")` etc.). Linux MySQL is
  case-sensitive, unlike MySQL on Windows; keep new tables lowercase.
- **Logs:** Render dashboard → your service → *Logs*. Look for `Payara Micro ... ready in`.

## Test locally with Docker (optional)

```bash
docker build -t smartjojo .
docker run -p 8080:8080 -e DB_HOST=host.docker.internal -e DB_NAME=smartjojo \
  -e DB_USER=root -e DB_PASSWORD=<local password> -e DB_SSL_MODE=PREFERRED smartjojo
```
Then open http://localhost:8080.
