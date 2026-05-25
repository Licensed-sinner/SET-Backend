# Render + Railway Deployment Checklist

Quick reference checklist for deploying Student Expense Tracker to production.

---

## ✅ BEFORE DEPLOYMENT

### Local Testing
- [ ] Run `mvn clean package` locally (should complete in ~40 seconds)
- [ ] JAR file created at `target/demo-0.0.1-SNAPSHOT.jar`
- [ ] No compilation errors
- [ ] No security warnings

### Code Verification
- [ ] No hardcoded credentials remaining in code
- [ ] `.env` file is NOT committed to git
- [ ] All sensitive values use environment variables

---

## ✅ RAILWAY MYSQL DATABASE SETUP

### Create Database
- [ ] Railway account created (https://railway.app)
- [ ] MySQL instance provisioned in Railway
- [ ] Database created and initialized
- [ ] Default user and password generated

### Get Connection Details
From Railway dashboard, copy these values:
- [ ] **Host**: `____________`
- [ ] **Port**: `3306`
- [ ] **Username**: `____________`
- [ ] **Password**: `____________`
- [ ] **Database Name**: `____________`

### Convert Connection String
Railway format: `mysql://user:pass@host:port/db`
Convert to JDBC for Spring Boot:
```
jdbc:mysql://HOST:3306/DB_NAME?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
```
**DB_URL (for Render)**: `____________`

---

## ✅ RENDER DEPLOYMENT SETUP

### Connect Repository
- [ ] Render account created (https://render.com)
- [ ] GitHub repository connected to Render
- [ ] Correct branch selected (usually `main` or `master`)

### Create Web Service
- [ ] Service name: `student-expense-tracker` (or preferred name)
- [ ] Environment: `Java 21`
- [ ] Build Command: `mvn clean package`
- [ ] Start Command: `java -jar target/demo-0.0.1-SNAPSHOT.jar`
- [ ] Instance Type: `Starter` (free tier) or `Standard` (paid)

### Configure Environment Variables (in Render dashboard)

**Database Configuration (from Railway):**
- [ ] `DB_URL` = `jdbc:mysql://HOST:3306/DB_NAME?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true`
- [ ] `DB_USERNAME` = `____________`
- [ ] `DB_PASSWORD` = `____________`

**Server Configuration:**
- [ ] `PORT` = `8080` (optional, Render sets automatically)

**JWT Configuration:**
Generate secure secret using: `openssl rand -base64 32`
- [ ] `JWT_SECRET` = `____________` (256-bit minimum)
- [ ] `JWT_EXPIRATION_MS` = `86400000` (1 day)
- [ ] `JWT_REFRESH_EXPIRATION_MS` = `604800000` (7 days)

**CORS Configuration:**
- [ ] `CORS_ALLOWED_ORIGINS` = `https://your-frontend.vercel.app` (your Vercel URL)

**Application Profile:**
- [ ] `SPRING_PROFILES_ACTIVE` = `production`

---

## ✅ RENDER HEALTH CHECK (OPTIONAL)

- [ ] Go to "Health Check" settings
- [ ] Path: `/health`
- [ ] Protocol: `HTTP`
- [ ] Check interval: `60` seconds
- [ ] Unhealthy threshold: `2` attempts

---

## ✅ DEPLOY APPLICATION

- [ ] All environment variables set in Render
- [ ] Click "Create Web Service" or "Deploy"
- [ ] Monitor deployment logs in real-time
- [ ] Wait for "Application is running" message
- [ ] Deployment should complete in 3-5 minutes

---

## ✅ VERIFY DEPLOYMENT

### Health Check
```bash
curl https://your-render-url.onrender.com/health
```
Expected: `{"status":"UP","application":"student-expense-tracker",...}`

### Register Test User
```bash
curl -X POST https://your-render-url.onrender.com/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "password": "TestPassword123!",
    "name": "Test User"
  }'
```

### Login Test
```bash
curl -X POST https://your-render-url.onrender.com/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "password": "TestPassword123!"
  }'
```
Expected: JWT token in response

### Check Logs
- [ ] Render dashboard → Select service → "Logs" tab
- [ ] No error messages visible
- [ ] Application started successfully
- [ ] Database connection established

---

## ✅ CONNECT FRONTEND

Update your Vercel frontend environment variables:

- [ ] `REACT_APP_API_BASE_URL` = `https://your-render-url.onrender.com/api`
- [ ] Or equivalent for your framework

Test API calls from frontend:
- [ ] Authentication endpoints working
- [ ] Protected endpoints returning data
- [ ] No CORS errors in browser console

---

## ✅ POST-DEPLOYMENT

### Monitoring
- [ ] Set up Render alerts (if using Render Pro)
- [ ] Monitor Railway database performance
- [ ] Check application logs daily first week

### Security
- [ ] Verify `.env` file is in `.gitignore`
- [ ] Review JWT secret is strong
- [ ] Confirm CORS is restricted to frontend domain only

### Database
- [ ] Verify database backups are enabled (Railway default)
- [ ] Test database connection stability
- [ ] Monitor connection pool usage

### Documentation
- [ ] Document final Render URL for team
- [ ] Document Railway database credentials (securely)
- [ ] Update team with access procedures

---

## ✅ TROUBLESHOOTING

### Build Fails
- [ ] Check Render logs for error messages
- [ ] Verify `mvn clean package` works locally
- [ ] Ensure Java 21 is specified
- [ ] Check pom.xml for syntax errors

### Database Connection Fails
- [ ] Verify Railway database is running
- [ ] Verify `DB_URL` format is correct
- [ ] Test connection locally with same credentials
- [ ] Check Railway network/firewall settings

### CORS Errors
- [ ] Verify frontend URL matches `CORS_ALLOWED_ORIGINS` exactly
- [ ] Check for trailing slashes or www/non-www differences
- [ ] Update environment variable if needed
- [ ] Redeploy Render service

### Health Check Failing
- [ ] Application isn't starting - check logs
- [ ] Database connection issue - check credentials
- [ ] Check JWT_SECRET is set and valid

---

## 📋 REFERENCE LINKS

| Resource | URL |
|----------|-----|
| Render Dashboard | https://dashboard.render.com |
| Railway Dashboard | https://railway.app |
| Render Docs | https://render.com/docs |
| Railway Docs | https://docs.railway.app |
| Deployment Guide | See `DEPLOYMENT_GUIDE.md` in project |
| Changes Summary | See `DEPLOYMENT_CHANGES.md` in project |

---

## 🔐 SECURITY REMINDERS

1. ⚠️ **Never hardcode secrets** in code or git
2. ⚠️ **Use `.env.example`** as template, not actual values
3. ⚠️ **Rotate JWT_SECRET** periodically
4. ⚠️ **CORS restrictive** - only your frontend domain
5. ⚠️ **Monitor logs** for suspicious activity
6. ⚠️ **Backup database** - Railway has automatic backups
7. ⚠️ **HTTPS only** - Render provides free SSL/TLS

---

## ✅ FINAL VERIFICATION CHECKLIST

Before considering deployment complete:

- [ ] All environment variables are set in Render
- [ ] Health endpoint responds successfully
- [ ] Authentication endpoints work
- [ ] Protected endpoints require valid JWT
- [ ] CORS working with frontend
- [ ] Database connections stable
- [ ] No errors in Render logs
- [ ] No errors in browser console on frontend
- [ ] Team informed of deployment
- [ ] Documentation updated

---

**Once all items are checked, your deployment is complete!**

For issues not covered here, see `DEPLOYMENT_GUIDE.md` or refer to [Render Docs](https://render.com/docs) and [Railway Docs](https://docs.railway.app).

