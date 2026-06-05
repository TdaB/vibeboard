.PHONY: build shadow test up smoke

build:
	./gradlew build

shadow:
	./gradlew :flink-processor:shadowJar

test:
	./gradlew test

up: shadow
	docker compose up -d

smoke:
	bash scripts/smoke-e2e.sh
