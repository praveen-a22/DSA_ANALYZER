# DSA Analyzer - Deployment & Production Operations Guide

This guide walks you through deploying the DSA Analyzer full-stack platform into production environments.

---

## 1. Architectural Overview & System Requirements

DSA Analyzer comprises four main application layers:
1. **Frontend**: React 18 + Vite SPA served via Nginx.
2. **Backend**: Spring Boot 3.3.5 REST API running on Java 17.
3. **Database**: MySQL 8.0 relational database with Flyway schema versioning.
4. **Execution Sandbox**: Judge0 CE 1.13.1 (with PostgreSQL 13 metadata store and Redis 6 task queue).
5. **AI Diagnosis**: OpenRouter API integration.

### Minimum Hardware Sizing
| Environment | vCPU | RAM | Disk | Notes |
| :--- | :--- | :--- | :--- | :--- |
| **Development / Test** | 2 | 4 GB | 20 GB SSD | Uses `JUDGE0_MOCK_MODE=true` & `OPENROUTER_MOCK_MODE=true` |
| **Production (Full Stack)** | 4 | 8 GB | 50 GB NVMe | Full Judge0 sandbox compilation + concurrent worker threads |

---

## 2. Crucial Judge0 Hosting Constraints

> [!WARNING]
> Judge0 relies on Linux Kernel **Control Groups (cgroups)** and **seccomp** profiles to sandbox user code execution, isolate processes, and enforce strict CPU and memory limits.

1. **Linux OS Requirement**:
   - Judge0 worker containers **must** run on a native Linux host (Ubuntu 22.04 LTS or 24.04 LTS recommended) or Linux VM with WSL2.
   - It cannot be deployed on managed serverless container platforms (e.g. AWS Fargate, Google Cloud Run, Heroku, standard Render/Railway containers) that block privileged mode or deny mounting `/sys/fs/cgroup`.
2. **Privileged Mode & Cgroup Mount**:
   - The `judge0-worker` container requires `privileged: true` and a read-only bind mount of `/sys/fs/cgroup:/sys/fs/cgroup:ro`.
3. **cgroup v1 vs cgroup v2**:
   - Modern Linux distributions use unified cgroup v2 by default. Judge0 CE 1.13.1 supports both cgroups v1 and v2, but if cgroup memory errors occur, append `systemd.unified_cgroup_hierarchy=0` to `/etc/default/grub` and run `sudo update-grub && sudo reboot`.

---

## 3. Production Deployment on AWS EC2

### Step 1: Provision an EC2 Instance
- **Instance Type**: `t3.xlarge` (4 vCPUs, 16 GB RAM) or `t3.medium` (2 vCPUs, 4 GB RAM minimum).
- **AMI**: Ubuntu Server 22.04 LTS (HVM), SSD Volume Type.
- **Storage**: At least 30 GB gp3 SSD.
- **Security Group Inbound Rules**:
  - `SSH (22)`: Your administrative IP only.
  - `HTTP (80)`: `0.0.0.0/0` (Public web traffic).
  - `HTTPS (443)`: `0.0.0.0/0` (Public SSL web traffic).
  - *Keep 3306, 2358, 5432, 6379, 8080 closed to the internet*.

### Step 2: Install Docker & Docker Compose on Ubuntu
```bash
# Update repositories and install prerequisites
sudo apt-get update
sudo apt-get install -y ca-certificates curl gnupg lsb-release

# Add Docker's official GPG key
sudo install -m 0755 -d /etc/apt/keyrings
curl -fsSL https://download.docker.com/linux/ubuntu/gpg | sudo gpg --dearmor -o /etc/apt/keyrings/docker.gpg
sudo chmod a+r /etc/apt/keyrings/docker.gpg

# Set up the repository
echo \
  "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.gpg] https://download.docker.com/linux/ubuntu \
  $(lsb_release -cs) stable" | sudo tee /etc/apt/sources.list.d/docker.list > /dev/null

# Install Docker Engine and Docker Compose plugin
sudo apt-get update
sudo apt-get install -y docker-ce docker-ce-cli containerd.io docker-buildx-plugin docker-compose-plugin

# Allow current user to run Docker without sudo
sudo usermod -aG docker $USER
newgrp docker
```

### Step 3: Clone Repository and Configure Environment
```bash
git clone https://github.com/your-username/dsa-analyzer.git /opt/dsa-analyzer
cd /opt/dsa-analyzer

# Copy environment file
cp .env.example .env

# Edit production credentials
nano .env
```
Ensure you change:
- `DB_PASSWORD`: Strong random alphanumeric password.
- `JWT_SECRET`: Random 64-hex-character string (`openssl rand -hex 32`).
- `OPENROUTER_API_KEY`: Your live OpenRouter key.
- `OPENROUTER_MOCK_MODE`: `false`.
- `JUDGE0_MOCK_MODE`: `false`.
- `CORS_ALLOWED_ORIGINS`: `https://yourdomain.com`.

### Step 4: Boot the Stack
```bash
docker compose up --build -d
```

### Step 5: Verify Running Services
```bash
docker compose ps
docker compose logs -f backend
```
Test health status:
```bash
curl http://localhost:8080/api/v1/health
```

---

## 4. Setting up SSL with Let's Encrypt & Certbot

To serve your application securely over HTTPS:
1. Install Certbot on the host:
   ```bash
   sudo apt-get install -y certbot python3-certbot-nginx
   ```
2. Point your domain A-record to the EC2 Public IPv4 address.
3. Obtain an SSL certificate:
   ```bash
   sudo certbot certonly --standalone -d yourdomain.com -d www.yourdomain.com
   ```
4. Mount certificates into `frontend/nginx.conf` and update `ports` in `docker-compose.yml` to expose `443:443`.

---

## 5. Alternative PaaS Deployment (Render / Railway)

If hosting on managed cloud platforms (such as Render or Railway):
1. **Frontend & Backend**:
   - Backend can be deployed as a Docker Web Service on Render/Railway.
   - Database can use Render/Railway managed MySQL.
   - Frontend can be deployed as a Static Site or Docker Web Service.
2. **Judge0 Sandboxing on PaaS**:
   - Because managed PaaS does not allow Docker-in-Docker or raw `/sys/fs/cgroup` access, use the hosted [Judge0 Cloud API](https://ce.judge0.com/) via RapidAPI:
     ```env
     JUDGE0_MOCK_MODE=false
     JUDGE0_API_URL=https://judge0-ce.p.rapidapi.com
     JUDGE0_API_KEY=your_rapidapi_key_here
     JUDGE0_API_HOST=judge0-ce.p.rapidapi.com
     ```
   - Set `JUDGE0_MOCK_MODE=false` in the backend environment.
