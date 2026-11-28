# 🛒 Shelfies - AI-Powered Inventory Management System

An inventory management system that uses **YOLOv8 object detection** to identify products from a photo and keep stock counts up to date automatically.

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1-6db33f)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Neon-336791)
![Python](https://img.shields.io/badge/Python-3.12-blue)
![React](https://img.shields.io/badge/React-18.3-61dafb)
![YOLOv8](https://img.shields.io/badge/YOLOv8-Ultralytics-orange)

---

## 🌟 Features

- **AI-Powered Detection** - Custom-trained YOLOv8 model recognizes 294 different products
- **User Accounts** - Sign up / log in with JWT authentication; every scan is linked to the user who made it
- **Real-Time Analytics** - Dashboard with total stock, categories, low-stock alerts and scans today
- **Cloud Database** - PostgreSQL on Neon, reachable from any machine
- **Smart Search** - Filter products by category or name
- **Scan History** - Every scan is stored with confidence, time and user
- **13 Product Categories** - Organized classification system
- **Docker Support** - Whole app runs with one command

---

## 🏗️ Architecture

```
┌──────────────┐  JWT   ┌──────────────────────┐  HTTP   ┌──────────────────┐
│   React UI   │ ─────> │  Spring Boot backend │ ──────> │  Python AI       │
│  (frontend)  │ <───── │  (REST API, auth,    │ <────── │  service (Flask  │
│   :5173      │        │   business logic)    │         │  + YOLOv8) :5000 │
└──────────────┘        │       :8081          │         └──────────────────┘
                        └──────────┬───────────┘
                                   ▼
                        ┌──────────────────────┐
                        │  PostgreSQL (Neon)   │
                        └──────────────────────┘
```

- **Frontend** only talks to the Spring Boot backend.
- **Backend** owns everything: users, login, products, scan history, stats. When an image is scanned it asks the AI service *what* the product is, then updates the database itself.
- **AI service** only does detection: image in, `{ productName, category, confidence }` out. It has no database.

### What happens on a scan
```
POST /api/ai/detect { image }        (with "Authorization: Bearer <token>")
  1. backend sends the image to the AI service  -> "Nestle Koko Krunch Chocolate", Cereals, 57%
  2. backend finds the product (or creates it) and adds 1 to its count
  3. backend saves a scan_history row linked to the logged-in user
  <- { productName, category, confidence, currentCount }
```

---

## 🚀 Tech Stack

| Part | Tech |
|---|---|
| **Backend** | Java 21, Spring Boot 4.1 (Web MVC, Data JPA, Security, Validation), JWT (jjwt), Lombok, springdoc / Swagger |
| **Database** | PostgreSQL on [Neon](https://neon.tech) (tables are created automatically by Hibernate) |
| **AI service** | Python 3.12, Flask, Ultralytics YOLOv8, PyTorch 2.5 (CPU), Pillow |
| **Frontend** | React 18, Vite, Tailwind CSS, Chart.js, Axios |
| **Deployment** | Docker, Docker Compose, nginx |

---

## 📦 Running locally (without Docker)

You run 3 things, each in its own terminal: **backend**, **AI service**, **frontend**.

### Prerequisites
- **Java 21** (IntelliJ can download it for you)
- **Python 3.12** (exactly 3.12: `numpy 1.26.4` does not install on 3.13+). Tick *"Add Python to PATH"* when installing.
- **Node.js 18+**
- A free **Neon** project (https://neon.tech)

### 1. Database (Neon)
Create a project on Neon. No tables needed: Spring Boot creates them on its first start.

From the Neon dashboard copy the connection string. It looks like:
```
postgresql://neondb_owner:PASSWORD@ep-xxxx-pooler.region.aws.neon.tech/neondb?sslmode=require
```
Java needs it in **JDBC form**, with the user and password split out:
```
DB_URL=jdbc:postgresql://ep-xxxx-pooler.region.aws.neon.tech/neondb?sslmode=require
DB_USERNAME=neondb_owner
DB_PASSWORD=PASSWORD
```
(add `jdbc:` in front, remove `user:password@`, keep `?sslmode=require`, drop `&channel_binding=require`)

### 2. Backend (Spring Boot)
```powershell
cd backend
copy .env.example .env      # then fill in DB_URL, DB_USERNAME, DB_PASSWORD, JWT_SECRET
.\mvnw spring-boot:run
```
Or run `ShelfiesBackendApplication` from IntelliJ. Either put the values in `backend/.env` (make sure the run configuration's **working directory** is the `backend` folder) or add them as environment variables in the run configuration.

`JWT_SECRET` must be a Base64 string of at least 32 bytes. Generate one in PowerShell:
```powershell
[Convert]::ToBase64String((1..48 | ForEach-Object { Get-Random -Max 256 }))
```

Ready when you see `Started ShelfiesBackendApplication`. Runs on **http://localhost:8081**.

### 3. AI service (Python)
First time only:
```powershell
cd ai-service
python -m venv .venv
.venv\Scripts\python.exe -m pip install -r requirements.txt
```
Every time:
```powershell
cd ai-service
.venv\Scripts\python.exe app.py
```
(or `.venv\Scripts\activate` and then `python app.py`; on macOS/Linux: `source .venv/bin/activate`)

Ready when you see `Model loaded with 294 classes`. Runs on **http://localhost:5000**.

### 4. Frontend (React)
```powershell
cd frontend
npm install        # first time only
npm run dev
```
Open **http://localhost:5173**, sign up, and start scanning.

### Check everything is connected
Open http://localhost:8081/api/health:
```json
{"status":"healthy","database":"connected","aiService":"up"}
```

---

## 🐳 Running with Docker

One command starts the AI service, backend and frontend. The database stays on Neon.

1. Create `backend/.env` from `backend/.env.example` (same values as above).
2. Start Docker Desktop, then from the project root:
```powershell
docker compose up --build -d
```
3. Open **http://localhost**

```powershell
docker compose logs -f backend    # see logs of one service
docker compose down               # stop everything
```

In Docker, nginx serves the React app and forwards `/api/...` to the backend container, so the browser only ever talks to `http://localhost`. The AI service is not exposed outside Docker; only the backend can reach it. The backend is still published on port 8081 for Postman / Swagger.

> The first build takes a while (Maven dependencies, PyTorch). Later builds use the cache.

---

## 🔌 API Endpoints

Base URL: `http://localhost:8081/api`. Interactive docs: **http://localhost:8081/swagger-ui/index.html**

🔒 = needs `Authorization: Bearer <token>` (get the token from `/auth/login`)

### Auth
| Method | Endpoint | Body | Description |
|---|---|---|---|
| POST | `/auth/register-user` | `{fullName, username, email, password}` | Create an account (password ≥ 8 chars) |
| POST | `/auth/login` | `{usernameOrEmail, password}` | Returns `{token, message}` |
| GET 🔒 | `/auth/me` | | Full name of the logged-in user |
| POST 🔒 | `/auth/logout` | | Revokes the current token |

### Scanning & inventory
| Method | Endpoint | Description |
|---|---|---|
| POST 🔒 | `/ai/detect` | Body `{image: "<base64>"}`. Detects the product, adds 1 to its count, saves the scan |
| GET 🔒 | `/products?category=&search=` | All products, both filters optional |
| GET 🔒 | `/products/{id}` | One product |
| PUT 🔒 | `/products/{id}` | Body `{count: 10}`, manually set the stock count |
| DELETE 🔒 | `/products/{id}` | Delete a product and its scan history |
| GET 🔒 | `/history?limit=50&productId=` | Latest scans, newest first |
| GET 🔒 | `/stats` | `{totalProducts, uniqueProducts, categories, lowStock, scannedToday}` |
| GET | `/health` | Status of backend, database and AI service |

### Admin (role `ADMIN`)
| Method | Endpoint | Description |
|---|---|---|
| GET 🔒 | `/users/all` | List users (never includes passwords) |
| DELETE 🔒 | `/users/{id}` | Delete a user (their scans are kept, unlinked) |

New users always get role `USER`. To make someone admin, run in Neon's SQL editor and log in again:
```sql
UPDATE users SET role = 'ADMIN' WHERE username = 'your_username';
```

### Error format
Errors come back as `{ "code": "...", "message": "..." }` with a proper status:
`400` invalid input / no product detected · `401` not logged in or wrong password · `403` not allowed · `404` not found · `409` username/email taken · `503` AI service down.
Validation errors return `{ "field": "message" }`.

---

## 🗂️ Project Structure
```
shelfies/
├── backend/                         # Spring Boot (Java 21)
│   ├── src/main/java/com/shelfies/backend/
│   │   ├── ai/                      # /api/ai/detect: calls the Python service, saves the scan
│   │   ├── auth/                    # register, login, JWT token entity
│   │   ├── user/                    # users, admin endpoints
│   │   ├── product/                 # products CRUD + filters
│   │   ├── history/                 # scan history
│   │   ├── stats/                   # dashboard numbers
│   │   ├── health/                  # /api/health
│   │   ├── Security/                # Spring Security config, JWT filter, logout
│   │   ├── config/                  # RestTemplate, CORS
│   │   └── exception/               # custom exceptions + GlobalExceptionHandler
│   ├── src/main/resources/application.yaml
│   ├── .env.example                 # template for backend/.env (git-ignored)
│   ├── Dockerfile
│   └── pom.xml
│
├── ai-service/                      # Python, detection only
│   ├── app.py                       # /api/detect, /api/health
│   ├── utils.py                     # class id -> category mapping
│   ├── config.py
│   ├── models/best.pt               # trained YOLOv8 model (294 classes)
│   ├── requirements.txt
│   └── Dockerfile
│
├── frontend/                        # React + Vite
│   ├── src/
│   │   ├── pages/                   # Login, Signup, Dashboard, Scanning, Database
│   │   ├── components/              # Sidebar, charts, product list
│   │   ├── utils/api.js             # all backend calls (adds the JWT automatically)
│   │   ├── utils/auth.js            # token storage
│   │   └── App.jsx
│   ├── nginx.conf                   # used in Docker
│   └── Dockerfile
│
├── docker-compose.yml
└── README.md
```

---

## 📊 Database Schema

Created automatically by Hibernate (`ddl-auto: update`).

```
users         (user_id PK, full_name, username UNIQUE, email UNIQUE, password [bcrypt], role, created_at)
token         (id PK, token, token_type, expired, revoked, userid FK -> users)
products      (product_id PK, name UNIQUE, category, class_id, count, created_at, last_updated)
scan_history  (scan_id PK, product_id FK -> products, user_id FK -> users [nullable], confidence, scanned_at)
```

---

## 🎓 Product Categories

1. 🐟 Seafood & Meat Products
2. 🥛 Dairy & Milk Products
3. 🥤 Beverages (Non-Alcoholic)
4. 🍎 Fruits
5. 🥬 Vegetables
6. 🍫 Snacks & Confectionery
7. 🍜 Instant Foods & Noodles/Pasta
8. 🍞 Bakery & Pastries
9. 🧂 Sauces, Condiments & Seasonings
10. 🥣 Cereals
11. 🥚 Eggs & Tofu
12. 🍄 Mushrooms
13. 🍺 Alcoholic Beverages

---

## 🔧 Configuration

### Backend (`backend/.env` or environment variables)
| Variable | Required | Default | Description |
|---|---|---|---|
| `DB_URL` | ✅ | | JDBC URL, e.g. `jdbc:postgresql://HOST/neondb?sslmode=require` |
| `DB_USERNAME` | ✅ | | Neon user |
| `DB_PASSWORD` | ✅ | | Neon password |
| `JWT_SECRET` | ✅ | | Base64 key, ≥ 32 bytes |
| `AI_SERVICE_URL` | | `http://localhost:5000/api/detect` | |
| `AI_SERVICE_HEALTH_URL` | | `http://localhost:5000/api/health` | |
| `CORS_ORIGINS` | | `http://localhost:5173,http://localhost` | Frontend URLs allowed to call the API |

### AI service (`ai-service/.env`, optional)
`CONFIDENCE_THRESHOLD` (default `0.1`), `MODEL_PATH` (default `models/best.pt`).

### Frontend (`frontend/.env`, optional)
`VITE_API_URL` (default `http://localhost:8081/api`).

**Never commit any `.env` file.** They are git-ignored; only the `.env.example` templates are committed.

---

## 🐛 Troubleshooting

**Backend won't start / can't connect to the database**
- `DB_URL` must start with `jdbc:postgresql://` and must **not** contain `user:password@`. See [Database (Neon)](#1-database-neon).
- Neon's free tier sleeps after ~5 minutes idle; the first request after that is a bit slower. That's normal.

**`Could not resolve placeholder 'JWT_SECRET'`**: the environment variables aren't reaching Spring. Check `backend/.env` exists and IntelliJ's working directory is `backend`, or set them in the run configuration.

**`Python was not found; run without arguments to install from the Microsoft Store`**
- Close and reopen the terminal (or restart IntelliJ) after installing Python.
- Or turn off the "python.exe" / "python3.exe" aliases in *Settings → Apps → Advanced app settings → App execution aliases*.

**`ModuleNotFoundError: No module named 'flask'`**: you're using the global Python instead of the venv. Run `.venv\Scripts\python.exe app.py`.

**`running scripts is disabled on this system`** (when activating the venv): run once
`Set-ExecutionPolicy -Scope CurrentUser RemoteSigned`

**AI service crashes with `Weights only load failed`**: torch is too new. `requirements.txt` pins `torch==2.5.1`; reinstall with `pip install -r requirements.txt`. (PyTorch 2.6+ can't load models saved with ultralytics 8.1.)

**Scan says "AI service is not reachable"**: the Python service isn't running (or not on port 5000). Check http://localhost:8081/api/health.

**Frontend keeps sending you back to the login page**: your token expired (24 h) or the backend was restarted with a different `JWT_SECRET`. Just log in again.

---

## 🚧 Known Limitations

- **Model accuracy**: proof-of-concept model with moderate accuracy (~35-45%). Better results need more training data.
- **One product per scan**: only the most confident detection in an image is counted.
- **Shared inventory**: all users see and update the same stock; there are no separate stores/teams.
- **No admin UI**: admin endpoints exist in the API but there is no admin page in the frontend yet.

---

## 📸 Screenshots

### Dashboard
![Dashboard](screenshots/dashboard.png)

### Product Scanning
![Scanning](screenshots/scanning.png)

### Database View
![Database](screenshots/database.png)

---

## 💡 About This Project

Started as a Flask + React project, then migrated to a **Spring Boot backend** with a separate **Python AI microservice**. It demonstrates:
- REST API design with Spring Boot, Spring Data JPA and Spring Security (JWT)
- Splitting an ML model into its own service
- Cloud PostgreSQL (Neon)
- Full-stack integration with React
- Containerisation with Docker Compose
