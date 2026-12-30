
# NexBank - Non-Functional Requirements

## 1. Performance
- Balance enquiry: P95 < 200 ms
- Money transfer: P95 < 500 ms
- Account retrieval: P95 < 200 ms
- Initial peak throughput target: 1,000 RPS

## 2. Availability
- Target availability: 99.9%

## 3. Security
- BCrypt password hashing
- JWT-based API authentication
- Account-level authorization
- HTTPS communication
- Request validation
- Secure handling of sensitive information

## 4. Scalability
- Support increasing customer volume
- Support concurrent banking operations
- Allow future horizontal scaling
- Support future Kafka and Redis integration

## 5. Reliability
- Atomic money transfers
- No negative account balances
- No duplicate transfers
- Consistent transaction records
- No silently lost acknowledged transfers

## 6. Maintainability
- Layered application architecture
- Modular code organization
- Unit and integration tests
- API documentation
- Database migration management

## 7. Observability
- Structured application logs
- Application metrics
- Error monitoring
- Health checks
- Distributed tracing in future distributed deployments

## 8. Data Integrity
- Primary key constraints
- Foreign key constraints
- Unique constraints
- Check constraints
- Transactional consistency
