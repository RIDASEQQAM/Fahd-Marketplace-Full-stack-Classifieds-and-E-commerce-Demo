# Fahd Marketplace — Full‑stack Classifieds & E‑commerce Demo

A concise, full‑stack marketplace application featuring a Spring Boot backend and a Create React App frontend. Users can browse categories, post product listings (annonces), and manage accounts — a practical demo intended for learning, prototyping, or as a starter template for small marketplace projects.

---

## Project structure

- `FahdMarketplace/` — Spring Boot backend (Java, Maven)
  - `src/main/java` — application sources
  - `src/main/resources/application.properties` — backend configuration
- `lahrachfront/` — React frontend (Create React App)
  - `package.json` — frontend scripts and deps
  - `src/` — React source files

---

## Quick start (Windows / PowerShell)

Backend (from repo root):

```powershell
cd FahdMarketplace
.\mvnw.cmd spring-boot:run
```

Frontend:

```powershell
cd lahrachfront
npm install
npm start
```

By default the backend runs on port `8080` and the frontend on `3000`.

---

## Build for production

Backend package:

```powershell
cd FahdMarketplace
.\mvnw.cmd package
```

Frontend build:

```powershell
cd lahrachfront
npm run build
```

---

## Tests

Run backend tests:

```powershell
cd FahdMarketplace
.\mvnw.cmd test
```

Run frontend tests:

```powershell
cd lahrachfront
npm test
```

---

## Configuration

- Backend configuration is in `FahdMarketplace/src/main/resources/application.properties` (DB URL, credentials, ports, etc.).
- Frontend may require API base URL updates in `lahrachfront/src` depending on how the React app calls the backend.

---

## Suggested repository title & short description

- Title: Fahd Marketplace — Full‑stack Classifieds & E‑commerce Demo
- Short description (for GitHub repository): "Full‑stack marketplace demo with Spring Boot backend and React frontend for posting, browsing, and managing product listings and categories. Ideal as a learning project or starter template."

---

## Contribution & License

Contributions welcome — open issues or pull requests. Add a `CONTRIBUTING.md` if you want contribution guidelines. Consider using the MIT license for a permissive, public-friendly license.

---

If you want I can also:

- Add a short `CONTRIBUTING.md` and `LICENSE` (MIT) file.
- Replace the existing `lahrachfront/README.md` with a frontend-specific README while keeping this top-level README.

