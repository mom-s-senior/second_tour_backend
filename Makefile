.PHONY: start stop

start:
	docker compose -p nto_team_local -f compose.yml up -d --wait
	DB_URL=jdbc:postgresql://127.0.0.1:5435/nto_team \
	DB_USER=nto \
	DB_PASSWORD=nto \
	ADMIN_KEY=local-admin-key \
	./gradlew bootRun

stop:
	docker compose -p nto_team_local -f compose.yml down