# Crypto Analytics Java - Makefile

.PHONY: help build run test clean fixtures-analytics fixtures-alerts fixtures-all clear-data docker-build docker-run docker-stop docker-logs docker-clean docker-setup

# Default target
help:
	@echo "Available targets:"
	@echo ""
	@echo "Local Development:"
	@echo "  build              - Build the application"
	@echo "  run                - Run the application"
	@echo "  test               - Run tests"
	@echo "  clean              - Clean build artifacts"
	@echo "  fixtures-analytics - Generate analytics data fixtures"
	@echo "  fixtures-alerts    - Generate alerts data fixtures"
	@echo "  fixtures-all       - Generate all data fixtures"
	@echo "  clear-data         - Clear all data from database"
	@echo ""
	@echo "Docker Commands:"
	@echo "  docker-build       - Build Docker image"
	@echo "  docker-run         - Run application in Docker"
	@echo "  docker-stop        - Stop Docker containers"
	@echo "  docker-logs        - Show Docker logs"
	@echo "  docker-clean       - Clean Docker resources"
	@echo "  docker-setup       - Full Docker setup with fixtures"
	@echo "  docker-persistent  - Run with persistent H2 database"

# Generate analytics data fixtures
fixtures-analytics:
	@echo "Generating analytics data fixtures..."
	@curl -X POST http://localhost:8080/fixtures/analytics \
		-H "Content-Type: application/json" \
		|| echo "Make sure the application is running on port 8080"

# Generate alerts data fixtures
fixtures-alerts:
	@echo "Generating alerts data fixtures..."
	@curl -X POST http://localhost:8080/fixtures/alerts \
		-H "Content-Type: application/json" \
		|| echo "Make sure the application is running on port 8080"

# Generate all data fixtures
fixtures-all: fixtures-analytics fixtures-alerts
	@echo "All data fixtures generated successfully!"

# Clear all data
clear-data:
	@echo "Clearing all data..."
	@curl -X DELETE http://localhost:8080/fixtures/all \
		-H "Content-Type: application/json" \
		|| echo "Make sure the application is running on port 8080"

# Docker Commands
build:
	@echo "Building Docker image..."
	docker-compose build

run:
	@echo "Starting application in Docker..."
	docker-compose up
	@echo "Application is running on http://localhost:8080"
	@echo "H2 Console available at http://localhost:8080/h2-console"

stop:
	@echo "Stopping Docker containers..."
	docker-compose down

logs:
	@echo "Showing Docker logs..."
	docker-compose logs -f

clean:
	@echo "Cleaning Docker resources..."
	docker-compose down -v --rmi all
	docker system prune -f

setup: docker-build
	@echo "Starting application in Docker..."
	docker-compose up -d
	@sleep 15
	@echo "Generating fixtures..."
	@make fixtures-analytics
	@echo "Docker setup complete! Application is running on http://localhost:8080"
	@echo "H2 Console available at http://localhost:8080/h2-console"


persistent:
	@echo "Starting with persistent H2 database..."
	docker-compose --profile persistent-db up -d
	@echo "Application is running on http://localhost:8080"
	@echo "H2 Console available at http://localhost:8082"
