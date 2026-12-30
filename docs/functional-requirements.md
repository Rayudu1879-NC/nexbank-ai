
# NexBank - Functional Requirements Document

## 1. Project Overview

NexBank is a digital banking application that allows
customers to register, authenticate, manage accounts,
transfer money and view transaction history.

## 2. Functional Requirements

### FR-01 Customer Management
- Customer registration
- Unique customer identification
- Customer profile retrieval
- Duplicate email prevention

### FR-02 Authentication
- Customer login
- Password validation
- BCrypt password hashing
- Unauthorized access prevention

### FR-03 Account Management
- Create bank accounts
- Retrieve account details
- Check account balance
- Manage account status

### FR-04 Money Transfer
- Transfer funds between accounts
- Validate sender and receiver
- Check sufficient balance
- Debit sender and credit receiver
- Maintain transfer status
- Prevent duplicate requests

### FR-05 Transaction Management
- Store transaction records
- Maintain debit and credit entries
- Retrieve transaction history
- Support pagination and filtering

### FR-06 Notifications
- Generate transfer notifications
- Maintain notification delivery status
- Notify customers about transfer results

## 3. Business Rules

1. Account balance cannot become negative.
2. Transfer amount must be positive.
3. Sender and receiver cannot be identical.
4. Both accounts must be active.
5. Money transfers must be atomic.
6. Every successful transfer must generate
   corresponding debit and credit entries.
7. Duplicate transfer requests must be prevented.

## 4. Actors

- Customer
- Banking Application
- Database
- Notification Service

## 5. Expected Outcome

Customers should be able to securely manage
bank accounts and perform money transfers
with accurate and consistent account balances.
