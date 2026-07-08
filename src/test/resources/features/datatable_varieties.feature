Feature: DataTable Varieties
  As a developer learning Cucumber
  I want to see all six DataTable varieties in action
  So that I can choose the right one for each situation

  # ═══════════════════════════════════════════════════════════════════════
  #  DATATABLE VARIETIES SHOWCASE
  #
  #  This feature demonstrates all six ways to consume a DataTable in Java:
  #
  #    1. List<List<String>>          – raw 2-D grid, no header assumed
  #    2. List<Map<String, String>>   – first row is headers (keys)
  #    3. Map<String, String>         – two-column key→value table
  #    4. List<String>                – single-column list of values
  #    5. Map<String, List<String>>   – first column as key, rest as values
  #    6. List<OrderItem>  (POJO)     – @DataTableType transformer per row
  # ═══════════════════════════════════════════════════════════════════════


  # ── Variety 1: Raw Table → List<List<String>> ─────────────────────────
  #
  #  No header row.  Every cell comes through as a plain String.
  #  Use this when you need total control over how you interpret the grid.

  Scenario: Raw table - variety 1 - List of Lists
    Given the inventory contains the following raw data:
      | SKU-001 | Laptop     | Electronics | 999.99 |
      | SKU-002 | Coffee Mug | Kitchen     | 12.50  |
      | SKU-003 | USB Cable  | Electronics | 8.99   |
    Then the raw table should have 3 rows and 4 columns
    And the first cell should be "SKU-001"
    And the last cell should be "8.99"


  # ── Variety 2: List of Maps → List<Map<String, String>> ───────────────
  #
  #  The FIRST row is treated as column headers (map keys).
  #  Every subsequent row becomes a Map<String, String>.
  #  This is the most readable variety for domain objects.

  Scenario: List of maps - variety 2 - header row becomes keys
    When I register the following employees:
      | name          | department  | salary |
      | Alice Johnson | Engineering | 95000  |
      | Bob Smith     | Marketing   | 72000  |
      | Carol White   | Engineering | 88000  |
    Then 3 employees should be registered
    And employee "Alice Johnson" should be in department "Engineering"
    And employee "Bob Smith" should earn "72000"


  # ── Variety 3: Single Map → Map<String, String> ───────────────────────
  #
  #  Exactly TWO columns: left column = key, right column = value.
  #  Perfect for configuring a single entity with many named fields.
  #  There is NO header row — every row is a key-value pair.

  Scenario: Single map - variety 3 - two-column key-value table
    Given a product is configured with:
      | name        | Ultra Monitor |
      | category    | Electronics   |
      | price       | 549.99        |
      | inStock     | true          |
      | releaseYear | 2024          |
    Then the product name should be "Ultra Monitor"
    And the product category should be "Electronics"
    And the product price should be "549.99"


  # ── Variety 4: List of Strings → List<String> ─────────────────────────
  #
  #  Exactly ONE column.  Each row becomes a single String in the list.
  #  Use this for simple enumerations: roles, tags, allowed values, etc.

  Scenario: List of strings - variety 4 - single-column table
    Given the system supports the following roles:
      | Admin     |
      | Moderator |
      | User      |
      | Guest     |
    Then there should be 4 supported roles
    And the role list should contain "Admin"
    And the role list should contain "Guest"


  # ── Variety 5: Map of Lists → Map<String, List<String>> ───────────────
  #
  #  The FIRST column is the key; the remaining columns are the list of
  #  values for that key.  Empty cells are ignored.
  #  There is NO header row — this is a ragged table.
  #
  #  Cucumber has no built-in converter for this shape, so the step
  #  receives a raw DataTable and builds the map manually.

  Scenario: Map of lists - variety 5 - first column as key
    Given the following permission matrix:
      | Admin     | read | write | delete | manage |
      | Moderator | read | write |        |        |
      | User      | read |       |        |        |
    Then the role "Admin" should have 4 permissions
    And the role "Moderator" should have 2 permissions
    And the role "User" should have 1 permissions


  # ── Variety 6: POJO mapping → List<OrderItem> ─────────────────────────
  #
  #  Cucumber calls a method annotated @DataTableType to convert each
  #  header-keyed Map<String,String> row into a strongly-typed Java object.
  #  The step method then receives a fully-typed List<OrderItem> — no
  #  manual parsing needed inside the step itself.

  Scenario: POJO mapping - variety 6 - @DataTableType transformer
    Given the following orders are placed:
      | product   | quantity | unitPrice | express |
      | Keyboard  | 2        | 79.99     | false   |
      | Monitor   | 1        | 349.99    | true    |
      | Mouse Pad | 3        | 15.00     | false   |
    Then the total order value should be 554.97
    And 1 order should be flagged for express delivery
    And the order for "Keyboard" should have quantity 2

