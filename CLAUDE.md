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
│       ├── Solution.java
│       ├── ASTNode.java           # AST interface for verification
│       ├── VariableNode.java      # Variable AST node
│       ├── AndNode.java           # AND operation AST node
│       ├── XorNode.java           # XOR operation AST node
│       └── NotNode.java           # NOT operation AST node
└── model/              # Request/Response DTOs
    ├── ExpandRequest.java
    ├── ExpandResponse.java
    ├── VerifyRequest.java
    └── VerifyResponse.java
```

## Core Components

### 1. Tokenizer (`service/parser/Tokenizer.java`)
Converts input strings into tokens for parsing.
- **Variables**: Enclosed in curly braces `{pezzo1}`
- **Operators**: `AND`, `XOR`, `NOT` (case-insensitive)
- **Parentheses**: `(` and `)`
- Ends with `EOF` token

**Validation:**
- Variables MUST be enclosed in curly braces
- Throws `ParseException` with clear error messages for:
  - Variables without braces: `"Boolean variable 'pezzo1' at position 0 must be enclosed in curly braces. Example: {pezzo1}"`
  - Nested braces: `"Boolean variable cannot contain '{' at position 12"`
  - Unclosed braces: `"Unclosed curly brace for variable starting at position 0"`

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
- `parse()` - Generates all solutions (for `/api/expand` endpoint)
- `parseAST()` - Builds AST for efficient verification (for `/api/verify` endpoint)
- `parseXorExpression()` - Handles XOR (lowest precedence)
- `parseAndExpression()` - Handles AND (medium precedence)
- `parseNotExpression()` - Handles NOT (highest precedence, right-associative)
- `parsePrimaryExpression()` - Handles variables and parenthesized expressions

### 3. AST Nodes (Optimized Verification)
The AST nodes enable efficient verification without generating all solutions:

- **`ASTNode`** - Interface with `containsAny(Set<String> candidates)` method
- **`VariableNode`** - Checks if candidate matches the variable
- **`AndNode`** - Splits candidate by " and " and validates both parts recursively
- **`XorNode`** - Checks if candidate is in exactly one side (symmetric difference)
- **`NotNode`** - Validates "NOT " prefix and checks remaining part

**Performance Benefit:** Verification is O(tree depth) instead of O(all solutions)

### 4. Solution (`service/parser/Solution.java`)
Represents a set of solutions from parsing a logical expression.

**Operations:**
- `single(value)` - Creates a solution with a single variable
- `negate(solution)` - NOT operation (prepends "NOT " to each solution)
- `and(left, right)` - Cartesian product (combines all solutions with " and ")
- `xor(left, right)` - Symmetric difference (union minus intersection)
- `contains(solution)` - O(1) lookup using HashSet
- `containsAny(solution)` - Checks if any solution exists in another set

### 5. Logic Service (`service/LogicService.java`)
Orchestrates the parsing pipeline:

**For Expansion (`/api/expand`):**
1. Tokenizes the input expression
2. Parses tokens and computes solutions
3. Returns sorted list of solution strings

**For Verification (`/api/verify`):**
1. Parses main expression into AST (lightweight tree structure)
2. Parses verifySolution into candidate set (usually 1-2 values)
3. Checks if any candidate is valid using AST traversal with early exit
4. Returns verification result

### 6. REST API (`controller/LogicController.java`)

#### Expand Endpoint: `POST /api/expand`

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
    "{pezzo1} and {pezzo3}",
    "{pezzo1} and {pezzo4}"
  ]
}
```

#### Verify Endpoint: `POST /api/verify`

**Request:**
```json
{
  "expression": "{pezzo1} AND {pezzo2} AND ({pezzo3} XOR {pezzo4})",
  "verifySolution": "{pezzo1} AND {pezzo2} AND {pezzo3}"
}
```

**Response (Valid):**
```json
{
  "isValid": true,
  "solution": "{pezzo1} and {pezzo2} and {pezzo3}"
}
```

**Response (Invalid):**
```json
{
  "isValid": false,
  "solution": "{pezzo5}"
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
- **Expand API**: http://localhost:8080/api/expand
- **Verify API**: http://localhost:8080/api/verify
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **Health Check**: http://localhost:8080/actuator/health
- **Prometheus Metrics**: http://localhost:8080/actuator/prometheus

## Testing

Run tests with Maven:
```bash
mvn test
```

Test files:
- `src/test/java/com/parser/logicexpander/service/parser/RecursiveDescentParserTest.java` - Parser unit tests
- `src/test/java/com/parser/logicexpander/service/LogicServiceTest.java` - Service integration tests

## Expression Examples

| Expression | Result |
|------------|--------|
| `{pezzo1}` | `["{pezzo1}"]` |
| `{pezzo1} AND {pezzo2}` | `["{pezzo1} and {pezzo2}"]` |
| `{pezzo1} XOR {pezzo2}` | `["{pezzo1}", "{pezzo2}"]` |
| `{pezzo1} XOR {pezzo1}` | `[]` (empty - symmetric difference of identical sets) |
| `NOT {pezzo1}` | `["NOT {pezzo1}"]` |
| `{pezzo1} AND ({pezzo3} XOR {pezzo4})` | `["{pezzo1} and {pezzo3}", "{pezzo1} and {pezzo4}"]` |

## Verification Examples

| Expression | Verify Solution | Valid? |
|------------|-----------------|--------|
| `{pezzo1} AND ({pezzo3} XOR {pezzo4})` | `{pezzo1} AND {pezzo3}` | ✅ Yes |
| `{pezzo1} AND ({pezzo3} XOR {pezzo4})` | `{pezzo5}` | ❌ No |
| `{A} XOR {B} XOR {C}` | `{A}` | ✅ Yes |
| `NOT {pezzo1} AND {pezzo2}` | `NOT {pezzo1} and {pezzo2}` | ✅ Yes |

## Error Handling

- **400 Bad Request**: Null/empty expression, parse error, or invalid variable format
  - `"Boolean variable 'pezzo1' at position 0 must be enclosed in curly braces. Example: {pezzo1}"`
  - `"Boolean variable cannot contain '{' at position 12"`
  - `"Unclosed curly brace for variable starting at position 0"`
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
- `logic.verify.requests` - Total verification requests (tracked via expand counter)
- `logic.verify.errors` - Total verification errors (tracked via expand counter)
