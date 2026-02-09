# Logic Expander - Recursive Descent Parser

---

[🇮🇹 Versione Italiana](#versione-italiana) | [English Version](#english-version)

---

<a name="english-version"></a>
## English Version

### Introduction

Welcome to the **Logic Expander** - a Java application that implements a **Recursive Descent Parser** to evaluate and expand logical expressions. If you've ever wondered how computers understand and process mathematical or logical formulas, this project demonstrates exactly that.

This application takes logical expressions like:

```
{pezzo1} AND ({pezzo3} XOR {pezzo4})
```

And expands them into all possible valid combinations:

```
{pezzo1} and {pezzo3}
{pezzo1} and {pezzo4}
```

### What is a Recursive Descent Parser?

A **Recursive Descent Parser** is a top-down parser that uses a set of recursive procedures to process input. Think of it as climbing down a tree - each rule in our grammar is like a branch, and we explore each branch recursively until we reach the leaves (the actual values).

**Why "Recursive"?** Because the parser calls itself to handle nested structures.

**Why "Descent"?** Because we start from the top-level rule and work our way down to the basic elements.

### How It Works - Step by Step

Let's walk through the entire process using a concrete example:

#### Example Expression: `{pezzo1} AND {pezzo2}`

---

### Step 1: Tokenization (Breaking It Down)

Before we can parse, we need to break the input string into meaningful pieces called **tokens**.

**Input:** `{pezzo1} AND {pezzo2}`

**Tokenizer Process:**

```
Position 0:  Found '{' → Read variable name "pezzo1" until '}'
              → Token: VARIABLE("pezzo1")

Position 9:  Found 'A' → Read word "AND"
              → Token: AND

Position 14: Found '{' → Read variable name "pezzo2" until '}'
              → Token: VARIABLE("pezzo2")

End:        → Token: EOF
```

**Result:** `[VARIABLE("{pezzo1}"), AND, VARIABLE("{pezzo2}"), EOF]`

The tokenizer scans left to right, identifying:
- **Variables** (inside curly braces `{...}`)
- **Operators** (AND, XOR, NOT)
- **Parentheses** (for grouping)
- **EOF** (End of File - signals the end)

---

### Step 2: Understanding the Grammar

The parser follows a set of rules called a **grammar**. This grammar defines how tokens can be combined:

```
expression      ::= xorExpression
xorExpression   ::= andExpression (XOR andExpression)*
andExpression   ::= notExpression (AND notExpression)*
notExpression   ::= NOT notExpression | primaryExpression
primaryExpression::= VARIABLE | LEFT_PAREN expression RIGHT_PAREN
```

**What does this mean?**

- `::=` means "is composed of"
- `*` means "zero or more times"
- `|` means "or"

**Operator Precedence (from lowest to highest):**

1. **XOR** - Evaluated last (lowest precedence)
2. **AND** - Evaluated before XOR
3. **NOT** - Evaluated first (highest precedence)
4. **Parentheses** - Override default precedence

This is similar to how `2 + 3 * 4` equals `14` (not `20`) because multiplication has higher precedence than addition.

---

### Step 3: Parsing - The Recursive Descent

Now let's see how the parser processes our tokens.

#### Parsing `{pezzo1} AND {pezzo2}`

**Initial State:**
```
Tokens: [VARIABLE("pezzo1"), AND, VARIABLE("pezzo2"), EOF]
Current: 0
```

**Step 3.1: Enter `parseExpression()`**

```java
parseExpression() → calls parseXorExpression()
```

**Step 3.2: Enter `parseXorExpression()`**

```java
parseXorExpression() → calls parseAndExpression()
```

**Step 3.3: Enter `parseAndExpression()`**

First, parse the left side:
```java
parseAndExpression() → calls parseNotExpression()
```

**Step 3.4: Enter `parseNotExpression()`**

No NOT operator found, so:
```java
parseNotExpression() → calls parsePrimaryExpression()
```

**Step 3.5: Enter `parsePrimaryExpression()`**

Found a VARIABLE token! Create a solution:
```java
return Solution.single("{pezzo1}")
// Result: Solution containing ["{pezzo1}"]
```

**Step 3.6: Back in `parseAndExpression()`**

Now check for AND operator:
```java
while (match(TokenType.AND)) {  // TRUE!
    advance();  // Consume AND
    Solution right = parseNotExpression();  // Parse right side

    // Right side returns: Solution containing ["pezzo2"]

    left = Solution.and(left, right);
    // AND operation: Combine "{pezzo1}" with "{pezzo2}"
    // Result: ["{pezzo1} and {pezzo2}"]
}
```

**Step 3.7: Check for more XOR operators**

```java
// Back in parseXorExpression()
while (match(TokenType.XOR)) {  // FALSE - no more XOR
    // Skip this loop
}
return left;  // Return ["{pezzo1} and {pezzo2}"]
```

**Final Result:** `["{pezzo1} and {pezzo2}"]`

---

### Step 4: Understanding Solution Operations

The `Solution` class represents sets of possible values and provides operations to combine them.

#### 4.1 SINGLE Operation
Creates a solution with one value:

```java
Solution.single("{pezzo1}")
→ Returns: ["{pezzo1}"]
```

#### 4.2 AND Operation (Cartesian Product)
Combines every solution from the left with every solution from the right:

```java
Left:  ["{pezzo1}", "{pezzo2}"]
Right: ["{pezzo3}", "{pezzo4}"]

AND Operation:
  {pezzo1} + {pezzo3} → "{pezzo1} and {pezzo3}"
  {pezzo1} + {pezzo4} → "{pezzo1} and {pezzo4}"
  {pezzo2} + {pezzo3} → "{pezzo2} and {pezzo3}"
  {pezzo2} + {pezzo4} → "{pezzo2} and {pezzo4}"

Result: ["{pezzo1} and {pezzo3}", "{pezzo1} and {pezzo4}",
         "{pezzo2} and {pezzo3}", "{pezzo2} and {pezzo4}"]
```

**Think of it as:** Every possible combination!

#### 4.3 XOR Operation (Symmetric Difference)
Returns values that are in left OR right, but NOT in both:

```java
Left:  ["{pezzo1}", "{pezzo2}", "{pezzo3}"]
Right: ["{pezzo2}", "{pezzo3}", "{pezzo4}"]

Union (all):  ["{pezzo1}", "{pezzo2}", "{pezzo3}", "{pezzo4}"]
Intersection (both): ["{pezzo2}", "{pezzo3}"]

XOR = Union - Intersection
     = ["{pezzo1}", "{pezzo4}"]

Result: ["{pezzo1}", "{pezzo4}"]
```

**Think of it as:** "Either me OR you, but not both!"

#### 4.4 NOT Operation
Negates each solution by prefixing with "NOT ":

```java
Input: ["{pezzo1}", "{pezzo2}"]

NOT Operation:
  {pezzo1} → "NOT {pezzo1}"
  {pezzo2} → "NOT {pezzo2}"

Result: ["NOT {pezzo1}", "NOT {pezzo2}"]
```

---

### Complex Example Walkthrough

Let's parse: `{pezzo1} AND ({pezzo3} XOR {pezzo4})`

#### Tokenization
```
[VARIABLE("pezzo1"), AND, LEFT_PAREN, VARIABLE("pezzo3"),
 XOR, VARIABLE("pezzo4"), RIGHT_PAREN, EOF]
```

#### Parsing Flow

```
parseExpression()
  └─ parseXorExpression()
      └─ parseAndExpression()
          │
          ├─ Parse left side of AND
          │   └─ parseNotExpression() → parsePrimaryExpression()
          │       └─ Found: {pezzo1}
          │       └─ Solution: ["{pezzo1}"]
          │
          ├─ Found AND operator
          │
          └─ Parse right side of AND
              └─ parseNotExpression() → parsePrimaryExpression()
                  └─ Found LEFT_PAREN
                  └─ parseExpression() (nested)
                      └─ parseXorExpression()
                          │
                          ├─ Parse left side of XOR
                          │   └─ Found: {pezzo3}
                          │   └─ Solution: ["{pezzo3}"]
                          │
                          ├─ Found XOR operator
                          │
                          └─ Parse right side of XOR
                              └─ Found: {pezzo4}
                              └─ Solution: ["{pezzo4}"]

                          XOR Operation:
                            ["{pezzo3}"] XOR ["{pezzo4}"]
                            = ["{pezzo3}", "{pezzo4}"]

                  └─ Found RIGHT_PAREN
                  └─ Solution: ["{pezzo3}", "{pezzo4}"]

          AND Operation:
            ["{pezzo1}"] AND ["{pezzo3}", "{pezzo4}"]
            = ["{pezzo1} and {pezzo3}", "{pezzo1} and {pezzo4}"]
```

**Final Result:**
```
{pezzo1} and {pezzo3}
{pezzo1} and {pezzo4}
```

---

### Why Operator Precedence Matters

Consider: `{A} XOR {B} AND {C}`

**Without precedence rules** (left to right):
```
({A} XOR {B}) AND {C}
= ["{A}", "{B}"] AND ["{C}"]
= ["{A} and {C}", "{B} and {C}"]
```

**With correct precedence** (AND before XOR):
```
{A} XOR ({B} AND {C})
= ["{A}"] XOR ["{B} and {C}"]
= ["{A}", "{B} and {C}"]
```

Very different results! The grammar ensures correct evaluation order.

---

### REST API Usage

#### Starting the Application

```bash
# Build the project
mvn clean package

# Run the application
java -jar target/logic-expander-1.0.0.jar
```

The server starts on `http://localhost:8080`

#### Expand Endpoint

**Endpoint:** `POST http://localhost:8080/api/expand`

**Request Body:**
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

#### Verify Endpoint (Optimized with AST)

**Endpoint:** `POST http://localhost:8080/api/verify`

The verify endpoint uses an **AST-based verification algorithm** that efficiently checks if a solution is valid without generating all possible solutions. This provides significant performance benefits for complex expressions.

**Request Body:**
```json
{
  "expression": "{pezzo1} AND {pezzo2} AND ({pezzo3} XOR {pezzo4})",
  "verifySolution": "{pezzo1} AND {pezzo2} AND {pezzo3}"
}
```

**Response (Valid Solution):**
```json
{
  "isValid": true,
  "solution": "{pezzo1} and {pezzo2} and {pezzo3}"
}
```

**Response (Invalid Solution):**
```json
{
  "isValid": false,
  "solution": "{pezzo5}"
}
```

#### Using cURL

**Expand:**
```bash
curl -X POST http://localhost:8080/api/expand \
  -H "Content-Type: application/json" \
  -d '{"expression": "{pezzo1} AND ({pezzo3} XOR {pezzo4})"}'
```

**Verify:**
```bash
curl -X POST http://localhost:8080/api/verify \
  -H "Content-Type: application/json" \
  -d '{
    "expression": "{pezzo1} AND {pezzo2} AND ({pezzo3} XOR {pezzo4})",
    "verifySolution": "{pezzo1} AND {pezzo2} AND {pezzo3}"
  }'
```

#### Using Swagger UI

Open your browser and navigate to:
```
http://localhost:8080/swagger-ui.html
```

Interactive API documentation is available for testing.

---

### Testing

Run the test suite:

```bash
mvn test
```

Test cases cover:
- Simple variables
- AND operations
- XOR operations
- NOT operations
- Complex nested expressions
- Edge cases (same variable XOR, empty results)

---

### Project Structure

```
src/main/java/com/parser/logicexpander/
├── LogicExpanderApplication.java    # Main Spring Boot application
├── controller/
│   └── LogicController.java         # REST API endpoints (expand & verify)
├── model/
│   ├── ExpandRequest.java           # Request DTO for expand
│   ├── ExpandResponse.java          # Response DTO for expand
│   ├── VerifyRequest.java           # Request DTO for verify
│   └── VerifyResponse.java          # Response DTO for verify
└── service/
    ├── LogicService.java            # Service layer
    └── parser/
        ├── RecursiveDescentParser.java  # Core parser & AST builder
        ├── Tokenizer.java               # Tokenizer with validation
        ├── Token.java                   # Token representation
        ├── TokenType.java               # Token types enum
        ├── Solution.java                # Solution set operations
        ├── ASTNode.java                 # AST interface for verification
        ├── VariableNode.java            # Variable AST node
        ├── AndNode.java                 # AND operation AST node
        ├── XorNode.java                 # XOR operation AST node
        └── NotNode.java                 # NOT operation AST node
```

---

### More Expression Examples

| Expression | Description | Result |
|------------|-------------|--------|
| `{A}` | Single variable | `["{A}"]` |
| `{A} AND {B}` | Simple AND | `["{A} and {B}"]` |
| `{A} AND {B} AND {C}` | Multiple AND | `["{A} and {B} and {C}"]` |
| `{A} XOR {B}` | Simple XOR | `["{A}", "{B}"]` |
| `{A} XOR {A}` | XOR with same (empty) | `[]` |
| `NOT {A}` | Simple NOT | `["NOT {A}"]` |
| `{A} XOR {B} XOR {C}` | Multiple XOR | `["{A}", "{B}", "{C}"]` |
| `NOT {A} AND {B}` | NOT has precedence | `["NOT {A} and {B}"]` |
| `({A} XOR {B}) AND {C}` | Parentheses override | `["{A} and {C}", "{B} and {C}"]` |

---

### Key Takeaways

1. **Tokenization** converts raw text into structured tokens
2. **Grammar** defines the rules for combining tokens
3. **Recursive Descent** uses recursive functions to process nested structures
4. **Operator Precedence** determines evaluation order
5. **Solution Operations** combine sets of values using set theory

This pattern is used everywhere:
- Programming language compilers
- Calculator applications
- Configuration file parsers
- Query language interpreters

---

<a name="versione-italiana"></a>
## Versione Italiana

### Introduzione

Benvenuti nel **Logic Expander** - un'applicazione Java che implementa un **Recursive Descent Parser** (parser discendente ricorsivo) per valutare ed espandere espressioni logiche. Se ti sei mai chiesto come i computer comprendono ed elaborano formule matematiche o logiche, questo progetto mostra esattamente come funziona.

Questa applicazione prende espressioni logiche come:

```
{pezzo1} AND ({pezzo3} XOR {pezzo4})
```

E le espande in tutte le combinazioni valide:

```
{pezzo1} and {pezzo3}
{pezzo1} and {pezzo4}
```

### Cos'è un Recursive Descent Parser?

Un **Recursive Descent Parser** è un parser top-down che utilizza un insieme di procedure ricorsive per elaborare l'input. Immaginalo come scendere lungo un albero - ogni regola della nostra grammatica è come un ramo, e esploriamo ogni ramo ricorsivamente finché non arriviamo alle foglie (i valori effettivi).

**Perché "Ricorsivo"?** Perché il parser chiama se stesso per gestire strutture annidate.

**Perché "Discendente"?** Perché partiamo dalla regola di livello superiore e scendiamo verso gli elementi di base.

### Come Funziona - Passo Dopo Passo

Analizziamo l'intero processo usando un esempio concreto:

#### Esempio: `{pezzo1} AND {pezzo2}`

---

### Passo 1: Tokenizzazione (Scomposizione)

Prima di poter analizzare, dobbiamo scomporre la stringa di input in pezzi significativi chiamati **token**.

**Input:** `{pezzo1} AND {pezzo2}`

**Processo di Tokenizzazione:**

```
Posizione 0:  Trovato '{' → Leggi nome variabile "pezzo1" fino a '}'
                → Token: VARIABLE("pezzo1")

Posizione 9:  Trovato 'A' → Leggi parola "AND"
                → Token: AND

Posizione 14: Trovato '{' → Leggi nome variabile "pezzo2" fino a '}'
                → Token: VARIABLE("pezzo2")

Fine:         → Token: EOF
```

**Risultato:** `[VARIABLE("pezzo1"), AND, VARIABLE("pezzo2"), EOF]`

Il tokenizer scansiona da sinistra a destra, identificando:
- **Variabili** (tra parentesi graffe `{...}`)
- **Operatori** (AND, XOR, NOT)
- **Parentesi** (per il raggruppamento)
- **EOF** (End of File - segnala la fine)

---

### Passo 2: Comprendere la Grammatica

Il parser segue un insieme di regole chiamate **grammatica**. Questa grammatica definisce come i token possono essere combinati:

```
expression      ::= xorExpression
xorExpression   ::= andExpression (XOR andExpression)*
andExpression   ::= notExpression (AND notExpression)*
notExpression   ::= NOT notExpression | primaryExpression
primaryExpression::= VARIABLE | LEFT_PAREN expression RIGHT_PAREN
```

**Cosa significa?**

- `::=` significa "è composto da"
- `*` significa "zero o più volte"
- `|` significa "oppure"

**Precedenza degli Operatori (dal più basso al più alto):**

1. **XOR** - Valutato per ultimo (precedenza più bassa)
2. **AND** - Valutato prima di XOR
3. **NOT** - Valutato per primo (precedenza più alta)
4. **Parentesi** - Sovrascrivono la precedenza predefinita

Questo è simile a come `2 + 3 * 4` dà `14` (non `20`) perché la moltiplicazione ha precedenza più alta dell'addizione.

---

### Passo 3: Parsing - La Discesa Ricorsiva

Vediamo ora come il parser elabora i nostri token.

#### Parsing di `{pezzo1} AND {pezzo2}`

**Stato Iniziale:**
```
Token: [VARIABLE("pezzo1"), AND, VARIABLE("pezzo2"), EOF]
Corrente: 0
```

**Passo 3.1: Entra in `parseExpression()`**

```java
parseExpression() → chiama parseXorExpression()
```

**Passo 3.2: Entra in `parseXorExpression()`**

```java
parseXorExpression() → chiama parseAndExpression()
```

**Passo 3.3: Entra in `parseAndExpression()`**

Prima, analizza il lato sinistro:
```java
parseAndExpression() → chiama parseNotExpression()
```

**Passo 3.4: Entra in `parseNotExpression()`**

Nessun operatore NOT trovato, quindi:
```java
parseNotExpression() → chiama parsePrimaryExpression()
```

**Passo 3.5: Entra in `parsePrimaryExpression()`**

Trovato un token VARIABLE! Crea una soluzione:
```java
return Solution.single("pezzo1")
// Risultato: Solution contenente ["pezzo1"]
```

**Passo 3.6: Torna in `parseAndExpression()`**

Ora controlla l'operatore AND:
```java
while (match(TokenType.AND)) {  // VERO!
    advance();  // Consuma AND
    Solution right = parseNotExpression();  // Analizza lato destro

    // Il lato destro restituisce: Solution contenente ["pezzo2"]

    left = Solution.and(left, right);
    // Operazione AND: Combina "pezzo1" con "pezzo2"
    // Risultato: ["pezzo1 and pezzo2"]
}
```

**Passo 3.7: Controlla altri operatori XOR**

```java
// Torna in parseXorExpression()
while (match(TokenType.XOR)) {  // FALSO - nessun altro XOR
    // Salta questo ciclo
}
return left;  // Restituisce ["pezzo1 and pezzo2"]
```

**Risultato Finale:** `["pezzo1 and pezzo2"]`

---

### Passo 4: Comprendere le Operazioni sulle Soluzioni

La classe `Solution` rappresenta insiemi di possibili valori e fornisce operazioni per combinarli.

#### 4.1 Operazione SINGLE
Crea una soluzione con un solo valore:

```java
Solution.single("pezzo1")
→ Restituisce: ["pezzo1"]
```

#### 4.2 Operazione AND (Prodotto Cartesiano)
Combina ogni soluzione del lato sinistro con ogni soluzione del lato destro:

```java
Sinistra:  ["pezzo1", "pezzo2"]
Destra:    ["pezzo3", "pezzo4"]

Operazione AND:
  pezzo1 + pezzo3 → "pezzo1 and pezzo3"
  pezzo1 + pezzo4 → "pezzo1 and pezzo4"
  pezzo2 + pezzo3 → "pezzo2 and pezzo3"
  pezzo2 + pezzo4 → "pezzo2 and pezzo4"

Risultato: ["pezzo1 and pezzo3", "pezzo1 and pezzo4",
            "pezzo2 and pezzo3", "pezzo2 and pezzo4"]
```

**Pensalo come:** Ogni possibile combinazione!

#### 4.3 Operazione XOR (Differenza Simmetrica)
Restituisce valori che sono nel sinistro OR nel destro, ma NON in entrambi:

```java
Sinistra:  ["pezzo1", "pezzo2", "pezzo3"]
Destra:    ["pezzo2", "pezzo3", "pezzo4"]

Unione (tutti):      ["pezzo1", "pezzo2", "pezzo3", "pezzo4"]
Intersezione (entrambi): ["pezzo2", "pezzo3"]

XOR = Unione - Intersezione
    = ["pezzo1", "pezzo4"]

Risultato: ["pezzo1", "pezzo4"]
```

**Pensalo come:** "O io o te, ma non entrambi!"

#### 4.4 Operazione NOT
Nega ogni soluzione anteponendo "NOT ":

```java
Input: ["pezzo1", "pezzo2"]

Operazione NOT:
  pezzo1 → "NOT pezzo1"
  pezzo2 → "NOT pezzo2"

Risultato: ["NOT pezzo1", "NOT pezzo2"]
```

---

### Esempio Complesso Passo per Passo

Analizziamo: `{pezzo1} AND ({pezzo3} XOR {pezzo4})`

#### Tokenizzazione
```
[VARIABLE("pezzo1"), AND, LEFT_PAREN, VARIABLE("pezzo3"),
 XOR, VARIABLE("pezzo4"), RIGHT_PAREN, EOF]
```

#### Flusso di Parsing

```
parseExpression()
  └─ parseXorExpression()
      └─ parseAndExpression()
          │
          ├─ Analizza lato sinistro di AND
          │   └─ parseNotExpression() → parsePrimaryExpression()
          │       └─ Trovato: {pezzo1}
          │       └─ Solution: ["pezzo1"]
          │
          ├─ Trovato operatore AND
          │
          └─ Analizza lato destro di AND
              └─ parseNotExpression() → parsePrimaryExpression()
                  └─ Trovato LEFT_PAREN
                  └─ parseExpression() (annidato)
                      └─ parseXorExpression()
                          │
                          ├─ Analizza lato sinistro di XOR
                          │   └─ Trovato: {pezzo3}
                          │   └─ Solution: ["pezzo3"]
                          │
                          ├─ Trovato operatore XOR
                          │
                          └─ Analizza lato destro di XOR
                              └─ Trovato: {pezzo4}
                              └─ Solution: ["pezzo4"]

                          Operazione XOR:
                            ["pezzo3"] XOR ["pezzo4"]
                            = ["pezzo3", "pezzo4"]

                  └─ Trovato RIGHT_PAREN
                  └─ Solution: ["pezzo3", "pezzo4"]

          Operazione AND:
            ["pezzo1"] AND ["pezzo3", "pezzo4"]
            = ["pezzo1 and pezzo3", "pezzo1 and pezzo4"]
```

**Risultato Finale:**
```
pezzo1 and pezzo3
pezzo1 and pezzo4
```

---

### Perché la Precedenza degli Operatori è Importante

Consideriamo: `{A} XOR {B} AND {C}`

**Senza regole di precedenza** (da sinistra a destra):
```
({A} XOR {B}) AND {C}
= ["A", "B"] AND ["C"]
= ["A and C", "B and C"]
```

**Con precedenza corretta** (AND prima di XOR):
```
{A} XOR ({B} AND {C})
= ["A"] XOR ["B and C"]
= ["A", "B and C"]
```

Risultati molto diversi! La grammatica assicura l'ordine di valutazione corretto.

---

### Utilizzo dell'API REST

#### Avvio dell'Applicazione

```bash
# Compila il progetto
mvn clean package

# Esegui l'applicazione
java -jar target/logic-expander-1.0.0.jar
```

Il server parte su `http://localhost:8080`

#### Endpoint Expand

**Endpoint:** `POST http://localhost:8080/api/expand`

**Body della Richiesta:**
```json
{
  "expression": "{pezzo1} AND ({pezzo3} XOR {pezzo4})"
}
```

**Risposta:**
```json
{
  "solutions": [
    "{pezzo1} and {pezzo3}",
    "{pezzo1} and {pezzo4}"
  ]
}
```

#### Endpoint Verify (Ottimizzato con AST)

**Endpoint:** `POST http://localhost:8080/api/verify`

L'endpoint verify utilizza un **algoritmo di verifica basato su AST** che verifica in modo efficiente se una soluzione è valida senza generare tutte le possibili soluzioni. Questo fornisce benefici significativi in termini di prestazioni per espressioni complesse.

**Body della Richiesta:**
```json
{
  "expression": "{pezzo1} AND {pezzo2} AND ({pezzo3} XOR {pezzo4})",
  "verifySolution": "{pezzo1} AND {pezzo2} AND {pezzo3}"
}
```

**Risposta (Soluzione Valida):**
```json
{
  "isValid": true,
  "solution": "{pezzo1} and {pezzo2} and {pezzo3}"
}
```

**Risposta (Soluzione Non Valida):**
```json
{
  "isValid": false,
  "solution": "{pezzo5}"
}
```

#### Usare cURL

**Expand:**
```bash
curl -X POST http://localhost:8080/api/expand \
  -H "Content-Type: application/json" \
  -d '{"expression": "{pezzo1} AND ({pezzo3} XOR {pezzo4})"}'
```

**Verify:**
```bash
curl -X POST http://localhost:8080/api/verify \
  -H "Content-Type: application/json" \
  -d '{
    "expression": "{pezzo1} AND {pezzo2} AND ({pezzo3} XOR {pezzo4})",
    "verifySolution": "{pezzo1} AND {pezzo2} AND {pezzo3}"
  }'
```

#### Usare Swagger UI

Apri il browser e naviga su:
```
http://localhost:8080/swagger-ui.html
```

È disponibile documentazione API interattiva per i test.

---

### Testing

Esegui la suite di test:

```bash
mvn test
```

I test cases coprono:
- Variabili semplici
- Operazioni AND
- Operazioni XOR
- Operazioni NOT
- Espressioni complesse annidate
- Casi limite (stessa variabile XOR, risultati vuoti)

---

### Struttura del Progetto

```
src/main/java/com/parser/logicexpander/
├── LogicExpanderApplication.java    # Applicazione Spring Boot principale
├── controller/
│   └── LogicController.java         # Endpoint API REST (expand & verify)
├── model/
│   ├── ExpandRequest.java           # DTO Richiesta per expand
│   ├── ExpandResponse.java          # DTO Risposta per expand
│   ├── VerifyRequest.java           # DTO Richiesta per verify
│   └── VerifyResponse.java          # DTO Risposta per verify
└── service/
    ├── LogicService.java            # Livello di servizio
    └── parser/
        ├── RecursiveDescentParser.java  # Parser principale & costruttore AST
        ├── Tokenizer.java               # Tokenizer con validazione
        ├── Token.java                   # Rappresentazione token
        ├── TokenType.java               # Enum tipi token
        ├── Solution.java                # Operazioni sugli insiemi
        ├── ASTNode.java                 # Interfaccia AST per verifica
        ├── VariableNode.java            # Nodo AST variabile
        ├── AndNode.java                 # Nodo AST operazione AND
        ├── XorNode.java                 # Nodo AST operazione XOR
        └── NotNode.java                 # Nodo AST operazione NOT
```

---

### Altri Esempi di Espressioni

| Espressione | Descrizione | Risultato |
|-------------|-------------|-----------|
| `{A}` | Variabile singola | `["{A}"]` |
| `{A} AND {B}` | AND semplice | `["{A} and {B}"]` |
| `{A} AND {B} AND {C}` | AND multipli | `["{A} and {B} and {C}"]` |
| `{A} XOR {B}` | XOR semplice | `["{A}", "{B}"]` |
| `{A} XOR {A}` | XOR con stessa variabile (vuoto) | `[]` |
| `NOT {A}` | NOT semplice | `["NOT {A}"]` |
| `{A} XOR {B} XOR {C}` | XOR multipli | `["{A}", "{B}", "{C}"]` |
| `NOT {A} AND {B}` | NOT ha precedenza | `["NOT {A} and {B}"]` |
| `({A} XOR {B}) AND {C}` | Parentesi sovrascrivono | `["{A} and {C}", "{B} and {C}"]` |

---

### Punti Chiave

1. **Tokenizzazione** converte il testo grezzo in token strutturati
2. **Grammatica** definisce le regole per combinare i token
3. **Discesa Ricorsiva** usa funzioni ricorsive per elaborare strutture annidate
4. **Precedenza degli Operatori** determina l'ordine di valutazione
5. **Operazioni sulle Soluzioni** combinano insiemi di valori usando la teoria degli insiemi

Questo pattern è usato ovunque:
- Compilatori di linguaggi di programmazione
- Applicazioni calcolatrici
- Parser di file di configurazione
- Interpreti di linguaggi query

---

## License

This project is open source and available under the MIT License.
