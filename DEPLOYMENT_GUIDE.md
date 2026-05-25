# Deployment Guide: Render + Railway

This document provides step-by-step instructions to deploy the Student Expense Tracker backend to Render with Railway MySQL database.

## Architecture Overview

```
Frontend (Vercel) 
    ↓ (HTTPS)
Render (Spring Boot Application)
    ↓ (TLS)
Railway MySQL Database
```

---

## Prerequisites

- Render account (https://render.com)
- Railway account (https://railway.app)
- GitHub repository with this backend code
- Git installed locally

---

## Step 1: Set Up Railway MySQL Database

### 1.1 Create Railway Account & Project

1. Go to https://railway.app
2. Sign up or log in
3. Click "New Project"
4. Select "Provision MySQL" template

### 1.2 Configure MySQL Database

1. After provisioning, Railway will create a MySQL instance
2. Go to the MySQL service → "Connect" tab
3. Note down these values (you'll need them for Render):
   - **Host**: Found in connection string
   - **Port**: Default 3306
   - **Database**: Railway generates a default DB
   - **Username**: Railway generates a default user
   - **Password**: Railway generates a secure password

### 1.3 View Connection String

Click "Copy" to get the full MySQL connection string. It will look like:
```
mysql://user:password@host.railway.internal:3306/database_name
```

### 1.4 Test Connection (Optional)

You can test the connection locally by updating your `.env` file temporarily:

```bash
# Convert Railway connection string to JDBC format
# railway: mysql://user:pass@host:3306/db
# jdbc:   jdbc:mysql://host:3306/db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
```

---

## Step 2: Set Up Render Application

### 2.1 Connect GitHub Repository

1. Go to https://render.com
2. Sign up or log in
3. Click "New +" → "Web Service"
4. Connect your GitHub repository
5. Select the repository branch

### 2.2 Configure Build & Deploy Settings

Fill in the following:

| Setting | Value |
|---------|-------|
| **Name** | `student-expense-tracker` (or any name) |
| **Environment** | `Java 21` |
| **Build Command** | `mvn clean package` |
| **Start Command** | `java -jar target/demo-0.0.1-SNAPSHOT.jar` |
| **Instance Type** | `Starter` (free tier) |

### 2.3 Set Environment Variables

Click "Environment" and add these variables:

```bash
# Database Configuration (from Railway)
DB_URL=jdbc:mysql://USER:PASSWORD@HOST:3306/DATABASE_NAME?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
DB_USERNAME=YOUR_RAILWAY_USERNAME
DB_PASSWORD=YOUR_RAILWAY_PASSWORD

# Server Configuration
PORT=8080

# JWT Configuration (Generate a secure secret!)
JWT_SECRET=your-256-bit-secret-key-here

# CORS Configuration (Your Vercel frontend URL)
CORS_ALLOWED_ORIGINS=https://your-frontend.vercel.app

# Application Profile
SPRING_PROFILES_ACTIVE=production
```

### 2.4 Add Health Check (Optional but Recommended)

Go to "Health Check" settings:
- **Path**: `/health`
- **Check interval**: 60 seconds

### 2.5 Deploy

Click "Create Web Service" to start the first deployment.

Monitor the deployment logs:
- Click "Logs" tab to view real-time build and startup logs
- Wait for "Application is running" message

---

## Step 3: Verify Deployment

### 3.1 Test Health Endpoint

```bash
curl https://your-render-url.onrender.com/health
```

Expected response:
```json
{
  "status": "UP",
  "application": "student-expense-tracker",
  "timestamp": "2024-05-25T10:30:45.123"
}
```

### 3.2 Test Authentication

```bash
# Register a new user
curl -X POST https://your-render-url.onrender.com/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "password": "SecurePassword123!",
    "name": "Test User"
  }'

# Login
curl -X POST https://your-render-url.onrender.com/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "password": "SecurePassword123!"
  }'
```

### 3.3 Connect Frontend

Update your Vercel frontend to use:
```
https://your-render-url.onrender.com/api
```

---

## Step 4: Configure Custom Domain (Optional)

### 4.1 Add Custom Domain to Render

1. Go to Render dashboard → Your service
2. Click "Settings"
3. Under "Custom Domain", click "Add Custom Domain"
4. Enter your domain (e.g., `api.yourdomain.com`)
5. Follow DNS configuration instructions

### 4.2 Update CORS Configuration

Update the `CORS_ALLOWED_ORIGINS` environment variable:
```
CORS_ALLOWED_ORIGINS=https://your-frontend.vercel.app,https://www.your-frontend.vercel.app
```

---

## Step 5: Troubleshooting

### Issue: Database Connection Fails

**Check:**
1. Verify Railway database is running
2. Verify `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` are correct
3. Check Render logs for connection errors
4. Ensure MySQL port 3306 is accessible (Railway allows it by default)

**Solution:**
```bash
# Copy the exact connection string from Railway
# Convert it to JDBC format (see Step 1.4)
```

### Issue: CORS Errors from Frontend

**Check:**
1. Verify `CORS_ALLOWED_ORIGINS` matches your frontend URL exactly
2. Check for trailing slashes or www vs non-www differences

**Solution:**
```bash
# Update environment variable with exact frontend URLs
CORS_ALLOWED_ORIGINS=https://your-frontend.vercel.app,https://www.your-frontend.vercel.app
```

### Issue: Health Check Failing

**Check:**
1. Application isn't starting
2. Database connection fails during startup

**Solution:**
```bash
# Check Render logs for detailed errors
# Most common: JWT_SECRET not set or too short
# Minimum: 256 bits (32 characters)
```

### Issue: Build Fails in Render

**Check:**
1. Java version compatibility (currently Java 21)
2. Maven dependencies not downloading

**Solution:**
```bash
# Verify locally first
mvn clean package

# Check pom.xml for syntax errors
# Ensure all dependencies are available in Maven Central
```

---

## Environment Variables Reference

| Variable | Required | Example | Notes |
|----------|----------|---------|-------|
| `DB_URL` | Yes | `jdbc:mysql://user:pass@host/db?...` | From Railway |
| `DB_USERNAME` | Yes | Railway username | From Railway |
| `DB_PASSWORD` | Yes | Railway password | From Railway |
| `PORT` | No | `8080` | Render sets automatically |
| `JWT_SECRET` | Yes | 256-bit secret | Generate with `openssl rand -base64 32` |
| `JWT_EXPIRATION_MS` | No | `86400000` | 1 day in milliseconds |
| `JWT_REFRESH_EXPIRATION_MS` | No | `604800000` | 7 days in milliseconds |
| `CORS_ALLOWED_ORIGINS` | No | Frontend URL | Comma-separated list |
| `SPRING_PROFILES_ACTIVE` | No | `production` | Use `production` in Render |

---

## Security Best Practices

1. **Never commit `.env` files** - Always use Render environment variables
2. **Generate secure JWT secrets** - Use 256-bit minimum:
   ```bash
   openssl rand -base64 32
   ```
3. **Use HTTPS only** - Render provides free SSL/TLS
4. **Rotate secrets regularly** - Update JWT_SECRET periodically
5. **Monitor logs** - Check Render logs for suspicious activity
6. **Database backups** - Railway provides automated backups
7. **CORS restrictive** - Only allow your frontend domain

---

## Monitoring & Maintenance

### Render Dashboard

- Monitor CPU and memory usage
- View application logs
- Check deployment history
- Set up alerts (Render Pro)

### Railway Dashboard

- Monitor database connections
- View database logs
- Check storage usage
- Manage backups

---

## Rollback Procedure

If deployment has issues:

1. Render → Services → Your service → "Deployments"
2. Find the previous working deployment
3. Click "Redeploy" next to that deployment
4. Wait for deployment to complete

---

## Additional Resources

- [Render Documentation](https://render.com/docs)
- [Railway Documentation](https://docs.railway.app)
- [Spring Boot in Production](https://spring.io/guides/gs/spring-boot-docker)
- [Flyway Database Migrations](https://flywaydb.org)

---

## Support

For issues not covered here:
1. Check Render logs
2. Check Railway database status
3. Review Spring Boot error messages
4. Contact Render support or Railway support

