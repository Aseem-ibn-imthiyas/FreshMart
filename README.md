# FreshMart Grocery Delivery System

A Java-based console application designed to manage grocery store operations, including product management, inventory control, customer accounts, order processing, and invoice generation.

## Project Overview

The FreshMart Grocery Delivery System is an object-oriented grocery management application developed using Java 21. The system provides separate functionalities for administrators and customers, allowing grocery store operations to be managed through a structured command-line interface.

The application uses CSV files for data persistence, enabling customer, product, and order information to be stored and retrieved between application sessions.

## Key Features

### Administrator Module

- Administrator authentication.
- Add, update, search, view, and remove products.
- Manage product stock quantities and availability.
- View inventory by category.
- Monitor available, low-stock, and out-of-stock products.
- View inventory valuation and stock summaries.
- Manage customer records.
- View and manage customer orders.
- Update order statuses.

### Customer Module

- Customer registration and authentication.
- Manage personal account information.
- Browse products and filter by category.
- Search products by name or product ID.
- Add products to a shopping cart.
- Place grocery orders.
- Select delivery dates and time slots.
- View order history and order details.
- Cancel eligible orders.
- View generated invoices.

### Billing and Invoice Management

- Calculate product subtotals.
- Apply category-specific discounts when the order qualifies.
- Calculate category-specific taxes.
- Calculate delivery charges.
- Generate detailed invoices with final payable amounts.

## Business Rules

The system implements the following business rules:

| Category | Delivery Fee (LKR) | Minimum Order (LKR) | Discount | Tax |
| --- | ---: | ---: | ---: | ---: |
| Vegetables | 300 | 2,000 | 5% | 5% |
| Fruits | 350 | 2,500 | 5% | 5% |
| Dairy | 400 | 3,000 | 8% | 8% |
| Household Essentials | 500 | 4,000 | 10% | 10% |

Additional rules:

- The overall product total must exceed LKR 10,000 to qualify for category discounts.
- Each selected category must satisfy its minimum order value.
- Only available products can be added to an order.
- Same-day delivery is not permitted.
- Stock quantities are updated when orders are successfully placed.
- Eligible order cancellations restore the corresponding stock quantities.
- Orders cannot be cancelled after reaching the `OUT_FOR_DELIVERY` or `DELIVERED` status.

## Technologies Used

| Technology | Purpose |
| --- | --- |
| Java 21 | Core application development |
| JDK 21 | Compilation and execution |
| Visual Studio Code | Development environment |
| CSV Files | Data persistence |
| Java Collections Framework | Data management |
| Java Stream API | Collection processing |
| BigDecimal | Financial calculations |
| PBKDF2WithHmacSHA256 | Password hashing |
| Git and GitHub | Version control |

## Project Structure

```text
FreshMart/
│
├── data/
│   ├── customers.csv
│   ├── orders.csv
│   └── products.csv
│
├── src/
│   └── freshmart/
│       ├── Main.java
│       ├── enums/
│       ├── model/
│       ├── repository/
│       ├── service/
│       ├── util/
│       └── [Test Classes]
│
├── .gitignore
└── README.md
```

### Package Organisation

- **model:** Contains the core application entities, including User, Admin, Customer, Product, Order, Delivery, and Invoice.
- **service:** Implements business logic for authentication, product management, inventory, order processing, and billing.
- **repository:** Defines repository interfaces and CSV-based repository implementations.
- **util:** Contains reusable utilities for CSV processing, input validation, password hashing, and invoice formatting.
- **enums:** Defines application categories, stock statuses, order statuses, and delivery time slots.

## Prerequisites

Before running the application, ensure that the following software is installed:

- Java Development Kit (JDK) 21 or later.
- Visual Studio Code or another Java-compatible development environment.
- Windows Command Prompt or a compatible terminal.
- Git (optional, for version control).

Verify your Java installation:

```cmd
java -version
javac -version
```

## Installation and Execution

### 1. Clone the Repository

```cmd
git clone https://github.com/Aseem-ibn-imthiyas/FreshMart.git
```

### 2. Navigate to the Project Directory

```cmd
cd FreshMart
```

### 3. Compile the Java Source Files

Run the following commands using Windows Command Prompt:

```cmd
dir /s /b src\*.java > sources.txt
javac -d out @sources.txt
```

### 4. Run the Application

```cmd
java -cp out freshmart.Main
```

## Data Persistence

The application uses CSV-based file persistence instead of a relational database.

The following files are used:

- `customers.csv` – Stores registered customer information.
- `products.csv` – Stores product information and stock quantities.
- `orders.csv` – Stores order information, delivery details, and product snapshots.

The application reads existing records during initialisation and updates the relevant CSV files when supported operations are performed.

## Application Limitations

- The application uses a command-line interface rather than a graphical user interface.
- CSV files are used for persistence instead of a database management system.
- Online payment processing is not implemented.
- Live delivery tracking and external notification services are not implemented.
- Administrator account management is limited to the existing implementation.

## Project Information

**Project Name:** FreshMart Grocery Delivery System

**Module:** Programming III – Patterns and Algorithms

**Assessment:** Object-Oriented Design and Implementation

**Programming Language:** Java

**Academic Institution:** ESOFT Metro Campus

**Awarding University:** Kingston University

## Repository

GitHub: <https://github.com/Aseem-ibn-imthiyas/FreshMart>

## Author

Developed as an individual academic coursework project.
