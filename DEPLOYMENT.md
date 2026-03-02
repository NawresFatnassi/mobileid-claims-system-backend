# Deployment

## Docker (local)
```bash
docker compose up -d
```

## Build image
```bash
docker build -t mobileid-backend:latest .
```

## Run container
```bash
docker run -p 8080:8080 --env-file .env mobileid-backend:latest
```

## Production
- Utiliser `application-prod.yml`
- Configurer `MONGODB_URI` et `APP_JWT_SECRET`
