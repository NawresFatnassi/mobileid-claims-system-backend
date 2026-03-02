# API Documentation

## Auth
- POST `/api/auth/login`
- POST `/api/auth/register` (admin only)
- PUT `/api/auth/change-password`
- GET `/api/auth/users` (admin only)
- PUT `/api/auth/users/{id}` (admin only)
- DELETE `/api/auth/users/{id}` (admin only)

## Claims
- POST `/api/claims`
- GET `/api/claims?page=0&size=10`
- GET `/api/claims/{id}`
- PUT `/api/claims/{id}`
- DELETE `/api/claims/{id}`
- PUT `/api/claims/{id}/status`

## Internal Data
- POST `/api/internal-data/verify/{claimId}`
- POST `/api/internal-data/modify/{claimId}`
- GET `/api/internal-data/audit/{claimId}`
- GET `/api/internal-data/audit?page=0&size=10`

## Messages
- POST `/api/messages`
- GET `/api/messages?userId={userId}`

## Notifications
- POST `/api/notifications`
- GET `/api/notifications?userId={userId}`
- PUT `/api/notifications/{id}/read`

## Audit Logs
- GET `/api/history?page=0&size=10`
- GET `/api/history/user/{userId}`

## Health
- GET `/api/health`
