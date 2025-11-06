# Spring Boot + Kafka + PostgreSQL + AWS S3

This project demonstrates a modern microservice architecture using Spring Boot framework. It includes integration with Apache Kafka for messaging, PostgreSQL for data management, and AWS S3 for file storage.

## Technologies

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Data JPA**
- **Spring Kafka**
- **PostgreSQL**
- **AWS SDK S3**
- **Maven**
- **Docker & Docker Compose**
- **Lombok**

## Project Structure

```
src/
├── main/
│   ├── java/com/example/
│   │   ├── Application.java
│   │   ├── config/
│   │   │   ├── AwsConfig.java
│   │   │   └── KafkaConfig.java
│   │   ├── controller/
│   │   │   ├── UserController.java
│   │   │   ├── OrderController.java
│   │   │   └── S3Controller.java
│   │   ├── dto/
│   │   │   ├── UserRequest.java
│   │   │   └── OrderRequest.java
│   │   ├── model/
│   │   │   ├── User.java
│   │   │   └── Order.java
│   │   ├── repository/
│   │   │   ├── UserRepository.java
│   │   │   └── OrderRepository.java
│   │   └── service/
│   │       ├── UserService.java
│   │       ├── OrderService.java
│   │       ├── KafkaProducerService.java
│   │       ├── KafkaConsumerService.java
│   │       └── S3Service.java
│   └── resources/
│       └── application.yml
├── test/
└── pom.xml
```

## Features

### 1. User Management
- Create, update, delete, and list users
- User operations are published as events to Kafka

### 2. Order Management
- Create and manage orders
- Update order status
- List orders by user
- Order operations are published as events to Kafka

### 3. Kafka Integration
- Publish User and Order events to Kafka
- Consume events from Kafka
- Asynchronous messaging

### 4. AWS S3 Integration
- File upload
- File download
- File deletion
- File listing
- Generate file URLs

### 5. PostgreSQL Database
- Automatic creation of User and Order tables
- ORM with JPA/Hibernate
- Database transaction management

## Installation

### Requirements
- Java 17+
- Maven 3.6+
- Docker & Docker Compose

### 1. Clone the repository
```bash
git clone <repository-url>
cd spring-boot-kafka-postgres
```

### 2. Start Docker containers
```bash
docker-compose up -d
```

This command starts the following services:
- PostgreSQL (port: 5432)
- Zookeeper (port: 2181)
- Kafka (port: 9092)
- LocalStack S3 (port: 4566)

### 3. Create LocalStack S3 Bucket
```bash
aws --endpoint-url=http://localhost:4566 s3 mb s3://my-bucket
```

### 4. Run the application
```bash
mvn clean install
mvn spring-boot:run
```

The application will run at `http://localhost:8080`.

## API Endpoints

### User Endpoints

#### Create User
```bash
POST /api/users
Content-Type: application/json

{
  "username": "johndoe",
  "email": "john@example.com",
  "fullName": "John Doe"
}
```

#### List All Users
```bash
GET /api/users
```

#### Get User Details
```bash
GET /api/users/{id}
GET /api/users/username/{username}
```

#### Update User
```bash
PUT /api/users/{id}
Content-Type: application/json

{
  "username": "johndoe_updated",
  "email": "john.new@example.com",
  "fullName": "John Doe Updated"
}
```

#### Delete User
```bash
DELETE /api/users/{id}
```

### Order Endpoints

#### Create Order
```bash
POST /api/orders
Content-Type: application/json

{
  "userId": 1,
  "productName": "Laptop",
  "quantity": 2,
  "price": 1500.00
}
```

#### List All Orders
```bash
GET /api/orders
```

#### List User Orders
```bash
GET /api/orders/user/{userId}
```

#### Get Order Details
```bash
GET /api/orders/{id}
GET /api/orders/order-number/{orderNumber}
```

#### Update Order Status
```bash
PATCH /api/orders/{id}/status?status=COMPLETED
```

Status options: `PENDING`, `PROCESSING`, `COMPLETED`, `CANCELLED`

#### Delete Order
```bash
DELETE /api/orders/{id}
```

### S3 Endpoints

#### Upload File
```bash
POST /api/s3/upload
Content-Type: multipart/form-data

file: [your-file]
```

#### Download File
```bash
GET /api/s3/download/{key}
```

#### Delete File
```bash
DELETE /api/s3/delete/{key}
```

#### List Files
```bash
GET /api/s3/list
```

#### Get File URL
```bash
GET /api/s3/url/{key}
```

#### Check File Exists
```bash
GET /api/s3/exists/{key}
```

## Configuration

### application.yml

The main configuration file is located at `src/main/resources/application.yml`. You can customize the following settings:

- **Database**: PostgreSQL connection details
- **Kafka**: Kafka bootstrap servers and topic names
- **AWS**: S3 bucket name, region, and credentials

### Environment Variables

You can use environment variables for AWS credentials:
```bash
export AWS_ACCESS_KEY_ID=your-access-key
export AWS_SECRET_ACCESS_KEY=your-secret-key
```

If using LocalStack:
```bash
export AWS_ACCESS_KEY_ID=test
export AWS_SECRET_ACCESS_KEY=test
```

## Kafka Topics

The project uses 2 Kafka topics:
- `user-events-topic`: Events for User CRUD operations
- `order-events-topic`: Events for Order CRUD operations

## Testing

### PostgreSQL Test
```bash
docker exec -it spring-postgres psql -U postgres -d mydb
\dt
SELECT * FROM users;
SELECT * FROM orders;
```

### Kafka Test
```bash
# Start consumer
docker exec -it spring-kafka kafka-console-consumer --bootstrap-server localhost:9092 --topic user-events-topic --from-beginning

docker exec -it spring-kafka kafka-console-consumer --bootstrap-server localhost:9092 --topic order-events-topic --from-beginning
```

### S3 Test
```bash
# List files in LocalStack S3
aws --endpoint-url=http://localhost:4566 s3 ls s3://my-bucket
```

## Logging

The application produces detailed logs:
- User and Order operations
- Kafka message publishing and consumption
- S3 file operations
- Database transactions

Log level can be configured in `application.yml`.

## Production Deployment

To use real AWS S3 in production:

1. Update AWS credentials in `application.yml`
2. Create a real S3 bucket
3. Configure IAM permissions
4. Use real AWS endpoints instead of LocalStack

## Troubleshooting

### Port already in use error
```bash
# Check ports
netstat -ano | findstr "5432"
netstat -ano | findstr "9092"
netstat -ano | findstr "4566"

# Stop containers
docker-compose down
```

### Database connection error
```bash
# Make sure PostgreSQL container is running
docker ps | findstr postgres

# Check PostgreSQL logs
docker logs spring-postgres
```

### Kafka connection error
```bash
# Make sure Kafka and Zookeeper are running
docker ps | findstr kafka
docker ps | findstr zookeeper

# Check Kafka logs
docker logs spring-kafka
```

## License

This project was created for educational purposes.

## Contributing

Pull requests are welcome. For major changes, please open an issue first.
