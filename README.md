# HR AI Microservice

A dedicated AI microservice for the HR Management Platform, providing intelligent features like chatbot, resume parsing, email composition, and more.

## 🚀 Features

### Core AI Capabilities
- **Intelligent Chatbot** - Answer HR questions, policy queries, leave balance inquiries
- **Resume Parser** - Extract structured data from resumes (PDF, DOC, DOCX)
- **Email Composer** - Generate professional emails (offers, rejections, welcomes)
- **Task Suggester** - AI-powered task recommendations based on context
- **Performance Review Assistant** - Help managers write better reviews
- **Goal Generator** - Create SMART goals for employees
- **Interview Question Generator** - Role-specific interview questions
- **Sentiment Analysis** - Analyze feedback and exit interviews
- **Training Recommendations** - Suggest training based on skill gaps

### Technical Features
- **Multi-Provider Support** - OpenAI, Anthropic, Azure OpenAI
- **Rate Limiting** - Per-user and per-endpoint limits
- **Caching** - Redis-based response caching
- **Streaming** - Real-time streaming responses
- **Token Tracking** - Usage monitoring and cost tracking
- **Security** - Input validation, prompt injection prevention
- **Observability** - Prometheus metrics, health checks

## 🏗️ Architecture

```
┌─────────────────┐     ┌──────────────┐     ┌─────────────┐
│   Frontend      │────▶│  HR Gateway  │────▶│ AI Service  │
└─────────────────┘     └──────────────┘     └─────────────┘
                                                     │
                              ┌──────────────────────┼──────────────────────┐
                              │                      │                      │
                        ┌─────▼─────┐         ┌─────▼─────┐         ┌──────▼──────┐
                        │  OpenAI   │         │ Anthropic │         │    Azure    │
                        └───────────┘         └───────────┘         └─────────────┘
```

## 📋 Prerequisites

- Java 21
- Maven 3.9+
- Docker & Docker Compose (optional)
- Redis (for caching and rate limiting)
- MongoDB (for storing chat history and metrics)
- OpenAI API Key (or other provider keys)

## 🛠️ Installation

### 1. Clone the repository
```bash
git clone https://github.com/yourusername/hr-ai-service.git
cd hr-ai-service
```

### 2. Set up environment variables
```bash
cp .env.example .env
# Edit .env with your API keys and configuration
```

Required environment variables:
```env
OPENAI_API_KEY=sk-...
MONGODB_URI=mongodb://localhost:27017/hr_ai
REDIS_HOST=localhost
REDIS_PORT=6379
HR_BACKEND_URL=http://localhost:8080
JWT_SECRET=your-jwt-secret
```

### 3. Build the application
```bash
mvn clean package
```

### 4. Run locally
```bash
# Using Maven
mvn spring-boot:run

# Using JAR
java -jar target/hr-ai-service-1.0.0.jar

# Using Docker
docker-compose up -d
```

## 🔗 API Endpoints

The service runs on `http://localhost:8081/ai` by default.

### Chat Endpoints
- `POST /api/v1/chat` - Send a chat message
- `POST /api/v1/chat/stream` - Stream chat responses
- `GET /api/v1/chat/history` - Get chat history
- `DELETE /api/v1/chat/history` - Clear chat history

### HR Assistant Endpoints
- `POST /api/v1/hr/resume/parse` - Parse resume
- `POST /api/v1/hr/resume/match` - Match resume to job
- `POST /api/v1/hr/email/compose` - Generate email
- `POST /api/v1/hr/tasks/suggest` - Suggest tasks
- `POST /api/v1/hr/review/assist` - Performance review assistance
- `POST /api/v1/hr/goals/generate` - Generate SMART goals
- `POST /api/v1/hr/policy/query` - Query HR policies
- `POST /api/v1/hr/interview/questions` - Generate interview questions
- `POST /api/v1/hr/job-description/generate` - Generate job descriptions
- `POST /api/v1/hr/feedback/analyze` - Analyze feedback sentiment
- `POST /api/v1/hr/training/recommend` - Recommend training
- `POST /api/v1/hr/exit/analyze` - Analyze exit interviews

### API Documentation
- Swagger UI: `http://localhost:8081/ai/swagger-ui`
- OpenAPI JSON: `http://localhost:8081/ai/api-docs`

## 💬 Usage Examples

### Chat with the AI Assistant
```bash
curl -X POST http://localhost:8081/ai/api/v1/chat \
  -H "Content-Type: application/json" \
  -H "X-User-Id: user123" \
  -d '{
    "message": "What is the vacation policy?",
    "context": {
      "employeeId": "emp123",
      "department": "Engineering"
    }
  }'
```

### Parse a Resume
```bash
curl -X POST http://localhost:8081/ai/api/v1/hr/resume/parse \
  -H "X-User-Id: user123" \
  -F "file=@resume.pdf"
```

### Generate Email
```bash
curl -X POST http://localhost:8081/ai/api/v1/hr/email/compose \
  -H "Content-Type: application/json" \
  -H "X-User-Id: user123" \
  -d '{
    "type": "offer_letter",
    "data": {
      "candidateName": "John Doe",
      "position": "Senior Developer",
      "salary": 150000,
      "startDate": "2024-03-01"
    }
  }'
```

### Suggest Onboarding Tasks
```bash
curl -X POST http://localhost:8081/ai/api/v1/hr/tasks/suggest \
  -H "Content-Type: application/json" \
  -H "X-User-Id: user123" \
  -d '{
    "context": "new_hire",
    "role": "Software Engineer",
    "department": "Engineering",
    "level": "Senior"
  }'
```

## 🚀 Deployment

### Docker Deployment
```bash
# Build and run with Docker Compose
docker-compose up -d

# View logs
docker-compose logs -f hr-ai-service
```

### Kubernetes Deployment
```bash
# Apply Kubernetes manifests
kubectl apply -f k8s-deployment.yaml

# Check deployment status
kubectl get pods -n hr-platform

# View logs
kubectl logs -f deployment/hr-ai-service -n hr-platform
```

### Google Cloud Run
```bash
# Build and push image
gcloud builds submit --tag gcr.io/PROJECT_ID/hr-ai-service

# Deploy to Cloud Run
gcloud run deploy hr-ai-service \
  --image gcr.io/PROJECT_ID/hr-ai-service \
  --platform managed \
  --region us-central1 \
  --allow-unauthenticated \
  --set-env-vars OPENAI_API_KEY=$OPENAI_API_KEY
```

## 📊 Monitoring

### Health Checks
- Health: `http://localhost:8081/ai/actuator/health`
- Metrics: `http://localhost:8081/ai/actuator/metrics`
- Prometheus: `http://localhost:8081/ai/actuator/prometheus`

### Grafana Dashboards
Import the provided dashboards from `grafana/dashboards/`:
- AI Usage Dashboard
- Token Consumption
- Response Times
- Error Rates

## 🔒 Security

### Authentication
The service uses JWT tokens for authentication. Include the token in the Authorization header:
```
Authorization: Bearer <jwt-token>
```

### Rate Limiting
Default limits:
- 100 requests per user per minute
- 20 chat requests per minute
- 5 resume parsing requests per minute

### Input Validation
- Maximum prompt length: 5000 characters
- Blocked patterns for prompt injection
- PII anonymization option

## 🧪 Testing

```bash
# Run all tests
mvn test

# Run integration tests
mvn verify

# Run with coverage
mvn clean test jacoco:report
```

## 🤝 Integration with HR Backend

The AI service integrates with the main HR backend for:
- Employee data context
- Policy retrieval
- Task creation
- Email sending

Configure the integration in `application.yml`:
```yaml
hr-backend:
  base-url: http://hr-backend:8080
  api-key: your-api-key
```

## 📈 Performance Tuning

### JVM Options
```bash
-XX:MaxRAMPercentage=75.0
-XX:+UseG1GC
-XX:+UseStringDeduplication
-Xlog:gc*:file=gc.log
```

### Redis Caching
Configure cache TTL and size in `application.yml`:
```yaml
ai:
  cache:
    ttl: 3600
    max-size: 1000
```

## 🐛 Troubleshooting

### Common Issues

1. **Rate Limit Errors**
   - Check Redis connection
   - Adjust rate limits in configuration

2. **OpenAI API Errors**
   - Verify API key is valid
   - Check OpenAI service status
   - Monitor token usage

3. **Memory Issues**
   - Increase heap size
   - Enable G1GC
   - Monitor with Prometheus

## 📝 License

MIT License - see LICENSE file

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Open a Pull Request

## 📧 Contact

For issues and questions:
- GitHub Issues: [Create an issue](https://github.com/yourusername/hr-ai-service/issues)
- Email: support@hr-platform.com