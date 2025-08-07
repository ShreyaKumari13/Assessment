# 🐳 Docker Setup Guide for Ticketing System

This guide will help you set up and run the Enterprise Ticketing System using Docker and Docker Compose.

## 📋 Prerequisites

- **Docker**: Version 20.10 or higher
- **Docker Compose**: Version 2.0 or higher
- **Git**: For cloning the repository
- **4GB RAM**: Minimum for running all services

### Installing Docker

#### Windows
1. Download Docker Desktop from [docker.com](https://www.docker.com/products/docker-desktop)
2. Run the installer and follow the setup wizard
3. Restart your computer when prompted
4. Verify installation: `docker --version`

#### macOS
```bash
# Using Homebrew
brew install --cask docker

# Or download from docker.com
```

#### Linux (Ubuntu/Debian)
```bash
# Install Docker
curl -fsSL https://get.docker.com -o get-docker.sh
sudo sh get-docker.sh

# Install Docker Compose
sudo curl -L "https://github.com/docker/compose/releases/latest/download/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose
sudo chmod +x /usr/local/bin/docker-compose
```

## 🚀 Quick Start

### 1. Clone and Setup
```bash
git clone <your-repo-url>
cd ticketing-system

# Copy environment file
cp .env.example .env
```

### 2. Configure Environment
Edit the `.env` file with your settings:
```bash
# Database Configuration
POSTGRES_PASSWORD=your_secure_password_here
REDIS_PASSWORD=your_redis_password_here
JWT_SECRET=your_very_long_jwt_secret_key_here
```

### 3. Build and Run

#### Option A: Using Build Scripts (Recommended)
```bash
# Linux/macOS
chmod +x docker-build.sh
./docker-build.sh

# Windows
docker-build.bat
```

#### Option B: Manual Commands
```bash
# Build the application
./gradlew clean build -x test

# Build and start containers
docker-compose up -d --build
```

## 📁 Docker Files Overview

```
├── Dockerfile                 # Multi-stage build for Spring Boot app
├── docker-compose.yml         # Development environment
├── docker-compose.prod.yml    # Production environment
├── .dockerignore              # Files to exclude from Docker build
├── .env.example               # Environment variables template
├── docker/
│   ├── init-db.sql           # Database initialization
│   ├── nginx.conf            # Nginx load balancer config
│   └── postgresql.conf       # PostgreSQL optimization
├── docker-build.sh           # Build script (Linux/macOS)
└── docker-build.bat          # Build script (Windows)
```

## 🔧 Available Commands

### Development Environment
```bash
# Start all services
docker-compose up -d

# View logs
docker-compose logs -f

# Stop services
docker-compose down

# Rebuild and restart
docker-compose up -d --build

# Remove volumes (⚠️ deletes data)
docker-compose down -v
```

### Production Environment
```bash
# Start production environment
docker-compose -f docker-compose.prod.yml up -d

# Scale application instances
docker-compose -f docker-compose.prod.yml up -d --scale app=3

# View production logs
docker-compose -f docker-compose.prod.yml logs -f
```

## 🌐 Service URLs

Once running, access these URLs:

| Service | URL | Description |
|---------|-----|-------------|
| **Application** | http://localhost:8080 | Main API |
| **Swagger UI** | http://localhost:8080/swagger-ui.html | API Documentation |
| **Health Check** | http://localhost:8080/actuator/health | Service Health |
| **PostgreSQL** | localhost:5432 | Database |
| **Redis** | localhost:6379 | Cache |

## 🔍 Monitoring and Debugging

### View Container Status
```bash
docker-compose ps
```

### Check Container Logs
```bash
# All services
docker-compose logs -f

# Specific service
docker-compose logs -f app
docker-compose logs -f postgres
docker-compose logs -f redis
```

### Execute Commands in Containers
```bash
# Access application container
docker-compose exec app bash

# Access database
docker-compose exec postgres psql -U ticketing_user -d ticketing_system

# Access Redis
docker-compose exec redis redis-cli
```

### Health Checks
```bash
# Application health
curl http://localhost:8080/actuator/health

# Database health
docker-compose exec postgres pg_isready -U ticketing_user

# Redis health
docker-compose exec redis redis-cli ping
```

## 🔒 Security Considerations

### Development Environment
- Default passwords are used (change for production)
- All ports are exposed for debugging
- Debug logging is enabled

### Production Environment
- Use strong passwords in `.env` file
- Enable HTTPS with SSL certificates
- Restrict port exposure
- Use production logging levels
- Enable rate limiting via Nginx

## 📊 Performance Tuning

### Resource Limits
The production compose file includes resource limits:
```yaml
deploy:
  resources:
    limits:
      memory: 1.5G
      cpus: '1.0'
    reservations:
      memory: 512M
      cpus: '0.5'
```

### Database Optimization
PostgreSQL is configured with optimized settings in `docker/postgresql.conf`:
- Connection pooling
- Memory allocation
- Query optimization
- Logging configuration

## 🛠️ Troubleshooting

### Common Issues

#### Port Already in Use
```bash
# Check what's using the port
netstat -tulpn | grep :8080

# Kill the process or change port in docker-compose.yml
```

#### Out of Memory
```bash
# Check Docker memory usage
docker stats

# Increase Docker Desktop memory allocation
# Or reduce JVM heap size in Dockerfile
```

#### Database Connection Issues
```bash
# Check if PostgreSQL is ready
docker-compose exec postgres pg_isready

# View database logs
docker-compose logs postgres

# Reset database
docker-compose down -v
docker-compose up -d
```

#### Application Won't Start
```bash
# Check application logs
docker-compose logs app

# Rebuild without cache
docker-compose build --no-cache app
docker-compose up -d
```

## 🔄 Data Persistence

### Volumes
Data is persisted in Docker volumes:
- `postgres_data`: Database files
- `redis_data`: Redis persistence
- `app_logs`: Application logs

### Backup and Restore
```bash
# Backup database
docker-compose exec postgres pg_dump -U ticketing_user ticketing_system > backup.sql

# Restore database
docker-compose exec -T postgres psql -U ticketing_user ticketing_system < backup.sql
```

## 🚀 Deployment Options

### Single Server Deployment
Use `docker-compose.prod.yml` with Nginx load balancer

### Container Orchestration
- **Kubernetes**: Convert compose files to K8s manifests
- **Docker Swarm**: Use for multi-node deployment
- **Cloud Services**: AWS ECS, Azure Container Instances, GCP Cloud Run

## 📞 Support

If you encounter issues:
1. Check the logs: `docker-compose logs -f`
2. Verify environment variables in `.env`
3. Ensure Docker has sufficient resources
4. Check firewall/antivirus settings
5. Restart Docker Desktop if needed


