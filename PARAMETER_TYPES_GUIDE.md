# Cucumber Parameter Types Guide

> **Project:** cucumber-java-suiteV2  
> **Cucumber version:** 7.14.0  
> **Java version:** 17

---

## Table of Contents

1. [What is a Parameter Type?](#1-what-is-a-parameter-type)
2. [Built-in Parameter Types](#2-built-in-parameter-types)
3. [Custom Parameter Types with @ParameterType](#3-custom-parameter-types-with-parametertype)
4. [Does @ParameterType always require a regex?](#4-does-parametertype-always-require-a-regex)
5. [Regex Styles – from strict to permissive](#5-regex-styles--from-strict-to-permissive)
6. [The `name` attribute – controlling the placeholder](#6-the-name-attribute--controlling-the-placeholder)
7. [Project Examples](#7-project-examples)
8. [Alternatives to @ParameterType](#8-alternatives-to-parametertype)
9. [Comparison: When to use what](#9-comparison-when-to-use-what)
10. [Tips and Best Practices](#10-tips-and-best-practices)

---

## 1. What is a Parameter Type?

A **Parameter Type** is a named, reusable transformer that converts a piece
of plain text from a `.feature` file into a strongly-typed Java object before
the step method is called.

Without a custom Parameter Type, every step that receives a value must parse
raw strings itself:

```java
// ❌ Without Parameter Type — repetitive parsing everywhere
@When("the product priority is set to {string}")
public void setPriority(String value) {
    Priority priority = Priority.valueOf(value.toUpperCase()); // manual conversion
    // …
}
```

With a custom Parameter Type, Cucumber performs the conversion once,
centrally, and every step receives the correct type automatically:

```java
// ✅ With Parameter Type — clean and type-safe
@When("the product priority is set to {priority}")
public void setPriority(Priority priority) {   // already a Priority!
    // …
}
```

---

### How it works — step by step

```
Feature file text:
  "When the product priority is set to high"
         │
         ▼
Cucumber Expressions parser sees {priority}
         │
         ▼
Looks up ParameterType named "priority"
  → regex = "low|medium|high|critical"
  → matches "high" ✓
         │
         ▼
Calls the @ParameterType method:
  Priority priority("high") → Priority.HIGH
         │
         ▼
Injects Priority.HIGH into the step method
```

---

## 2. Built-in Parameter Types

Cucumber provides several types out of the box — no code required.

| Placeholder     | Java type        | Example in feature file |
|-----------------|------------------|-------------------------|
| `{int}`         | `Integer`        | `42`                    |
| `{long}`        | `Long`           | `123456789`             |
| `{float}`       | `Float`          | `3.14`                  |
| `{double}`      | `Double`         | `3.14159`               |
| `{byte}`        | `Byte`           | `127`                   |
| `{short}`       | `Short`          | `32767`                 |
| `{biginteger}`  | `BigInteger`     | `99999999999999`        |
| `{bigdecimal}`  | `BigDecimal`     | `1234.5678`             |
| `{string}`      | `String`         | `"hello world"`         |
| `{word}`        | `String`         | `hello` (no spaces)     |
| `{}`            | `String`         | anything (anonymous)    |

> **Note:** `{string}` matches text surrounded by **single or double quotes**
> and automatically removes the quotes. `{word}` matches a sequence of
> non-whitespace characters. `{}` matches any text including spaces.

---

## 3. Custom Parameter Types with @ParameterType

Define a public method in any class inside the glue package and annotate it
with `@ParameterType`.

### Minimum example

```java
import io.cucumber.java.ParameterType;

public class MyParameterTypes {

    @ParameterType("admin|editor|viewer")     // ← the regex
    public Role role(String value) {           // ← method name = parameter type name
        return Role.valueOf(value.toUpperCase());
    }
}
```

```gherkin
Given the user has the role admin
# Cucumber matches "admin" with the regex, then calls role("admin") → Role.ADMIN
```

```java
@Given("the user has the role {role}")
public void userHasRole(Role role) {   // strongly typed
    // …
}
```

### Anatomy of @ParameterType

```java
@ParameterType(
    value               = "low|medium|high|critical",  // (required) the regex
    name                = "priority",                  // (optional) overrides method name
    preferForRegexpMatch = false,                      // (optional) hint for ambiguous patterns
    useForSnippets       = true                        // (optional) appear in generated snippets
)
public Priority priority(String value) {
    return Priority.valueOf(value.toUpperCase());
}
```

| Attribute              | Required | Default          | Purpose |
|------------------------|----------|------------------|---------|
| `value`                | ✅ Yes   | —                | The regex that matches text in the feature file |
| `name`                 | ❌ No    | Method name      | The placeholder name used in step expressions |
| `preferForRegexpMatch` | ❌ No    | `false`          | Prefer this type over others when multiple match |
| `useForSnippets`       | ❌ No    | `true`           | Include in generated step snippets |

---

## 4. Does @ParameterType always require a regex?

**Yes — `@ParameterType` in Cucumber Java always uses a regular expression**
as its `value` attribute. There is no way to define a Parameter Type
without one.

However, the regex does **not** have to be complex or restrictive.
You have full control over its strictness:

```java
// Strict:  only these four words are accepted
@ParameterType("low|medium|high|critical")
public Priority priority(String v) { … }

// Pattern: any ISO-8601 date
@ParameterType("\\d{4}-\\d{2}-\\d{2}")
public LocalDate isoDate(String v) { … }

// Permissive: any text at all — validation happens in the method body
@ParameterType(".*")
public ProductNote note(String v) { … }
```

### What if I don't want to write a regex?

You have several "no custom regex" alternatives:

| Approach | How | Trade-off |
|---|---|---|
| Use `{string}` | Surround value with quotes in feature | Requires quotes; no type conversion |
| Use `{word}` | One word, no spaces | Only for single words |
| Use `{}` | Anonymous, matches anything | Ambiguous; use as last resort |
| Use `{int}` / `{double}` | For numeric values | Built-in only |
| Use `@DataTableType` | For multi-column data | Different data shape (table) |

---

## 5. Regex Styles – from strict to permissive

### Style 1 — Strict alternation (enum-like)

Best for a **finite, known set of values**.

```java
@ParameterType("low|medium|high|critical")
public Priority priority(String value) {
    return Priority.valueOf(value.toUpperCase());
}
```

```gherkin
When the product priority is set to high     # ✅ matches
When the product priority is set to urgent   # ❌ rejected at load time
```

---

### Style 2 — Structured format (date, ID, code)

Best for values that follow a **predictable pattern**.

```java
@ParameterType("\\d{4}-\\d{2}-\\d{2}")
public LocalDate isoDate(String value) {
    return LocalDate.parse(value);
}
```

```gherkin
When the release date is set to 2025-06-15   # ✅ matches
When the release date is set to June 15      # ❌ rejected at load time
```

---

### Style 3 — Multi-format (value objects)

Best when a domain value can be expressed in **several notations**.

```java
@ParameterType(
    value = "\\$[0-9]+(?:\\.[0-9]{1,2})?|[0-9]+(?:\\.[0-9]{1,2})?\\s?(?:USD|EUR|GBP)",
    name  = "money"
)
public Money parseMoney(String value) {
    return Money.parse(value);
}
```

```gherkin
When the price is set to $49.99      # ✅ matches (dollar notation)
When the price is set to 49.99 USD   # ✅ matches (ISO notation)
When the price is set to 34.00 EUR   # ✅ matches (EUR)
When the price is set to fifty bucks # ❌ rejected at load time
```

---

### Style 4 — Permissive (free-form text)

Use only when validation happens elsewhere (e.g. in the step body).

```java
@ParameterType(value = ".*", name = "productNote")
public String productNote(String value) {
    if (value.length() > 500) throw new IllegalArgumentException("Note too long");
    return value.trim();
}
```

```gherkin
Given a product note Any text including $pecial chars & spaces!  # ✅ always matches
```

> ⚠️ **Warning:** `.*` can cause ambiguity if two parameter types both use it.
> Cucumber will throw an `AmbiguousStepDefinitionsException`.

---

## 6. The `name` attribute – controlling the placeholder

By default the **method name** becomes the parameter type name (and the
placeholder in step expressions). Use the `name` attribute to override it.

```java
// Method name is "parseMoney" but we want to write {money} in steps
@ParameterType(value = "\\$[0-9]+…", name = "money")
public Money parseMoney(String value) { … }
```

This is useful when:
- The natural method name would be misleading (`parseMoney` vs `money`)
- The method name clashes with a Java keyword (`int`, `float`, `long` …)
- You want a hyphenated name like `iso-date` (not a valid Java identifier)

---

## 7. Project Examples

All Parameter Types for this project are defined in
[`ProductParameterTypes.java`](src/test/java/org/example/stepdefs/ProductParameterTypes.java)
and demonstrated in
[`product_management.feature`](src/test/resources/features/product_management.feature).

### {priority} — enum type

```java
// Definition
@ParameterType("low|medium|high|critical")
public Priority priority(String value) {
    return Priority.valueOf(value.toUpperCase());
}
```

```gherkin
# Usage in feature file (no quotes needed)
When the product priority is set to high
Then the product priority should be critical
And the product is urgent: true
```

```java
// Consumed in step definition
@When("the product priority is set to {priority}")
public void setPriority(Priority priority) {
    // priority is already Priority.HIGH — no parsing required
}
```

---

### {money} — complex value object

```java
// Definition  (explicit name overrides method name)
@ParameterType(
    value = "\\$[0-9]+(?:\\.[0-9]{1,2})?|[0-9]+(?:\\.[0-9]{1,2})?\\s?(?:USD|EUR|GBP)",
    name  = "money"
)
public Money parseMoney(String value) {
    return Money.parse(value);
}
```

```gherkin
# Usage in feature file
When the price is set to $49.99
Then the product price should be $49.99
```

```java
// Consumed in step definition
@When("the price is set to {money}")
public void setPrice(Money price) {
    // price is Money(49.99, "USD") — fully parsed
    System.out.println(price.isAffordable()); // business logic available immediately
}
```

---

### {isoDate} — date type

```java
// Definition  (method name "isoDate" becomes {isoDate})
@ParameterType("\\d{4}-\\d{2}-\\d{2}")
public LocalDate isoDate(String value) {
    return LocalDate.parse(value);
}
```

```gherkin
# Usage in feature file
When the release date is set to 2025-06-15
Then the release year should be 2025
```

```java
// Consumed in step definition
@When("the release date is set to {isoDate}")
public void setReleaseDate(LocalDate date) {
    // date is LocalDate.of(2025, 6, 15) — ready to use
}
```

---

### {flag} — boolean type

```java
// Definition  (method name "flag" becomes {flag})
@ParameterType("true|false")
public Boolean flag(String value) {
    return Boolean.parseBoolean(value);
}
```

```gherkin
# Especially useful in Scenario Outline Examples tables
Scenario Outline: Products with various priority levels
  When the product priority is set to <priority>
  Then the product is urgent: <urgent>

  Examples:
    | priority | urgent |
    | low      | false  |
    | critical | true   |
```

```java
// Consumed in step definition
@Then("the product is urgent: {flag}")
public void isUrgent(Boolean expected) {
    assertEquals(expected, priority.isUrgent());
}
```

---

## 8. Alternatives to @ParameterType

`@ParameterType` handles **inline step parameters** (single values on a
line).  For other data shapes Cucumber provides dedicated annotations:

### @DataTableType — for tabular data

```java
import io.cucumber.java.DataTableType;

// Transforms each row in a DataTable into a Product object
@DataTableType
public Product productEntry(Map<String, String> row) {
    return new Product(
        row.get("name"),
        Priority.valueOf(row.get("priority").toUpperCase()),
        Money.parse(row.get("price"))
    );
}
```

```gherkin
When I add the following products:
  | name         | priority | price   |
  | Gaming Mouse | high     | $49.99  |
  | Keyboard     | medium   | $29.99  |
```

```java
@When("I add the following products:")
public void addProducts(List<Product> products) {
    // Each row is already a Product object
}
```

---

### @DocStringType — for multi-line text blocks

```java
import io.cucumber.java.DocStringType;

@DocStringType
public ProductSpec productSpec(String docString) {
    // parse JSON, YAML, or plain text block
    return ProductSpec.fromJson(docString);
}
```

```gherkin
Given the product specification:
  """json
  {
    "name": "Pro Laptop",
    "price": 1299.99,
    "priority": "high"
  }
  """
```

---

## 9. Comparison: When to use what

| Situation | Best choice |
|---|---|
| Single inline value (enum, date, money) | `@ParameterType` |
| Quoted string needing no conversion | Built-in `{string}` |
| Integer or decimal number | Built-in `{int}` / `{double}` |
| Any single word | Built-in `{word}` |
| Multiple columns of structured data | `@DataTableType` |
| Multi-line text / JSON / YAML block | `@DocStringType` |
| Value that is always quoted in feature files | Built-in `{string}` + convert inside step |

---

## 10. Tips and Best Practices

### ✅ DO

- **Centralise** all Parameter Types in one file (e.g. `ProductParameterTypes.java`)
  so they are easy to discover.
- **Name them after their type**, not their conversion logic
  (`priority` ✅, `convertStringToPriority` ❌).
- **Use strict regexes** to get early failure — if an invalid value is in a
  feature file, Cucumber fails at load time, not at runtime.
- **Add Javadoc** explaining the supported formats and a feature-file example.
- **Use `name =`** when the method name would be misleading or clash with a
  Java reserved word.

### ❌ DON'T

- Don't define two Parameter Types with overlapping regexes — you will get
  `AmbiguousStepDefinitionsException`.
- Don't throw unchecked exceptions inside a Parameter Type method without
  a helpful message — the error will point to the regex match, not the
  root cause.
- Don't use `.*` as a regex unless you truly need free-form text; it makes
  step expressions ambiguous.
- Don't put business logic in a Parameter Type — keep it to *type conversion*
  only. Business rules belong in the step or domain object.

---

## Quick Reference Card

```
┌─────────────────────────────────────────────────────────────────────────┐
│                     PARAMETER TYPE QUICK REFERENCE                      │
├─────────────────┬───────────────────────────────────────────────────────┤
│ Annotation      │ @ParameterType(value = "<regex>", name = "<optional>") │
├─────────────────┼───────────────────────────────────────────────────────┤
│ Is regex req'd? │ YES — always. But it can range from strict to ".*"     │
├─────────────────┼───────────────────────────────────────────────────────┤
│ Placeholder     │ {methodName}  or  {name-attribute}                     │
├─────────────────┼───────────────────────────────────────────────────────┤
│ Built-in types  │ {int} {long} {float} {double} {string} {word} {}      │
├─────────────────┼───────────────────────────────────────────────────────┤
│ Table data      │ @DataTableType  (row/column/cell → object)             │
├─────────────────┼───────────────────────────────────────────────────────┤
│ DocString data  │ @DocStringType  (text block → object)                  │
└─────────────────┴───────────────────────────────────────────────────────┘
```

---

*See also: [CUCUMBER_PROPERTIES_GUIDE.md](CUCUMBER_PROPERTIES_GUIDE.md)*

