# Vibeboard

**Vibeboard** is a full‑stack live leaderboard system built with **Java (Spring Boot)** on the backend and **React/TypeScript** on the frontend. It aggregates scores from a Kafka stream, processes them with Apache Flink, stores the results in Redis, and exposes GraphQL APIs for real‑time interaction. All services export metrics to Prometheus/Grafana.

## Demo
![Demo](assets/images/demo.gif)

## Architecture
![Leaderboard architecture](assets/images/arch.png)

## Project Structure

```
vibeboard/
├── backend
│   ├── ingest-api          # Spring Boot + GraphQL server for ingesting scores
│   ├── read-api            # Spring Boot + GraphQL server for querying leaderboard data
│   └── flink-processor     # Apache Flink job that processes the Kafka stream
├── infra
│   ├── monitoring/         # Prometheus & Grafana dashboards and config
│   │   ├── prometheus.yml
│   │   └── grafana/
│   │       ├── provisioning/
│   │       │   ├── dashboards/json/*.json
│   │       │   └── dashboard.yml
│   │       └── docker-compose.yml
├── frontend                # React/Vite SPA
├── scripts/
│   └── smoke-e2e.sh        # End‑to‑end smoke test script
└── docker-compose.yml      # Docker services for dev/test
```

### Backend Services (Java Spring Boot)

| Service | Purpose | Key Files |
|---------|---------|-----------|
| `ingest-api` | Accepts score submissions via GraphQL mutation and writes to Kafka. | `src/graphql/ingest.ts`, `Dockerfile`, Java sources in `src/main/java/...` |
| `read-api`   | Provides leaderboard queries via GraphQL. | `src/graphql/read.ts`, `Dockerfile`, Java sources in `src/main/java/...` |
| `flink-processor` | Consumes the ingest topic, aggregates scores, and updates Redis. | `src/main/java/...`, `build.gradle.kts` |

### Frontend

* Built with **React** + **TypeScript**, bundled by **Vite**.
* Uses **Apollo Client** to interact with GraphQL APIs.
* Styling is pure CSS; the UI is responsive and uses flex/grid layouts.

---

## Monitoring (Prometheus & Grafana)

The `infra/monitoring` folder contains configuration for Prometheus and Grafana:

- **Prometheus** (`prometheus.yml`) scrapes metrics from Kafka, Zookeeper, Redis, Flink, and the APIs.
- **Grafana** is pre‑configured with dashboards:
  - `flink.json` – Flink job statistics
  - `kafka-exporter.json` – Kafka consumer/producer metrics
  - `dashboard.yml` – Dashboard layout

### Running Monitoring Locally

You can bring up Prometheus and Grafana as part of the main Docker Compose:

```bash
docker compose --profile monitoring --profile full up -d
```

This will start all services defined in the **monitoring** and **full** profiles, including Kafka, Zookeeper, Redis, Flink, the two Spring Boot APIs, Prometheus, Grafana, and the React frontend.  
The services will run in detached mode.

If you prefer to run only Grafana, navigate into `infra/monitoring/grafana` and use the provided Docker Compose file:

```bash
cd infra/monitoring/grafana
docker compose up --build
```

Grafana will automatically load the dashboards from the `provisioning/dashboards/json` directory.

---

## Getting Started

> Ensure Docker Desktop and Node.js (v18+) are installed on your machine.

### 1. Clone the repository

```bash
git clone https://github.com/your-org/vibeboard.git
cd vibeboard
```

### 2. Install dependencies

```bash
# Backend services (Java & Spring Boot)
./gradlew :ingest-api:installDist
./gradlew :read-api:installDist
./gradlew :flink-processor:installDist

# Frontend
cd frontend
npm install
```

### 3. Run the application (dev)

All components are Docker‑ized, but you can also run them locally.

#### Using Docker Compose

```bash
docker compose --profile monitoring --profile full up -d
```

This starts:

* `ingest-api` at `http://localhost:8080/graphql`
* `read-api` at `http://localhost:8082/graphql`
* Kafka & Zookeeper (via docker‑compose)
* Redis
* Flink job (`flink-processor`)
* Prometheus and Grafana dashboards
* Vite dev server for frontend (`npm run dev --prefix frontend`)

#### Running Frontend Only

```bash
cd frontend
npm run dev
```

The app will be available at `http://localhost:5173`.

---

## Building Docker Images

Build each service:

```bash
# In the project root
docker build -t vibeboard/ingest-api ./ingest-api
docker build -t vibeboard/read-api ./read-api
docker build -t vibeboard/flink-processor ./flink-processor
docker build -t vibeboard/frontend ./frontend
```

---

## End‑to‑End Smoke Test

The repository ships a shell script that spins up the entire stack and performs a quick integration check.

```bash
./scripts/smoke-e2e.sh
```

This will:

1. Start Docker services.
2. Submit a score via GraphQL mutation.
3. Query the leaderboard to confirm the score appears.
4. Tear down the environment.

---

## Contributing

Feel free to submit issues or pull requests. For major changes, please open an issue first to discuss your approach.

### Coding Style

* Java code follows Spring Boot conventions and is compiled with Gradle (`build.gradle.kts`).
* TypeScript with strict type checking (`tsconfig.json`).
* ESLint and Prettier are configured – run `npm run lint` before committing.
* Gradle wrapper is used for backend builds; ensure you use the same JDK version as specified in `gradlew`.

---

## License

MIT © 2026 Vibeboard Project Team