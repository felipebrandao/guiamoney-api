Vivian*001# guiamoney-api

Base inicial do backend do Guiamoney com:

- Java 17 + Spring Boot
- Supabase Auth via Spring Security Resource Server (JWT)
- PostgreSQL (Neon) + Flyway
- Endpoint inicial `GET /api/users/me`

## Variaveis de ambiente

- `DB_URL` (ex.: `jdbc:postgresql://<host>:5432/<db>?sslmode=require`)
- `DB_USERNAME`
- `DB_PASSWORD`
- `SUPABASE_JWT_ISSUER` (ex.: `https://<project-ref>.supabase.co/auth/v1`)
- `SUPABASE_JWT_AUDIENCE` (opcional; use se sua API exigir aud especifica)
- `CORS_ALLOWED_ORIGINS` (ex.: `http://localhost:4200`)
- `CORS_ALLOWED_METHODS` (ex.: `GET,POST,PUT,PATCH,DELETE,OPTIONS`)
- `CORS_ALLOWED_HEADERS` (ex.: `Authorization,Content-Type,Accept,Origin`)
- `CORS_EXPOSED_HEADERS` (opcional)
- `CORS_ALLOW_CREDENTIALS` (`true` ou `false`)
- `CORS_MAX_AGE` (segundos)
- `SHOW_SQL` (`true` ou `false`)
- `HIBERNATE_SQL_LOG_LEVEL` (ex.: `DEBUG`)
- `HIBERNATE_BIND_LOG_LEVEL` (ex.: `TRACE`)
- `APP_LOG_LEVEL` (ex.: `INFO`)

## Rodar localmente

```powershell
mvn spring-boot:run
```

## Testes

```powershell
mvn test
```
