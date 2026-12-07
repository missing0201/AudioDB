#!/bin/bash
# Runs once, when the database volume is empty: one database per service,
# owned by a normal (non-admin) user.
set -e
psql -v ON_ERROR_STOP=1 -U postgres -v pw="$DB_PASSWORD" <<'SQL'
CREATE ROLE audiodb LOGIN PASSWORD :'pw';
CREATE DATABASE personal_audio OWNER audiodb;
CREATE DATABASE signature OWNER audiodb;
CREATE DATABASE player OWNER audiodb;
CREATE DATABASE users OWNER audiodb;
CREATE DATABASE market OWNER audiodb;
CREATE DATABASE messaging OWNER audiodb;
CREATE DATABASE media OWNER audiodb;
SQL
