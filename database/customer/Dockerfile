FROM postgres:17
COPY --chmod=0644 001-schema.sql /docker-entrypoint-initdb.d/001-schema.sql
COPY --chmod=0644 002-outbox.sql /docker-entrypoint-initdb.d/002-outbox.sql
