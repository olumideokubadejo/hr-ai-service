#!/bin/bash

echo "======================================"
echo "HR AI Service Quick Start"
echo "======================================"
echo ""

# Check Java version
echo "Checking Java version..."
java -version 2>&1 | head -n 1
if [ $? -ne 0 ]; then
    echo "❌ Java not found. Please install Java 21."
    exit 1
fi

# Check for required services
echo ""
echo "Checking required services..."

# Check Redis
redis-cli ping > /dev/null 2>&1
if [ $? -eq 0 ]; then
    echo "✅ Redis is running"
else
    echo "⚠️  Redis not found. Starting Redis with Docker..."
    docker run -d --name hr-ai-redis -p 6379:6379 redis:alpine
fi

# Check MongoDB
mongosh --eval "db.version()" > /dev/null 2>&1
if [ $? -eq 0 ]; then
    echo "✅ MongoDB is running"
else
    echo "⚠️  MongoDB not found. Starting MongoDB with Docker..."
    docker run -d --name hr-ai-mongo -p 27017:27017 mongo:7
fi

# Check for .env file
if [ ! -f .env ]; then
    echo ""
    echo "Creating .env file..."
    cat > .env << 'EOF'
# AI Provider Configuration
OPENAI_API_KEY=your-openai-api-key
ANTHROPIC_API_KEY=your-anthropic-api-key

# Database Configuration
MONGODB_URI=mongodb://localhost:27017/hr_ai
REDIS_HOST=localhost
REDIS_PORT=6379

# HR Backend Integration
HR_BACKEND_URL=http://localhost:8080

# Security
JWT_SECRET=357538782F413F4428472B4B6250655368566D59703373367639792442264529

# Application Settings
SERVER_PORT=8081
LOG_LEVEL=INFO
EOF
    echo "✅ Created .env file - Please add your OpenAI API key"
fi

# Load environment variables
set -a
source .env
set +a

# Check for OpenAI API key
if [ "$OPENAI_API_KEY" = "your-openai-api-key" ]; then
    echo ""
    echo "⚠️  WARNING: OpenAI API key not configured!"
    echo "Please edit .env and add your OpenAI API key"
    echo ""
    read -p "Do you want to enter it now? (y/n): " choice
    if [ "$choice" = "y" ]; then
        read -p "Enter your OpenAI API key: " api_key
        sed -i.bak "s/your-openai-api-key/$api_key/" .env
        echo "✅ API key saved to .env"
    fi
fi

# Build the application
echo ""
echo "Building the application..."
mvn clean package -DskipTests

if [ $? -ne 0 ]; then
    echo "❌ Build failed. Please check the errors above."
    exit 1
fi

echo ""
echo "======================================"
echo "✅ Setup Complete!"
echo "======================================"
echo ""
echo "To start the AI service, run:"
echo "  mvn spring-boot:run"
echo ""
echo "Or using the JAR:"
echo "  java -jar target/hr-ai-service-1.0.0.jar"
echo ""
echo "API Documentation will be available at:"
echo "  http://localhost:8081/ai/swagger-ui"
echo ""
echo "Test the service:"
echo "  curl -X POST http://localhost:8081/ai/api/v1/chat \\"
echo "    -H 'Content-Type: application/json' \\"
echo "    -d '{\"message\": \"Hello, how can you help me?\"}'"
echo ""