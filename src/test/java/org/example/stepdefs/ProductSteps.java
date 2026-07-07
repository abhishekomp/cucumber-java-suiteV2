package org.example.stepdefs;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Step definitions for the Product Catalog feature.
 *
 * <h2>Key demonstration</h2>
 * Each step method receives a <em>strongly-typed Java object</em> rather than
 * a raw {@link String}.  The conversion is handled transparently by the custom
 * Parameter Types defined in {@link ProductParameterTypes} — no parsing code
 * is needed here.
 *
 * <table border="1">
 *   <caption>Custom parameter types in use</caption>
 *   <tr><th>Placeholder</th><th>Java type</th><th>Example text</th></tr>
 *   <tr><td>{@code {priority}}</td><td>{@link Priority}</td><td>{@code high}</td></tr>
 *   <tr><td>{@code {money}}</td><td>{@link Money}</td><td>{@code $49.99}</td></tr>
 *   <tr><td>{@code {isoDate}}</td><td>{@link LocalDate}</td><td>{@code 2025-06-15}</td></tr>
 *   <tr><td>{@code {flag}}</td><td>{@link Boolean}</td><td>{@code true}</td></tr>
 *   <tr><td>{@code {int}}</td><td>{@link Integer} (built-in)</td><td>{@code 2025}</td></tr>
 *   <tr><td>{@code {string}}</td><td>{@link String} (built-in)</td><td>{@code "GM-001"}</td></tr>
 * </table>
 *
 * @see ProductParameterTypes
 */
public class ProductSteps {

    // ── Per-scenario state (Cucumber creates a new instance per scenario) ──

    private final List<String> catalog = new ArrayList<>();
    private String    productId;
    private String    productName;
    private Priority  priority;
    private Money     price;
    private LocalDate releaseDate;

    // ── Background ─────────────────────────────────────────────────────────

    @Given("the product catalog is initialized")
    public void theProductCatalogIsInitialized() {
        catalog.clear();
        System.out.println("✓ Product catalog initialized");
    }

    // ── Given ──────────────────────────────────────────────────────────────

    /**
     * Uses the built-in {@code {string}} type for both parameters.
     * Cucumber strips the surrounding quotes automatically.
     */
    @Given("a new product {string} with id {string}")
    public void aNewProduct(String name, String id) {
        this.productName = name;
        this.productId   = id;
        catalog.add(id);
        System.out.printf("✓ Product created: \"%s\" (id=%s)%n", name, id);
    }

    // ── When ───────────────────────────────────────────────────────────────

    /**
     * Receives a {@link Priority} enum — Cucumber called
     * {@link ProductParameterTypes#priority(String)} before invoking this method.
     */
    @When("the product priority is set to {priority}")
    public void theProductPriorityIsSetTo(Priority priority) {
        this.priority = priority;
        System.out.printf("✓ Priority → %s (urgent=%s)%n", priority, priority.isUrgent());
    }

    /**
     * Receives a {@link Money} value object — Cucumber called
     * {@link ProductParameterTypes#parseMoney(String)} before invoking this method.
     */
    @When("the price is set to {money}")
    public void thePriceIsSetTo(Money price) {
        this.price = price;
        System.out.printf("✓ Price → %s (affordable=%s)%n", price, price.isAffordable());
    }

    /**
     * Receives a {@link LocalDate} — Cucumber called
     * {@link ProductParameterTypes#isoDate(String)} before invoking this method.
     */
    @When("the release date is set to {isoDate}")
    public void theReleaseDateIsSetTo(LocalDate date) {
        this.releaseDate = date;
        System.out.printf("✓ Release date → %s%n", date);
    }

    // ── Then ───────────────────────────────────────────────────────────────

    @Then("the product priority should be {priority}")
    public void theProductPriorityShouldBe(Priority expected) {
        assertEquals(expected, priority,
            "Priority mismatch — expected %s but was %s".formatted(expected, priority));
        System.out.printf("✓ Priority verified: %s%n", priority);
    }

    @Then("the product should be flagged as urgent")
    public void theProductShouldBeFlaggedAsUrgent() {
        assertNotNull(priority, "Priority has not been set");
        assertTrue(priority.isUrgent(),
            "Expected urgent priority but was: " + priority);
        System.out.printf("✓ Urgency confirmed: %s is urgent%n", priority);
    }

    /**
     * Uses the custom {@code {flag}} Parameter Type.
     * Cucumber converted "true"/"false" text → {@link Boolean} before this call.
     */
    @Then("the product is urgent: {flag}")
    public void theProductIsUrgent(Boolean expected) {
        assertNotNull(priority, "Priority has not been set");
        assertEquals(expected, priority.isUrgent(),
            "Urgency mismatch for priority %s: expected urgent=%s".formatted(priority, expected));
        System.out.printf("✓ Urgency flag verified: %s (priority=%s)%n", expected, priority);
    }

    @Then("the product price should be {money}")
    public void theProductPriceShouldBe(Money expected) {
        assertEquals(expected, price,
            "Price mismatch — expected %s but was %s".formatted(expected, price));
        System.out.printf("✓ Price verified: %s%n", price);
    }

    @Then("the product should be classified as affordable")
    public void theProductShouldBeAffordable() {
        assertNotNull(price, "Price has not been set");
        assertTrue(price.isAffordable(),
            "Expected affordable price but was: " + price);
        System.out.printf("✓ Affordable: %s ≤ $100%n", price);
    }

    @Then("the product should not be classified as affordable")
    public void theProductShouldNotBeAffordable() {
        assertNotNull(price, "Price has not been set");
        assertFalse(price.isAffordable(),
            "Expected non-affordable price but was: " + price);
        System.out.printf("✓ Not affordable: %s > $100%n", price);
    }

    @Then("the product release date should be {isoDate}")
    public void theProductReleaseDateShouldBe(LocalDate expected) {
        assertEquals(expected, releaseDate,
            "Release date mismatch — expected %s but was %s".formatted(expected, releaseDate));
        System.out.printf("✓ Release date verified: %s%n", releaseDate);
    }

    /**
     * Uses the built-in {@code {int}} type — no custom code required.
     */
    @Then("the release year should be {int}")
    public void theReleaseYearShouldBe(int expected) {
        assertNotNull(releaseDate, "Release date has not been set");
        assertEquals(expected, releaseDate.getYear(),
            "Year mismatch — expected %d but was %d".formatted(expected, releaseDate.getYear()));
        System.out.printf("✓ Release year verified: %d%n", expected);
    }

    @Then("the release month should be {int}")
    public void theReleaseMonthShouldBe(int expected) {
        assertNotNull(releaseDate, "Release date has not been set");
        assertEquals(expected, releaseDate.getMonthValue(),
            "Month mismatch — expected %d but was %d".formatted(expected, releaseDate.getMonthValue()));
        System.out.printf("✓ Release month verified: %d%n", expected);
    }
}

