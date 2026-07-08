package org.example.stepdefs;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.DataTableType;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.*;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Step definitions that demonstrate all six DataTable varieties in Cucumber.
 *
 * <table border="1">
 *   <caption>DataTable variety summary</caption>
 *   <tr><th>#</th><th>Java Type</th><th>Table Shape</th></tr>
 *   <tr><td>1</td><td>{@code List<List<String>>}</td><td>Any shape, no header</td></tr>
 *   <tr><td>2</td><td>{@code List<Map<String,String>>}</td><td>Header row + data rows</td></tr>
 *   <tr><td>3</td><td>{@code Map<String,String>}</td><td>Two-column key→value</td></tr>
 *   <tr><td>4</td><td>{@code List<String>}</td><td>Single column</td></tr>
 *   <tr><td>5</td><td>{@code Map<String,List<String>>}</td><td>First col = key, rest = values</td></tr>
 *   <tr><td>6</td><td>{@code List<OrderItem>}</td><td>Header row + data rows (POJO)</td></tr>
 * </table>
 */
public class DataTableSteps {

    // ── Per-scenario state ────────────────────────────────────────────────

    // Variety 1
    private List<List<String>> rawTable;

    // Variety 2
    private List<Map<String, String>> employees;

    // Variety 3
    private Map<String, String> productConfig;

    // Variety 4
    private List<String> roles;

    // Variety 5
    private Map<String, List<String>> permissionMatrix;

    // Variety 6
    private List<OrderItem> orders;

    // ─────────────────────────────────────────────────────────────────────
    // @DataTableType  —  Variety 6: POJO transformer
    //
    // Cucumber calls this once per data row (as a Map<String,String> keyed
    // by the header row) and uses the returned object to build the List<OrderItem>
    // that is injected into the step method.
    // ─────────────────────────────────────────────────────────────────────

    /**
     * Registers a {@link DataTableType} that converts a header-keyed row map
     * into an {@link OrderItem}.  Cucumber discovers this automatically because
     * it lives on the glue path.
     */
    @DataTableType
    public OrderItem orderItem(Map<String, String> entry) {
        return new OrderItem(
            entry.get("product"),
            Integer.parseInt(entry.get("quantity")),
            Double.parseDouble(entry.get("unitPrice")),
            Boolean.parseBoolean(entry.get("express"))
        );
    }

    // ═════════════════════════════════════════════════════════════════════
    //  VARIETY 1 — Raw Table  →  List<List<String>>
    // ═════════════════════════════════════════════════════════════════════

    /**
     * Cucumber converts the DataTable to {@code List<List<String>>} automatically.
     * No header is assumed — every row (including the first) is plain data.
     */
    @Given("the inventory contains the following raw data:")
    public void theInventoryContainsTheFollowingRawData(List<List<String>> table) {
        this.rawTable = table;
        System.out.println("── Variety 1: List<List<String>> ──");
        table.forEach(row -> System.out.println("  row → " + row));
    }

    @Then("the raw table should have {int} rows and {int} columns")
    public void theRawTableShouldHaveRowsAndColumns(int expectedRows, int expectedCols) {
        assertEquals(expectedRows, rawTable.size(),
            "Row count mismatch");
        rawTable.forEach(row ->
            assertEquals(expectedCols, row.size(),
                "Column count mismatch in row: " + row));
        System.out.printf("✓ Table shape verified: %d rows × %d columns%n", expectedRows, expectedCols);
    }

    @And("the first cell should be {string}")
    public void theFirstCellShouldBe(String expected) {
        assertEquals(expected, rawTable.get(0).get(0));
        System.out.println("✓ First cell: " + expected);
    }

    @And("the last cell should be {string}")
    public void theLastCellShouldBe(String expected) {
        List<String> lastRow = rawTable.get(rawTable.size() - 1);
        assertEquals(expected, lastRow.get(lastRow.size() - 1));
        System.out.println("✓ Last cell: " + expected);
    }

    // ═════════════════════════════════════════════════════════════════════
    //  VARIETY 2 — List of Maps  →  List<Map<String, String>>
    // ═════════════════════════════════════════════════════════════════════

    /**
     * Cucumber uses the first row as map keys and each subsequent row as a
     * {@code Map<String,String>} entry.  The result is a typed list of maps.
     */
    @When("I register the following employees:")
    public void iRegisterTheFollowingEmployees(List<Map<String, String>> employeeTable) {
        this.employees = employeeTable;
        System.out.println("── Variety 2: List<Map<String,String>> ──");
        employeeTable.forEach(emp -> System.out.println("  employee → " + emp));
    }

    @Then("{int} employees should be registered")
    public void employeesShouldBeRegistered(int expected) {
        assertEquals(expected, employees.size());
        System.out.printf("✓ %d employees registered%n", expected);
    }

    @And("employee {string} should be in department {string}")
    public void employeeShouldBeInDepartment(String name, String dept) {
        Optional<Map<String, String>> emp = employees.stream()
            .filter(e -> name.equals(e.get("name")))
            .findFirst();
        assertTrue(emp.isPresent(), "Employee not found: " + name);
        assertEquals(dept, emp.get().get("department"));
        System.out.printf("✓ %s is in %s%n", name, dept);
    }

    @And("employee {string} should earn {string}")
    public void employeeShouldEarn(String name, String salary) {
        Optional<Map<String, String>> emp = employees.stream()
            .filter(e -> name.equals(e.get("name")))
            .findFirst();
        assertTrue(emp.isPresent(), "Employee not found: " + name);
        assertEquals(salary, emp.get().get("salary"));
        System.out.printf("✓ %s earns %s%n", name, salary);
    }

    // ═════════════════════════════════════════════════════════════════════
    //  VARIETY 3 — Single Map  →  Map<String, String>
    // ═════════════════════════════════════════════════════════════════════

    /**
     * A two-column table is automatically converted to a {@code Map<String,String>}.
     * Left column = key, right column = value.  There is NO header row here —
     * every row is a key-value pair.
     */
    @Given("a product is configured with:")
    public void aProductIsConfiguredWith(Map<String, String> config) {
        this.productConfig = config;
        System.out.println("── Variety 3: Map<String,String> ──");
        config.forEach((k, v) -> System.out.printf("  %s = %s%n", k, v));
    }

    @Then("the product name should be {string}")
    public void theProductNameShouldBe(String expected) {
        assertEquals(expected, productConfig.get("name"));
        System.out.println("✓ Product name: " + expected);
    }

    @And("the product category should be {string}")
    public void theProductCategoryShouldBe(String expected) {
        assertEquals(expected, productConfig.get("category"));
        System.out.println("✓ Category: " + expected);
    }

    @And("the product price should be {string}")
    public void theProductPriceShouldBe(String expected) {
        assertEquals(expected, productConfig.get("price"));
        System.out.println("✓ Price: " + expected);
    }

    // ═════════════════════════════════════════════════════════════════════
    //  VARIETY 4 — List of Strings  →  List<String>
    // ═════════════════════════════════════════════════════════════════════

    /**
     * A single-column table is automatically converted to a {@code List<String>}.
     * Each row value becomes one element in the list.
     */
    @Given("the system supports the following roles:")
    public void theSystemSupportsTheFollowingRoles(List<String> roleList) {
        this.roles = roleList;
        System.out.println("── Variety 4: List<String> ──");
        roleList.forEach(r -> System.out.println("  role → " + r));
    }

    @Then("there should be {int} supported roles")
    public void thereShouldBeSupportedRoles(int expected) {
        assertEquals(expected, roles.size());
        System.out.printf("✓ %d roles verified%n", expected);
    }

    @And("the role list should contain {string}")
    public void theRoleListShouldContain(String role) {
        assertTrue(roles.contains(role), "Role not found: " + role);
        System.out.println("✓ Role present: " + role);
    }

    // ═════════════════════════════════════════════════════════════════════
    //  VARIETY 5 — Map of Lists  →  Map<String, List<String>>
    // ═════════════════════════════════════════════════════════════════════

    /**
     * Cucumber has no built-in converter for {@code Map<String, List<String>>},
     * so the step receives a raw {@link DataTable} and builds the structure manually.
     *
     * <p>Strategy: treat the first column as the key and the remaining columns as
     * the list of values, skipping any blank/empty cells (ragged table).
     */
    @Given("the following permission matrix:")
    public void theFollowingPermissionMatrix(DataTable dataTable) {
        this.permissionMatrix = new LinkedHashMap<>();

        // asLists() gives every cell as a String (no header consumed)
        List<List<String>> rows = dataTable.asLists(String.class);

        System.out.println("── Variety 5: Map<String, List<String>> (manual) ──");
        for (List<String> row : rows) {
            String role        = row.get(0);
            List<String> perms = row.subList(1, row.size())
                                    .stream()
                                    .filter(cell -> cell != null && !cell.isBlank())
                                    .collect(Collectors.toList());
            permissionMatrix.put(role, perms);
            System.out.printf("  %s → %s%n", role, perms);
        }
    }

    @Then("the role {string} should have {int} permissions")
    public void theRoleShouldHavePermissions(String role, int expected) {
        List<String> perms = permissionMatrix.get(role);
        assertNotNull(perms, "Role not found in matrix: " + role);
        assertEquals(expected, perms.size(),
            "Permission count mismatch for role " + role + ": " + perms);
        System.out.printf("✓ %s has %d permissions: %s%n", role, expected, perms);
    }

    // ═════════════════════════════════════════════════════════════════════
    //  VARIETY 6 — POJO mapping  →  List<OrderItem>
    // ═════════════════════════════════════════════════════════════════════

    /**
     * Because a {@link DataTableType} transformer is registered above,
     * Cucumber automatically converts each data row into an {@link OrderItem}.
     * The step method receives a fully-typed {@code List<OrderItem>} —
     * no parsing is needed here.
     */
    @Given("the following orders are placed:")
    public void theFollowingOrdersArePlaced(List<OrderItem> orderList) {
        this.orders = orderList;
        System.out.println("── Variety 6: List<OrderItem> via @DataTableType ──");
        orders.forEach(o -> System.out.println("  " + o));
    }

    @Then("the total order value should be {double}")
    public void theTotalOrderValueShouldBe(double expected) {
        double total = orders.stream()
            .mapToDouble(o -> o.quantity() * o.unitPrice())
            .sum();
        assertEquals(expected, total, 0.001,
            "Total order value mismatch");
        System.out.printf("✓ Total order value: %.2f%n", total);
    }

    @And("{int} order should be flagged for express delivery")
    public void ordersShouldBeFlaggedForExpressDelivery(int expected) {
        long count = orders.stream().filter(OrderItem::express).count();
        assertEquals(expected, count,
            "Express order count mismatch");
        System.out.printf("✓ %d express order(s) verified%n", expected);
    }

    @And("the order for {string} should have quantity {int}")
    public void theOrderForShouldHaveQuantity(String product, int expectedQty) {
        Optional<OrderItem> item = orders.stream()
            .filter(o -> product.equals(o.product()))
            .findFirst();
        assertTrue(item.isPresent(), "Order not found for product: " + product);
        assertEquals(expectedQty, item.get().quantity());
        System.out.printf("✓ Order for '%s' has quantity %d%n", product, expectedQty);
    }

    // ─────────────────────────────────────────────────────────────────────
    //  POJO used by Variety 6
    // ─────────────────────────────────────────────────────────────────────

    /**
     * Simple value object representing one line in an order.
     * Uses a Java 16+ record for brevity; a regular class would work just as well.
     */
    public record OrderItem(
        String  product,
        int     quantity,
        double  unitPrice,
        boolean express
    ) {
        @Override
        public String toString() {
            return String.format("OrderItem{product='%s', qty=%d, unitPrice=%.2f, express=%s}",
                product, quantity, unitPrice, express);
        }
    }
}

