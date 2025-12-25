# SplitEase - Expense Splitting Made Easy

A Splitwise-like application for splitting expenses with friends, built with **Flutter** (mobile) and **Spring Boot** (backend).

## 🏗️ Architecture Overview

```
┌─────────────────────────────────────────────────────────────────┐
│                        Flutter Mobile App                        │
│  ┌─────────┐ ┌─────────┐ ┌─────────┐ ┌─────────┐ ┌─────────┐  │
│  │  Auth   │ │ Groups  │ │Expenses │ │ Settle  │ │Activity │  │
│  └────┬────┘ └────┬────┘ └────┬────┘ └────┬────┘ └────┬────┘  │
│       │           │           │           │           │         │
│       └───────────┴───────────┴───────────┴───────────┘         │
│                           │ Dio + Riverpod                       │
└───────────────────────────┼─────────────────────────────────────┘
                            │ REST API (JSON)
┌───────────────────────────┼─────────────────────────────────────┐
│                    Spring Boot Backend                           │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │                    Modular Monolith                      │   │
│  │ ┌─────┐ ┌─────┐ ┌──────┐ ┌──────┐ ┌────────┐ ┌───────┐ │   │
│  │ │Auth │ │Users│ │Groups│ │Expense│ │ Ledger │ │Settle │ │   │
│  │ └──┬──┘ └──┬──┘ └──┬───┘ └──┬───┘ └───┬────┘ └───┬───┘ │   │
│  │    └───────┴───────┴────────┴─────────┴──────────┘      │   │
│  │              Service Interfaces + Events                 │   │
│  └─────────────────────────────────────────────────────────┘   │
│                           │                                      │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │                 PostgreSQL Database                      │   │
│  │  users │ groups │ expenses │ ledger_entries │ balances  │   │
│  └─────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────┘
```

## ✨ Features

### MVP Features
- **Authentication**: Email/password with JWT tokens
- **User Profile**: Name, default currency, locale
- **Groups**: Create, list, view, add/remove members
- **Expenses**: Create/edit/delete with multiple split types
  - EQUAL, UNEQUAL, PERCENT, SHARES
- **Ledger**: Immutable append-only ledger with reversal pattern
- **Balances**: Overall + per-group + simplified settlements
- **Settlements**: Record payments, partial settle, history
- **Activity Feed**: Timeline of all actions
- **Notifications**: In-app notification system
- **File Upload**: Receipt attachment support

### UI/UX Polish
- Purple (#6D5DF6) + White theme
- Skeleton loaders for all lists
- Empty states with illustrations
- Confetti animation on settlement
- Haptic feedback on key actions
- Pull-to-refresh everywhere

## 🚀 Quick Start

### Prerequisites
- Docker & Docker Compose
- Java 17+
- Flutter 3.2+ (for mobile app)

### 1. Start the Database

```bash
docker-compose up -d
```

This starts PostgreSQL on port 5432 and pgAdmin on port 5050.

### 2. Run the Backend

```bash
cd backend

# Using Gradle wrapper
./gradlew bootRun --args='--spring.profiles.active=dev'

# Or with environment variables
export DB_HOST=localhost
export DB_PORT=5432
export DB_NAME=splitease
export DB_USER=splitease
export DB_PASSWORD=splitease123
./gradlew bootRun
```

The API will be available at `http://localhost:8080`
Swagger UI: `http://localhost:8080/swagger-ui.html`

### 3. Run the Flutter App

```bash
cd app
flutter pub get
flutter run
```

For Android emulator, the API URL is automatically configured to `http://10.0.2.2:8080/api`.

## 📝 API Documentation

### Swagger UI
Access the interactive API documentation at:
```
http://localhost:8080/swagger-ui.html
```

### Authentication

All endpoints except `/api/auth/register` and `/api/auth/login` require a Bearer token.

## 🔧 curl Examples

### Register a New User

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "john@example.com",
    "password": "password123",
    "name": "John Doe",
    "defaultCurrency": "USD"
  }'
```

### Login

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "alice@demo.com",
    "password": "password123"
  }'
```

Response:
```json
{
  "success": true,
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1...",
    "tokenType": "Bearer",
    "expiresIn": 86400,
    "user": {
      "id": "uuid",
      "email": "alice@demo.com",
      "name": "Alice Smith"
    }
  }
}
```

### Get Current User

```bash
curl http://localhost:8080/api/auth/me \
  -H "Authorization: Bearer YOUR_TOKEN"
```

### Create a Group

```bash
curl -X POST http://localhost:8080/api/groups \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Idempotency-Key: $(uuidgen)" \
  -d '{
    "name": "Beach Trip 🏖️",
    "description": "Summer vacation expenses",
    "currency": "USD"
  }'
```

### List Groups

```bash
curl http://localhost:8080/api/groups \
  -H "Authorization: Bearer YOUR_TOKEN"
```

### Add Member to Group

```bash
curl -X POST http://localhost:8080/api/groups/{groupId}/members \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -d '{
    "email": "bob@demo.com"
  }'
```

### Create an Expense

```bash
curl -X POST http://localhost:8080/api/expenses \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Idempotency-Key: $(uuidgen)" \
  -d '{
    "description": "Dinner at Restaurant",
    "totalAmountMinor": 12500,
    "currency": "USD",
    "expenseDate": "2024-01-15",
    "groupId": "group-uuid",
    "splitType": "EQUAL",
    "category": "Food",
    "payers": [
      {"userId": "alice-uuid", "amountMinor": 12500}
    ],
    "participants": [
      {"userId": "alice-uuid"},
      {"userId": "bob-uuid"},
      {"userId": "carol-uuid"}
    ]
  }'
```

### Get Overall Balance

```bash
curl http://localhost:8080/api/balances/overall \
  -H "Authorization: Bearer YOUR_TOKEN"
```

### Get Group Balance

```bash
curl http://localhost:8080/api/balances/group/{groupId} \
  -H "Authorization: Bearer YOUR_TOKEN"
```

### Get Simplified Debts

```bash
curl http://localhost:8080/api/balances/group/{groupId}/simplified \
  -H "Authorization: Bearer YOUR_TOKEN"
```

### Explain Balance (Why do I owe this?)

```bash
curl "http://localhost:8080/api/balances/explain?groupId={groupId}&otherUserId={userId}" \
  -H "Authorization: Bearer YOUR_TOKEN"
```

### Record a Settlement

```bash
curl -X POST http://localhost:8080/api/settlements \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Idempotency-Key: $(uuidgen)" \
  -d '{
    "toUserId": "bob-uuid",
    "amountMinor": 5000,
    "currency": "USD",
    "groupId": "group-uuid",
    "paymentMethod": "VENMO"
  }'
```

### Get Activity Feed

```bash
curl http://localhost:8080/api/activity \
  -H "Authorization: Bearer YOUR_TOKEN"
```

### Upload a Receipt

```bash
curl -X POST http://localhost:8080/api/files/upload \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -F "file=@receipt.jpg"
```

## 🧪 Demo Credentials

The backend seeds demo data on startup (in dev profile):

| Email | Password | Name |
|-------|----------|------|
| alice@demo.com | password123 | Alice Smith |
| bob@demo.com | password123 | Bob Johnson |
| carol@demo.com | password123 | Carol Williams |
| dave@demo.com | password123 | Dave Brown |

Demo groups and expenses are pre-created.

## 📂 Project Structure

```
/workspace
├── backend/                    # Spring Boot backend
│   ├── splitease-api/          # Main application module
│   │   └── src/main/
│   │       ├── java/com/splitease/
│   │       │   ├── config/     # OpenAPI, Seed data
│   │       │   └── SplitEaseApplication.java
│   │       └── resources/
│   │           ├── application.yml
│   │           └── db/migration/  # Flyway migrations
│   └── modules/
│       ├── common/             # Shared utilities, DTOs, exceptions
│       ├── auth/               # JWT authentication
│       ├── users/              # User management
│       ├── groups/             # Group management
│       ├── expenses/           # Expense CRUD
│       ├── ledger/             # Ledger & balances
│       ├── settlements/        # Settlement payments
│       ├── activity/           # Activity feed
│       ├── files/              # File uploads
│       └── notifications/      # In-app notifications
│
├── app/                        # Flutter mobile app
│   └── lib/
│       ├── core/
│       │   ├── theme/          # Colors, typography, spacing
│       │   ├── router/         # GoRouter setup
│       │   ├── http/           # Dio client, interceptors
│       │   ├── utils/          # Currency formatter, storage
│       │   └── widgets/        # Reusable components
│       └── features/
│           ├── auth/           # Login, register
│           ├── home/           # Dashboard, balances
│           ├── groups/         # Group list & detail
│           ├── expenses/       # Add/view expenses
│           ├── settle/         # Settlement flow
│           ├── activity/       # Activity timeline
│           ├── profile/        # User settings
│           └── notifications/  # Notification list
│
└── docker-compose.yml          # PostgreSQL + pgAdmin
```

## 💰 Money Handling Rules

1. **Always use minor units** (cents/paise) - stored as `long`/`BigInt`
2. **Never use floating point** for money calculations
3. **Remainder distribution**: When splitting equally, extra cents go to first participants
4. **Currency validation**: Always 3-character ISO codes (USD, EUR, INR)

## 📊 Ledger System

The ledger is **immutable** and **append-only**:

- `EXPENSE` entries created when expense is added
- `REVERSAL` entries created when expense is edited/deleted
- `SETTLEMENT` entries created when payment is recorded

Balances are calculated by:
1. Computing net transfers from ledger entries
2. Simplifying to minimum number of transactions
3. Storing in `pair_balances` table for fast queries

## 🔒 Security

- JWT tokens with configurable expiration
- BCrypt password hashing
- Group membership validation on all endpoints
- Expense access: creator or group member
- Idempotency keys prevent duplicate operations

## 🧪 Running Tests

```bash
cd backend
./gradlew test
```

Key test coverage:
- Split calculations (EQUAL, PERCENT, SHARES)
- Debt simplification algorithm
- Ledger reversal correctness

## 📋 Environment Variables

### Backend (.env)

```env
DB_HOST=localhost
DB_PORT=5432
DB_NAME=splitease
DB_USER=splitease
DB_PASSWORD=splitease123
JWT_SECRET=your-256-bit-secret-key-minimum-64-characters-long
JWT_EXPIRATION_MS=86400000
SERVER_PORT=8080
UPLOAD_DIR=./uploads
```

### Flutter (.env)

```env
API_BASE_URL=http://10.0.2.2:8080/api
```

## 🚧 Future Enhancements

- [ ] Push notifications (FCM)
- [ ] Real-time updates (WebSocket)
- [ ] Multi-currency support with conversion
- [ ] Recurring expenses
- [ ] Export to PDF/CSV
- [ ] OAuth (Google, Apple)
- [ ] Dark theme

## 📄 License

MIT License - Feel free to use and modify!
