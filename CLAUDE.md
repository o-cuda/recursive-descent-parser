# Logic Expander - Recursive Descent Parser

## Project Overview

A Spring Boot 3.2 application that implements a Recursive Descent Parser for expanding logical expressions. The parser evaluates expressions containing AND, XOR, and NOT operators with variables and parentheses, returning all valid combinations.

**Tech Stack:**
- Java 21
- Spring Boot 3.2.0
- Maven
- SpringDoc OpenAPI (Swagger UI)
- Micrometer (Prometheus metrics)

## Architecture

### Package Structure
```
com.parser.logicexpander/
├── controller/          # REST API endpoints
│   └── LogicController.java
├── service/            # Business logic
│   ├── LogicService.java
│   └── parser/         # Parser implementation
│       ├── RecursiveDescentParser.java
│       ├── Tokenizer.java
│       ├── Token.java
│       ├── TokenType.java
│       └── Solution.java
└── model/              # Request/Response DTOs
    ├── ExpandRequest.java
    └── ExpandResponse.java
```

## Core Components

### 1. Tokenizer (`service/parser/Tokenizer.java`)
Converts input strings into tokens for parsing.
- **Variables**: Enclosed in curly braces `{pezzo1}`
- **Operators**: `AND`, `XOR`, `NOT` (case-insensitive)
- **Parentheses**: `(` and `)`
- Ends with `EOF` token

### 2. Recursive Descent Parser (`service/parser/RecursiveDescentParser.java`)
Implements the following grammar (operator precedence from lowest to highest):

```
expression      ::= xorExpression
xorExpression   ::= andExpression (XOR andExpression)*
andExpression   ::= notExpression (AND notExpression)*
notExpression   ::= NOT notExpression | primaryExpression
primaryExpression::= VARIABLE | LEFT_PAREN expression RIGHT_PAREN
```

**Key methods:**
- `parseXorExpression()` - Handles XOR (lowest precedence)
- `parseAndExpression()` - Handles AND (medium precedence)
- `parseNotExpression()` - Handles NOT (highest precedence, right-associative)
- `parsePrimaryExpression()` - Handles variables and parenthesized expressions

### 3. Solution (`service/parser/Solution.java`)
Represents a set of solutions from parsing a logical expression.

**Operations:**
- `single(value)` - Creates a solution with a single variable
- `negate(solution)` - NOT operation (prepends "NOT " to each solution)
- `and(left, right)` - Cartesian product (combines all solutions with " and ")
- `xor(left, right)` - Symmetric difference (union minus intersection)

### 4. Logic Service (`service/LogicService.java`)
Orchestrates the parsing pipeline:
1. Tokenizes the input expression
2. Parses tokens and computes solutions
3. Returns sorted list of solution strings

### 5. REST API (`controller/LogicController.java`)
**Endpoint:** `POST /api/expand`

**Request:**
```json
{
  "expression": "{pezzo1} AND ({pezzo3} XOR {pezzo4})"
}
```

**Response:**
```json
{
  "solutions": [
    "pezzo1 and pezzo3",
    "pezzo1 and pezzo4"
  ]
}
```

## Running the Application

### Build
```bash
mvn clean package
```

### Run
```bash
java -jar target/logic-expander-1.0.0.jar
```

Or with Maven:
```bash
mvn spring-boot:run
```

### Endpoints
- **API**: http://localhost:8080/api/expand
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **Health Check**: http://localhost:8080/actuator/health
- **Prometheus Metrics**: http://localhost:8080/actuator/prometheus

## Testing

Run tests with Maven:
```bash
mvn test
```

Test file: `src/test/java/com/parser/logicexpander/service/parser/RecursiveDescentParserTest.java`

## Expression Examples

| Expression | Result |
|------------|--------|
| `{pezzo1}` | `["pezzo1"]` |
| `{pezzo1} AND {pezzo2}` | `["pezzo1 and pezzo2"]` |
| `{pezzo1} XOR {pezzo2}` | `["pezzo1", "pezzo2"]` |
| `{pezzo1} XOR {pezzo1}` | `[]` (empty - symmetric difference of identical sets) |
| `NOT {pezzo1}` | `["NOT pezzo1"]` |
| `{pezzo1} AND ({pezzo3} XOR {pezzo4})` | `["pezzo1 and pezzo3", "pezzo1 and pezzo4"]` |

## Error Handling

- **400 Bad Request**: Null/empty expression or parse error
- **500 Internal Server Error**: Unexpected errors
- Parse exceptions return detailed error messages via `ErrorResponse`

## Logging

Configured in `src/main/resources/application.yml`:
- Application logs: INFO level
- Spring Web: INFO level
- SLF4J with Logback

## Metrics

Custom Micrometer counters:
- `logic.expand.requests` - Total expansion requests
- `logic.expand.errors` - Total expansion errors
