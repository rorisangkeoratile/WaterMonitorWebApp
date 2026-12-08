# Deploying SmartJojo Water Monitor to Render

The web app runs in Docker on **Payara Micro** (a lightweight, GlassFish-compatible server).
Render has no managed MySQL, so the database is hosted separately on **Aiven** (free MySQL plan).

```
Browser ──► Render (Docker: Payara Micro + ROOT.war) ──TLS──► Aiven MySQL (smartjojo)
```

Files involved: `pom.xml` (Maven build), `Dockerfile`, `deploy/start.sh`, `render.yaml`.
NetBeans/GlassFish still works locally exactly as before.

## 1. Create the database (Aiven, free)

1. Sign up at https://console.aiven.io → **Create service** → **MySQL** → **Free plan**.
2. When it is running, copy from the *Overview* tab: **Host**, **Port**, **User** (`avnadmin`), **Password**.
3. Create the database (PowerShell, using the MySQL client already installed):

   ```powershell
   & "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -h <HOST> -P <PORT> -u avnadmin -p --ssl-mode=REQUIRED -e "CREATE DATABASE smartjojo;"
   ```

4. Import the data. Use `db-export\smartjojo-cloud.dump.sql` (not the plain dump: the cloud copy
   has the `DEFINER` removed and lowercase table names in the stored procedure):

   ```powershell
   cmd /c "`"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe`" -h <HOST> -P <PORT> -u avnadmin -p --ssl-mode=REQUIRED smartjojo < db-export\smartjojo-cloud.dump.sql"
   ```

   To re-export from your local MySQL later:

   ```powershell
   cmd /c "`"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysqldump.exe`" -u root -p --routines --triggers --single-transaction --no-tablespaces --set-gtid-purged=OFF smartjojo > db-export\smartjojo.dump.sql"
   ```
   then remove `DEFINER=...` from `CREATE ... PROCEDURE` and change `INSERT INTO History` to `INSERT INTO history`.

> `db-export/` is git-ignored. It contains real user data — never commit it to the public repo.

## 2. Deploy on Render

1. Push this repo to GitHub.
2. In Render: **New → Blueprint** → pick the `WaterMonitorWebApp` repo (it reads `render.yaml`).
   (Or **New → Web Service** → the repo → Language **Docker**, Instance type **Free**.)
3. Fill in the environment variables:

   | Variable | Value |
   |---|---|
   | `DB_HOST` | Aiven host |
   | `DB_PORT` | Aiven port |
   | `DB_NAME` | `smartjojo` |
   | `DB_USER` | `avnadmin` |
   | `DB_PASSWORD` | Aiven password |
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
