# Cucumber DataTable Varieties Guide

A **DataTable** lets you pass structured tabular data into a Cucumber step.  
Cucumber can convert the raw table into several Java types automatically, or you can work with the raw `DataTable` object for full control.

This guide covers every variety demonstrated in `datatable_varieties.feature`.

---

## Quick Reference

| # | Java Type | Table Shape | Cucumber Converts Automatically? |
|---|-----------|-------------|----------------------------------|
| 1 | `List<List<String>>` | Any shape, no header | ✅ Yes |
| 2 | `List<Map<String, String>>` | First row = headers | ✅ Yes |
| 3 | `Map<String, String>` | Two columns, no header | ✅ Yes |
| 4 | `List<String>` | Single column | ✅ Yes |
| 5 | `Map<String, List<String>>` | First col = key, rest = values | ❌ Manual (raw `DataTable`) |
| 6 | `List<MyPojo>` | First row = headers | ✅ Yes — with `@DataTableType` |

---

## Variety 1 — Raw Table: `List<List<String>>`

### When to use it
You need total control over interpreting the grid.  
No header row is assumed — every row, including the first, is plain data.

### Gherkin
```gherkin
Given the inventory contains the following raw data:
  | SKU-001 | Laptop     | Electronics | 999.99 |
  | SKU-002 | Coffee Mug | Kitchen     | 12.50  |
  | SKU-003 | USB Cable  | Electronics | 8.99   |
```

### Java Step
```java
@Given("the inventory contains the following raw data:")
public void theInventoryContainsTheFollowingRawData(List<List<String>> table) {
    // table.get(0) → ["SKU-001", "Laptop", "Electronics", "999.99"]
    // table.get(1) → ["SKU-002", "Coffee Mug", "Kitchen", "12.50"]
}
```

### How Cucumber processes it
Cucumber calls `DataTable.asLists(String.class)` internally and passes the result directly. Every cell is a `String`. The outer list represents rows; the inner list represents cells within that row.

### Key points
- The simplest and most flexible form.
- No header is consumed — if your first row contains headers, they appear as the first `List<String>` element.
- Useful when each row has a different meaning (e.g., row 0 is metadata, rows 1-N are data).

---

## Variety 2 — List of Maps: `List<Map<String, String>>`

### When to use it
You have multiple entities (rows) with named fields. This is the most readable and common variety for domain objects.

### Gherkin
```gherkin
When I register the following employees:
  | name          | department  | salary |
  | Alice Johnson | Engineering | 95000  |
  | Bob Smith     | Marketing   | 72000  |
  | Carol White   | Engineering | 88000  |
```

### Java Step
```java
@When("I register the following employees:")
public void iRegisterTheFollowingEmployees(List<Map<String, String>> employees) {
    for (Map<String, String> emp : employees) {
        String name   = emp.get("name");       // "Alice Johnson"
        String dept   = emp.get("department"); // "Engineering"
        String salary = emp.get("salary");     // "95000"
    }
}
```

### How Cucumber processes it
Cucumber calls `DataTable.asMaps()`. The **first row becomes the key set** for every map. Each subsequent row becomes one `Map<String, String>` entry in the list.

### Key points
- The header row is **consumed** — it does not appear as a data row.
- All values are `String`; you must parse numerics/booleans yourself.
- Column order in the table does not matter — you access by key name.
- The most expressive choice when each row represents an object with clear field names.

---

## Variety 3 — Single Map: `Map<String, String>`

### When to use it
You are configuring a **single entity** with many named properties. A vertical key-value layout reads naturally in Gherkin.

### Gherkin
```gherkin
Given a product is configured with:
  | name        | Ultra Monitor |
  | category    | Electronics   |
  | price       | 549.99        |
  | inStock     | true          |
  | releaseYear | 2024          |
```

### Java Step
```java
@Given("a product is configured with:")
public void aProductIsConfiguredWith(Map<String, String> config) {
    String name  = config.get("name");     // "Ultra Monitor"
    String price = config.get("price");    // "549.99"
    boolean inStock = Boolean.parseBoolean(config.get("inStock")); // true
}
```

### How Cucumber processes it
Cucumber calls `DataTable.asMap(String.class, String.class)`. The table **must have exactly two columns**. The left column becomes the key and the right column becomes the value.

### Key points
- The table must be **exactly 2 columns wide**.
- There is **no header row** — every row is a key-value pair.
- Contrast with Variety 2: this describes *one* object; Variety 2 describes *many*.
- Perfect for "Given a user with these details:" style steps.

---

## Variety 4 — List of Strings: `List<String>`

### When to use it
You have a simple enumeration of values: tags, roles, allowed values, feature flags, etc.

### Gherkin
```gherkin
Given the system supports the following roles:
  | Admin     |
  | Moderator |
  | User      |
  | Guest     |
```

### Java Step
```java
@Given("the system supports the following roles:")
public void theSystemSupportsTheFollowingRoles(List<String> roles) {
    // roles → ["Admin", "Moderator", "User", "Guest"]
    assertTrue(roles.contains("Admin"));
}
```

### How Cucumber processes it
Cucumber calls `DataTable.asList(String.class)`. The table **must have exactly one column**. Each row becomes one `String` element.

### Key points
- The table must be **exactly 1 column wide**.
- There is **no header row** — every row is a value.
- The simplest possible data input structure; great for seed data and allowed-value lists.

---

## Variety 5 — Map of Lists: `Map<String, List<String>>`

### When to use it
You have a **ragged table** where each row key maps to a variable-length list of values (e.g., a permissions matrix, tag groups, categories with items).

### Gherkin
```gherkin
Given the following permission matrix:
  | Admin     | read | write | delete | manage |
  | Moderator | read | write |        |        |
  | User      | read |       |        |        |
```

### Java Step
```java
@Given("the following permission matrix:")
public void theFollowingPermissionMatrix(DataTable dataTable) {
    Map<String, List<String>> matrix = new LinkedHashMap<>();

    for (List<String> row : dataTable.asLists(String.class)) {
        String role        = row.get(0);
        List<String> perms = row.subList(1, row.size())
                                .stream()
                                .filter(cell -> cell != null && !cell.isBlank())
                                .collect(Collectors.toList());
        matrix.put(role, perms);
    }
    // matrix → { "Admin" → [read, write, delete, manage],
    //             "Moderator" → [read, write],
    //             "User" → [read] }
}
```

### How Cucumber processes it
There is **no built-in converter** for `Map<String, List<String>>`. The step receives a raw `DataTable` object and you build the structure manually using `asLists()`.

### Key points
- Use **empty cells** for "no value" — they come through as `""` and can be filtered with `.filter(s -> !s.isBlank())`.
- The table has **no header row** — the first column is the key by convention.
- Because this is manual processing, you have full flexibility over the interpretation.
- An alternative: use `DataTable.transpose()` if your keys are column headers instead of row-starters.

---

## Variety 6 — POJO Mapping: `List<MyObject>` with `@DataTableType`

### When to use it
You want **strongly-typed Java objects** injected directly into your step — no string parsing inside the step method itself. This is the cleanest approach for complex domain objects.

### Step 1 — Define your POJO
```java
public record OrderItem(
    String  product,
    int     quantity,
    double  unitPrice,
    boolean express
) {}
```

### Step 2 — Register a `@DataTableType` transformer
```java
@DataTableType
public OrderItem orderItem(Map<String, String> entry) {
    return new OrderItem(
        entry.get("product"),
        Integer.parseInt(entry.get("quantity")),
        Double.parseDouble(entry.get("unitPrice")),
        Boolean.parseBoolean(entry.get("express"))
    );
}
```

### Step 3 — Use `List<OrderItem>` in your step
```java
@Given("the following orders are placed:")
public void theFollowingOrdersArePlaced(List<OrderItem> orders) {
    // Each row is already a fully-typed OrderItem — no parsing here!
    double total = orders.stream()
        .mapToDouble(o -> o.quantity() * o.unitPrice())
        .sum();
}
```

### Gherkin
```gherkin
Given the following orders are placed:
  | product   | quantity | unitPrice | express |
  | Keyboard  | 2        | 79.99     | false   |
  | Monitor   | 1        | 349.99    | true    |
  | Mouse Pad | 3        | 15.00     | false   |
```

### How Cucumber processes it
1. Cucumber detects that the step parameter is `List<OrderItem>`.
2. It looks up a registered `@DataTableType` for `OrderItem`.
3. It calls your transformer once per data row, passing a `Map<String, String>` keyed by the header row.
4. The resulting list of `OrderItem` instances is passed to the step method.

### Key points
- The `@DataTableType` method can live in **any class on the glue path** (e.g., the same step-def class, a shared `DataTableTypes` config class, or a Hooks class).
- The transformer receives a **`Map<String, String>`** — you do all type conversion here, keeping step methods clean.
- Works with Java records, plain classes, or Lombok-annotated classes.
- You can register multiple `@DataTableType` methods for different POJOs.
- For a single object (not a list), declare the step parameter as `OrderItem` directly.

---

## Comparison: When to pick which variety

| Situation | Best Choice |
|-----------|-------------|
| Free-form grid, no fixed schema | Variety 1 — `List<List<String>>` |
| Multiple objects with named fields | Variety 2 — `List<Map<String, String>>` |
| Single object with many properties | Variety 3 — `Map<String, String>` |
| Simple list of values | Variety 4 — `List<String>` |
| Ragged/grouped data | Variety 5 — `Map<String, List<String>>` (manual) |
| Rich domain objects, type-safe | Variety 6 — POJO + `@DataTableType` |

---

## Tips & Gotchas

1. **Empty cells** may be `null` or `""` depending on the Cucumber version and which `asLists` overload you use. Always guard with `cell != null && !cell.isBlank()` to be safe.
2. **Whitespace** around cell values is automatically trimmed by Cucumber.
3. **Variety 2 vs 3**: both use a 2-row-or-more table, but Variety 2 has a header row that becomes map keys, while Variety 3 treats every row as a key-value pair.
4. **`@DataTableType` scope**: the method is registered globally for its return type. If two methods return the same type, Cucumber will throw an ambiguity error.
5. **Scenario Outline tables** (under `Examples:`) are NOT DataTables — they are used for parameterisation, not step-level data injection.
6. **`DataTable.transpose()`** can flip rows and columns before processing — useful when your data is naturally column-oriented.

