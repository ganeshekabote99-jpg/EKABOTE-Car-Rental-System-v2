# PostgreSQL setup

Set SPRING_DATASOURCE_URL to your existing PostgreSQL JDBC URL, and set
SPRING_DATASOURCE_USERNAME and SPRING_DATASOURCE_PASSWORD in your environment
or deployment secret manager. Do not commit credentials.

Start with ./mvnw spring-boot:run (Windows: .\mvnw.cmd spring-boot:run).
Hibernate update creates the cars table if needed. The startup catalog inserts
missing models and leaves existing prices unchanged. Back up your database
before starting against an existing deployment.

Admin accounts can open /admin/bookings, /admin/transactions and /admin/cars.
The payment action records a local demo only. No payment provider is connected.
Existing SUCCESS records are shown as unverified.

Run .\mvnw.cmd test on Windows. The existing context test uses the configured
PostgreSQL connection. Use a separate test database for test runs.
