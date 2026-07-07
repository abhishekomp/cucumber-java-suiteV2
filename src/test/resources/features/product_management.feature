Feature: Product Catalog Management
  As a product manager
  I want to register products with rich, strongly-typed attributes
  So that the catalog reflects accurate, validated data

  # ═══════════════════════════════════════════════════════════════════════
  #  CUSTOM PARAMETER TYPES SHOWCASE
  #
  #  This feature demonstrates four custom Parameter Types defined in
  #  ProductParameterTypes.java:
  #
  #    {priority}    →  Priority enum  (low | medium | high | critical)
  #    {money}       →  Money object   ($X, $X.XX, X USD, X EUR, X GBP)
  #    {isoDate}     →  LocalDate      (YYYY-MM-DD)
  #    {flag}        →  Boolean        (true | false)
  #
  #  And two built-in types used for comparison:
  #    {string}  →  quoted String  ("text")
  #    {int}     →  Integer        (2025)
  # ═══════════════════════════════════════════════════════════════════════

  Background:
    Given the product catalog is initialized

  # ── {priority} parameter type ──────────────────────────────────────────

  Scenario: Register a product with a high priority
    # "high" is matched by {priority} → Priority.HIGH
    Given a new product "Gaming Mouse" with id "GM-001"
    When the product priority is set to high
    Then the product priority should be high
    And the product should be flagged as urgent

  Scenario Outline: Products with various priority levels
    # The <priority> placeholder is replaced by each row's value.
    # {priority} validates the text against the regex "low|medium|high|critical".
    # {flag}     validates "true" or "false" and converts to Boolean.
    Given a new product "<name>" with id "<id>"
    When the product priority is set to <priority>
    Then the product priority should be <priority>
    And the product is urgent: <urgent>

    Examples:
      | name          | id        | priority | urgent |
      | Basic Widget  | WIDGET-A  | low      | false  |
      | Standard Part | WIDGET-B  | medium   | false  |
      | Pro Component | WIDGET-C  | high     | true   |
      | Critical Part | WIDGET-D  | critical | true   |

  # ── {money} parameter type ─────────────────────────────────────────────

  Scenario: Set a product price using dollar notation
    # "$49.99" is matched by the {money} regex → Money(49.99, USD)
    Given a new product "Wireless Headphones" with id "HP-001"
    When the price is set to $49.99
    Then the product price should be $49.99
    And the product should be classified as affordable

  Scenario: Set an expensive product price
    # "$2499.99" → Money(2499.99, USD); affordability check returns false
    Given a new product "Pro Workstation" with id "WS-001"
    When the price is set to $2499.99
    Then the product price should be $2499.99
    And the product should not be classified as affordable

  # ── {isoDate} parameter type ───────────────────────────────────────────

  Scenario: Schedule a product release date
    # "2025-06-15" is matched by {isoDate} → LocalDate.of(2025, 6, 15)
    # {int} is a Cucumber built-in type — no custom code required
    Given a new product "Next-Gen Console" with id "NGC-001"
    When the release date is set to 2025-06-15
    Then the product release date should be 2025-06-15
    And the release year should be 2025
    And the release month should be 6

  # ── All custom parameter types combined ────────────────────────────────

  @smoke
  Scenario: Full product registration with all custom parameter types
    # Combines {priority}, {money}, and {isoDate} in a single scenario.
    # Each step receives a strongly-typed object — no parsing inside steps.
    Given a new product "Premium Laptop" with id "PL-001"
    When the product priority is set to critical
    And the price is set to $1299.99
    And the release date is set to 2025-09-01
    Then the product priority should be critical
    And the product price should be $1299.99
    And the product release date should be 2025-09-01
    And the product should be flagged as urgent

