# CampusHire — Student Placement Management System

A production-ready Spring Boot + MySQL web application complete with CI/CD automation using Git/GitHub, Maven, Jenkins, Docker, and Kubernetes.

---

## 📌 Project Overview
CampusHire provides an end-to-end, role-based placement portal connecting all stakeholders in real time:
* **Student Portal** (Royal Blue Theme): Explore recommended job opportunities, apply with 1-click modal, track submitted application activity timeline, and update student profile.
* **Recruiter Portal** (Emerald Green Theme): Overview hiring metrics, publish new job openings, live-search candidate pipeline and active postings, and review student applicants.
* **TPO Placement Officer Portal** (Warm Orange Theme): Manage upcoming placement drives, review and approve pending company job openings, monitor company verification status, and analyze placement KPIs.
* **Platform Administration** (Royal Purple Theme): Monitor live system activity, audit user registrations, manage the approval queue, review platform usage analytics, and configure platform settings.
* **Role-Based Authentication & Isolation**: Dedicated Sign In and Sign Up pages with strict role access checks. After sign-in, each user is directed **only** to the dashboard corresponding to their role.

---

## 🔐 Demo Credentials (Instant 1-Click Sign In)
The application comes pre-seeded with 4 active demo accounts accessible via the Sign In page or direct 1-click demo login buttons:

| Role | Email | Password | Assigned Dashboard |
| :--- | :--- | :--- | :--- |
| **Student** | `student@campus.edu` | `student123` | `/student` |
| **Recruiter** | `recruiter@tech.com` | `recruiter123` | `/recruiter` |
| **TPO Officer** | `tpo@campus.edu` | `tpo123` | `/tpo` |
| **Administrator** | `admin@campushire.edu` | `admin123` | `/admin` |

New accounts can also be created on the Registration page (`/register`) by selecting any role.

---

## 🛠️ Technology Stack
* **Backend**: Java 25 LTS runtime, Spring Boot 3.4.5 (Spring MVC, Spring Data JPA, Thymeleaf)
* **Database**: MySQL 8.4 (with in-memory H2 for automated testing)
* **Build & Dependency Management**: Apache Maven 3.9
* **Containerization**: Docker & Docker Compose
* **Orchestration**: Kubernetes manifests (Deployment, NodePort Service, PVC, Secret)
* **Continuous Integration**: Jenkins Pipeline (`Jenkinsfile` with Windows & Linux cross-platform support)

---

## 🚀 How to Run the Project

### Option 1: Run with Docker Compose (Recommended & Fastest)
Docker Compose automatically builds the app and provisions a fully-configured MySQL 8.4 container with database schema and credentials ready to use.

1. **Start all services**:
   ```powershell
   docker compose up -d
   ```
2. **Access the Web Portal**:
   Open **[http://localhost:8080](http://localhost:8080)** in your browser.
3. **View logs**:
   ```powershell
   docker compose logs -f app
   ```
4. **Stop services**:
   ```powershell
   docker compose down
   ```
   *(Add `-v` to also reset database volumes: `docker compose down -v`)*

---

### Option 2: Run Locally on Windows (Using Local MySQL)
If you prefer running directly from Maven or Java using your local Windows MySQL Server:

1. **Create the Database and User**:
   Open **MySQL Command Line Client** as `root` and execute:
   ```sql
   CREATE DATABASE IF NOT EXISTS placementdb;
   CREATE USER IF NOT EXISTS 'placement'@'localhost' IDENTIFIED BY 'placement123';
   GRANT ALL PRIVILEGES ON placementdb.* TO 'placement'@'localhost';
   FLUSH PRIVILEGES;
   ```
2. **Run the Application**:
   ```powershell
   mvn spring-boot:run
   ```
   *Or execute the pre-built JAR:*
   ```powershell
   java -jar target/student-placement-0.0.1-SNAPSHOT.jar
   ```
3. Open **[http://localhost:8080](http://localhost:8080)**.

---

### Option 3: Run Locally against Docker's MySQL (Port 3307)
You can run only MySQL in Docker and connect your local Java/Maven app to it:

1. **Start only MySQL in Docker**:
   ```powershell
   docker compose up -d mysql
   ```
2. **Run the Application**:
   ```powershell
   java -Dspring.datasource.url="jdbc:mysql://localhost:3307/placementdb?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC" -jar target/student-placement-0.0.1-SNAPSHOT.jar
   ```

---

## 🧪 Running Automated Tests
The project includes automated JUnit tests configured to use an isolated in-memory H2 database (`application-test.properties`), requiring no live database connection.

Execute the test suite:
```powershell
mvn test
```

---

## ⚙️ Jenkins CI/CD Pipeline Setup

The [`Jenkinsfile`](Jenkinsfile) is configured to work cross-platform on both Windows and Linux agents.

### Jenkins Configuration:
1. Open Jenkins at **[http://localhost:9090](http://localhost:9090)**.
2. Install recommended plugins: **Pipeline**, **Git**, **JUnit**, and **Credentials**.
3. Configure Jenkins tools with a JDK installation named `jdk25` (Java 25) and a Maven installation named `maven3`.
4. **Add Docker Hub Credentials**:
   * Navigate to `Manage Jenkins` → `Credentials` → `System` → `Global credentials`.
   * Add a `Username with password` credential with ID: `dockerhub-creds`.
5. **Create Pipeline Job**:
   * Select `New Item` → `Pipeline`.
   * Under `Pipeline Definition`, choose `Pipeline script from SCM`.
   * Select `Git`, enter repository URL `https://github.com/Rishitha2006-06/student-placement-cicd-project.git`.
   * Set Branch to `*/main` and Script Path to `Jenkinsfile`.
   * Click **Save** and **Build Now**.

### Pipeline Stages:
1. **Checkout**: Clones the latest code from GitHub.
2. **Build**: Compiles the source and packages the JAR (`mvn clean package -DskipTests`).
3. **Test**: Runs automated unit tests and publishes surefire JUnit reports.
4. **Docker Build**: Packages the Spring Boot application into a lightweight, non-root Docker image.
5. **Docker Push**: Authenticates with Docker Hub and pushes versioned images.
6. **Kubernetes Deploy**: Applies manifests to your Kubernetes cluster and monitors rollout status.

---

## ☸️ Kubernetes Deployment

The [`k8s/`](k8s/) folder contains standard Kubernetes manifests:

| File | Purpose |
|---|---|
| [`k8s/namespace.yaml`](k8s/namespace.yaml) | Defines the isolated `placement` namespace |
| [`k8s/mysql-secret.example.yaml`](k8s/mysql-secret.example.yaml) | Database credentials secret |
| [`k8s/mysql.yaml`](k8s/mysql.yaml) | MySQL PVC, Deployment, and ClusterIP Service |
| [`k8s/app-service.yaml`](k8s/app-service.yaml) | NodePort Service exposing port `30080` |
| [`k8s/app-deployment.yaml`](k8s/app-deployment.yaml) | App Deployment with liveness and readiness probes |

### Deployment Steps:
1. **Create Namespace and Secret**:
   ```powershell
   kubectl apply -f k8s/namespace.yaml
   kubectl apply -f k8s/mysql-secret.example.yaml
   ```
2. **Deploy MySQL**:
   ```powershell
   kubectl apply -f k8s/mysql.yaml
   kubectl rollout status deployment/mysql -n placement
   ```
3. **Deploy the Application**:
   ```powershell
   kubectl apply -f k8s/app-service.yaml
   kubectl apply -f k8s/app-deployment.yaml
   kubectl rollout status deployment/student-placement -n placement
   ```
4. **Access the application**:
   * For Docker Desktop / Minikube: Open **[http://localhost:30080](http://localhost:30080)**.
   * Verify all running resources:
     ```powershell
     kubectl get all -n placement
     ```
