## Day 1
- Docker Compose + Postgres config added
- Spring Boot connects to Postgres port, but getting:
  FATAL: password authentication failed for user "taskbridge"
- Tried `docker compose down -v` + recreate — still failing
- Next: check docker exec into container and verify pg_hba/user directly