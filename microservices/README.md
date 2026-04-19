# Cloud-Native Microservices

This folder contains a first-cut cloud-native implementation of the original monolith as three Spring Boot microservices:

- `customer-service`
- `inventory-service`
- `order-service`

## What is implemented

- Separate deployable services with independent databases
- 12-factor configuration via environment variables
- Dockerfiles for each service
- `docker-compose.yml` for local backing services and app containers
- Kubernetes manifests with:
  - `Deployment`
  - `Service`
  - `HorizontalPodAutoscaler`
  - rolling update strategy
  - `ConfigMap` and `Secret`
  - `Ingress`

## Local run with Docker Compose

From this directory:

```bash
docker compose up --build
```

Services:

- customer-service: `http://localhost:8081`
- inventory-service: `http://localhost:8082`
- order-service: `http://localhost:8083`

Health endpoints:

- `/actuator/health`
- `/actuator/prometheus`

## Example API calls

Create a customer:

```bash
curl -X POST http://localhost:8081/customers \
  -H "Content-Type: application/json" \
  -d '{"username":"milos","firstName":"Milos","lastName":"Zubal"}'
```

Create an item:

```bash
curl -X POST http://localhost:8082/items \
  -H "Content-Type: application/json" \
  -d '{"uuid":"item-1","type":"editor","name":"vim","price":0.00,"description":"Text editor"}'
```

Create an order:

```bash
curl -X POST http://localhost:8083/orders \
  -H "Content-Type: application/json" \
  -d '{"uuid":"order-1","customerUsername":"milos","itemUuids":["item-1"]}'
```

## Kubernetes

Apply manifests:

```bash
kubectl apply -f k8s/
```

The Kubernetes manifests assume backing services are provided externally and injected through config and secrets. For local development, Docker Compose provides the PostgreSQL databases.
