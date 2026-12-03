#!/usr/bin/env bash
set -euo pipefail

psql \
  --username "$POSTGRES_USER" \
  --dbname "$POSTGRES_DB" \
  -v ON_ERROR_STOP=1 <<SQL
CREATE ROLE orders_user LOGIN PASSWORD '${ORDERS_DB_PASSWORD}';
CREATE DATABASE orders OWNER orders_user;

CREATE ROLE payment_user LOGIN PASSWORD '${PAYMENT_DB_PASSWORD}';
CREATE DATABASE payments OWNER payment_user;

CREATE ROLE shipping_user LOGIN PASSWORD '${SHIPPING_DB_PASSWORD}';
CREATE DATABASE shippings OWNER shipping_user;

CREATE ROLE notifications_user LOGIN PASSWORD '${NOTIFICATIONS_DB_PASSWORD}';
CREATE DATABASE notifications OWNER notifications_user;
SQL