#!/bin/bash
set -e

for db in auth_service product_service shopping_service; do
	psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" <<-EOSQL
		CREATE DATABASE $db OWNER $POSTGRES_USER;
	EOSQL
done
