#!/bin/bash

# License Management System - Startup Script
echo "🚀 Starting License Management System..."

# Check if Docker is running
if ! docker info > /dev/null 2>&1; then
    echo "❌ Docker is not running. Please start Docker first."
    exit 1
fi

# Start database
echo ""
echo "📦 Starting PostgreSQL database..."
docker compose up -d

# Wait for database to be ready
echo "⏳ Waiting for database to be ready..."
sleep 5

# Start backend
echo ""
echo "🔧 Starting Spring Boot backend..."
./mvnw spring-boot:run &
BACKEND_PID=$!

# Wait for backend to start
echo "⏳ Waiting for backend to start..."
sleep 10

# Start frontend
echo ""
echo "🎨 Starting React frontend..."
cd frontend
npm install
npm run dev &
FRONTEND_PID=$!

echo ""
echo "✅ Application started successfully!"
echo ""
echo "📍 Access points:"
echo "   - Frontend: http://localhost:3000"
echo "   - Backend API: http://localhost:8080"
echo "   - Swagger UI: http://localhost:8080/swagger-ui.html"
echo ""
echo "👤 Demo credentials:"
echo "   - admin / password123 (Admin role)"
echo "   - analyst / password123 (Analyst role)"
echo "   - viewer / password123 (Viewer role)"
echo ""
echo "Press Ctrl+C to stop all services"

# Wait for interrupt
trap "echo ''; echo '🛑 Stopping services...'; kill $BACKEND_PID $FRONTEND_PID; docker compose down; exit" INT
wait
