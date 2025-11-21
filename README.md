# Tricol Inventory Management System

## 📋 Project Overview

A comprehensive inventory management system built with Spring Boot that implements FIFO (First In, First Out) methodology for stock management. This system digitalizes supplier order tracking, stock management, and raw material movements with complete lot traceability.

## 🚀 Features

- **FIFO Inventory Management**: Automatic first-in-first-out stock consumption
- **Supplier Order Management**: Complete supplier and order lifecycle management
- **Stock Lot Tracking**: Detailed lot-based inventory tracking with entry dates
- **Stock Valuation**: Real-time stock valuation calculations
- **Exit Slip Management**: Controlled stock exit with validation
- **Comprehensive Testing**: Full unit test coverage with Mockito

## 🛠️ Technology Stack

- **Backend**: Spring Boot 3.5.7
- **Database**: MySQL with JPA/Hibernate
- **Migration**: Liquibase for database versioning
- **Mapping**: MapStruct for DTO conversions
- **Testing**: JUnit 5 + Mockito
- **Build Tool**: Maven
- **Java Version**: 17

## 📁 Project Structure

```
src/
├── main/
│   ├── java/com/tricol/inventory_management/
│   │   ├── controller/          # REST API controllers
│   │   ├── dto/                 # Data Transfer Objects
│   │   ├── enums/              # Enumerations
│   │   ├── exception/          # Custom exceptions
│   │   ├── mapper/             # MapStruct mappers
│   │   ├── model/              # JPA entities
│   │   ├── repository/         # JPA repositories
│   │   ├── service/            # Business logic
│   │   └── specification/      # JPA specifications
│   └── resources/
│       ├── db/changelog/       # Liquibase migrations
│       └── application.properties
└── test/
    └── java/com/tricol/inventory_management/
        └── service/            # Unit tests
```

## 🗄️ Database Schema

### Core Entities
- **Product**: Product catalog management
- **Supplier**: Supplier information and relationships
- **SupplierOrder**: Purchase orders from suppliers
- **StockLot**: Individual stock lots with FIFO tracking
- **StockMovement**: All stock movements (IN/OUT)
- **ExitSlip**: Stock exit documentation

## 🧪 Testing

The project includes comprehensive unit tests covering:

- **StockValuationTest**: Stock valuation calculations
- **ExitSlipServiceFIFOTest**: FIFO logic validation
- **StockServiceTest**: Stock entry processing
- **StockMovementSearchTest**: Search functionality

Run tests with:
```bash
mvn test
```

## 🚀 Getting Started

### Prerequisites
- Java 17+
- Maven 3.6+
- MySQL 8.0+

### Setup
1. Clone the repository
2. Configure database in `application.properties`
3. Run Liquibase migrations: `mvn liquibase:update`
4. Start the application: `mvn spring-boot:run`

## 📊 API Endpoints

### Products
- `GET /api/products` - List all products
- `POST /api/products` - Create new product
- `PUT /api/products/{id}` - Update product
- `DELETE /api/products/{id}` - Delete product

### Suppliers
- `GET /api/suppliers` - List all suppliers
- `POST /api/suppliers` - Create new supplier

### Stock Management
- `GET /api/stock/movements` - Search stock movements
- `GET /api/stock/valuation` - Get total stock valuation
- `POST /api/exit-slips` - Create exit slip
- `PUT /api/exit-slips/{id}/validate` - Validate exit slip

## 🔄 FIFO Implementation

The system implements strict FIFO methodology:

1. **Stock Entry**: New lots are created with entry dates
2. **Stock Exit**: Oldest lots are consumed first automatically
3. **Lot Tracking**: Complete traceability of lot consumption
4. **Valuation**: Real-time calculation based on remaining lots

## 📈 Development Timeline

- **Day 1**: Initial Spring Boot project setup
- **Day 2**: Domain models and entities
- **Day 3**: JPA repositories and database configuration
- **Day 4**: Service layer with FIFO business logic
- **Day 5**: REST API controllers and DTOs
- **Day 6**: Comprehensive unit testing
- **Day 7**: Database migrations and documentation

## 👥 Contributors

- Tricol Development Team

## 📄 License

This project is proprietary to Tricol Company.