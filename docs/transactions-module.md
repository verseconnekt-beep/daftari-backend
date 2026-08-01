# Transactions Module API

All endpoints below are under `/api` and require Bearer auth unless marked as auth endpoint.

## SMS Ingestion

- `POST /transactions/sms` - ingest one parsed SMS payload
- `POST /transactions/sms/batch` - ingest many parsed SMS payloads

## Manual Transactions

- `POST /transactions` - create manual transaction
- `PUT /transactions/{id}` - update transaction fields
- `DELETE /transactions/{id}` - delete transaction (audited)
- `GET /transactions` - paginated listing with filters
- `GET /transactions/{id}` - get one transaction

## Categorization and Review

- `PATCH /transactions/{id}/categorize` - assign category and optionally learn rule
- `PATCH /transactions/bulk-confirm` - confirm multiple pending transactions
- `GET /transactions/pending` - list pending review items

## Split Transactions

- `POST /transactions/{id}/split` - split parent transaction into child transactions
- `GET /transactions/{id}/splits` - list split children

## Rules

- `POST /rules` - create rule
- `GET /rules` - list rules
- `DELETE /rules/{id}` - delete rule

## Statement Visualizations

- `GET /transactions/summary`
- `GET /transactions/by-category`
- `GET /transactions/by-counterparty`
- `GET /transactions/monthly-trend`
- `GET /transactions/fees`

All visualization endpoints accept optional `startDate` and `endDate` query params as ISO datetime.

## Reconciliation

- `POST /reconciliation/start` - open reconciliation session
- `GET /reconciliation/{id}/matches` - list session matches
- `PATCH /reconciliation/matches/{id}` - link/unlink/update match status

## Typical Flow

1. Register and authenticate (see Bruno `auth` folder).
2. Ingest SMS or add manual transactions.
3. Categorize pending entries and confirm.
4. Use split for mixed-purpose receipts.
5. Review summary/analytics endpoints.
6. Run reconciliation for statement balancing.

## Bruno Collection

Use these Bruno folders:

- `bruno/transactions`
- `bruno/rules`
- `bruno/reconciliation`

Set these environment variables in `bruno/environments/local.bru`:

- `host`
- `token`
- `categoryId`
- `transactionId`
- `ruleId`
- `reconciliationId`
- `reconciliationMatchId`

## Auth in Bruno

- All secured endpoint requests in `bruno/transactions`, `bruno/rules`, and `bruno/reconciliation` are explicitly configured with Bearer auth.
- The token source is `{{token}}`.
- `{{token}}` is set automatically after successful login/set-password auth requests.
