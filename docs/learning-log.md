# AutoReport Learning Log

## Concepts learned
- (Day 1) BigDecimal vs double, records, enums, streams, try-with-resources

## Features completed
- (none yet)

## Bugs resolved
- (none yet)

## Technical gaps
- (add anything that confused you)

## Next tasks
- Day 2: finish Tasks A-C, review, collections and equals/hashCode

## Day 1 notes (what actually happened)
- Features completed: repo structure, sample data, OrderReport parser, Spring Boot 4.2.1 skeleton connected to PostgreSQL 17
- Bugs resolved: PowerShell does not support mkdir -p or touch (use New-Item); Spring Boot failed with "Connection refused" because the PostgreSQL Windows service was stopped (started it as Administrator); first psql login failed from a password typo
- Learned: "BUILD FAILURE ... exit code 1" from Maven only means the app crashed; the real cause is higher up in the log ("Caused by:")
- Version note: Spring Boot 3.5 reached end of life on 2026-06-30, so the project uses Boot 4.x

## Day 2
- Concepts: List vs Set vs Map, hashCode/equals contract, record equality (all fields) vs business-key dedup with Map.putIfAbsent
- Features completed: V1 Flyway migration creating the orders table (NUMERIC(14,2), unique (org_id, external_order_id), CHECK constraints, index)
- Learned: never edit an applied migration; the database enforces uniqueness even if Java code has a bug; identity ids can have gaps because failed inserts still consume a number
