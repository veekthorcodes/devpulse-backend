run:
	clear && ./mvnw spring-boot:run
test:
	clear && ./mvnw clean test
up:
	docker-compose up -d
down:
	docker-compose down -v
