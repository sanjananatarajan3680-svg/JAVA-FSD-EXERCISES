# Approval Workflow React Frontend

React 19 + Vite frontend for the `ApprovalWorkflow-cookies` Spring Boot backend.

## Included
- USER, REVIEWER and ADMIN screens
- Registration and login
- HttpOnly `accessToken` cookie authentication
- CSRF cookie/header support (`XSRF-TOKEN` / `X-XSRF-TOKEN`)
- Request creation, editing, submission, review, assignment and admin actions
- Admin user management
- URL-based filters and pagination

## 1. Configure your backend URL
Open `.env` in this folder and replace `https://YOUR-RENDER-BACKEND-URL` with the exact public URL of your deployed Render backend. Do not add `/api` at the end.

## 2. Requirements
- Node.js 20.19+ (or 22.12+)
- npm

## 3. Install and run
```powershell
npm install
npm run dev
```
Open the local URL printed by Vite (normally `http://localhost:5173`).

## 4. Build for production
```powershell
npm run build
npm run preview
```

## Important
- Do not put the JWT in localStorage. The backend keeps it in an HttpOnly cookie.
- Keep using `localhost` consistently; do not switch between `localhost` and `127.0.0.1`, or cookies may appear to disappear.
- The Vite proxy forwards `/api` requests to your Render backend so the browser and API use the same origin during local development.
- The backend must be awake and deployed. The first request to a free Render service may take time.
- The sample login accounts in the original training guide exist only if the backend database was seeded with that guide's sample data. Otherwise, register a new USER and use the credentials already present in your database for REVIEWER and ADMIN.
