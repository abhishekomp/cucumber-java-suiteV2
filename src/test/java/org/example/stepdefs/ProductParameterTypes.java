package org.example.stepdefs;

import io.cucumber.java.ParameterType;

import java.time.LocalDate;

/**
 * ═══════════════════════════════════════════════════════════════════════════
 *  CUCUMBER CUSTOM PARAMETER TYPES  –  Product Catalog Demo
 * ═══════════════════════════════════════════════════════════════════════════
 *
 * <h2>What is a Parameter Type?</h2>
 * A Cucumber Parameter Type bridges the gap between the plain text written
 * in a {@code .feature} file and a strongly-typed Java object expected by a
 * step method.
 *
 * <p>When Cucumber encounters a step expression like:</p>
 * <pre>
 *   When the product priority is set to {priority}
 * </pre>
 * it looks for a registered Parameter Type named {@code priority}, applies
 * its regex to the raw text, and then calls the annotated method to produce
 * the strongly-typed Java object that is injected into the step method.
 *
 * <h2>Does @ParameterType always require a regular expression?</h2>
 *
 * <strong>Yes — in Cucumber Java, the {@code value} attribute of
 * {@code @ParameterType} is always a regular expression.</strong>
 *
 * <p>However, you are in full control of how strict or permissive that
 * regex is:</p>
 * <table border="1">
 *   <caption>Regex strictness spectrum</caption>
 *   <tr><th>Style</th><th>Regex example</th><th>When to use</th></tr>
 *   <tr><td>Strict alternation</td><td>{@code low|medium|high|critical}</td>
 *       <td>Finite, known set of values (enums)</td></tr>
 *   <tr><td>Pattern-based</td><td>{@code \\d{4}-\\d{2}-\\d{2}}</td>
 *       <td>Structured formats (dates, IDs, codes)</td></tr>
 *   <tr><td>Multi-format</td><td>{@code \\$[0-9]+(?:\\.[0-9]{1,2})?|[0-9]+\\s?(?:USD|EUR|GBP)}</td>
 *       <td>Value objects that accept several notations</td></tr>
 *   <tr><td>Permissive</td><td>{@code .*}</td>
 *       <td>Free-form text; use sparingly</td></tr>
 * </table>
 *
 * <h2>Alternatives to @ParameterType (for other data shapes)</h2>
 * <ul>
 *   <li><strong>Built-in types</strong> – {@code {int}}, {@code {float}},
 *       {@code {string}}, {@code {word}}, {@code {}} — no custom code needed.</li>
 *   <li><strong>{@code @DataTableType}</strong> – transform DataTable rows /
 *       columns / cells into domain objects.</li>
 *   <li><strong>{@code @DocStringType}</strong> – transform a DocString block
 *       (multi-line text) into a domain object.</li>
 * </ul>
 *
 * @see Priority
 * @see Money
 * @see <a href="https://cucumber.io/docs/cucumber/configuration/">Cucumber Docs</a>
 */
public class ProductParameterTypes {

    // ══════════════════════════════════════════════════════════════════════
    //  1.  SIMPLE ENUM TYPE
    //      Regex = strict alternation of all allowed literal values.
    //      The method name ("priority") becomes the parameter type name,
    //      so use {priority} in step annotations.
    // ══════════════════════════════════════════════════════════════════════

    /**
     * Maps {@code "low"}, {@code "medium"}, {@code "high"}, or
     * {@code "critical"} (in the feature file) to the {@link Priority} enum.
     *
     * <pre>
     * Feature:  When the product priority is set to high
     * Step:     public void step({@literal @}Priority priority) { … }
     * </pre>
     *
     * <p>The regex {@code low|medium|high|critical} acts as compile-time
     * validation — Cucumber will reject any other text at load time.</p>
     */
    @ParameterType("low|medium|high|critical")
    public Priority priority(String value) {
        return Priority.valueOf(value.toUpperCase());
    }

    // ══════════════════════════════════════════════════════════════════════
    //  2.  COMPLEX VALUE-OBJECT TYPE
    //      Regex matches multiple notations; parsing logic lives in Money.
    //      The explicit `name` attribute overrides the Java method name,
    //      so use {money} in step annotations.
    // ══════════════════════════════════════════════════════════════════════

    /**
     * Maps dollar / ISO currency notation to a {@link Money} value object.
     *
     * <p>The regex covers two formats:</p>
     * <ul>
     *   <li>{@code $49.99} or {@code $1299}  — dollar-sign prefix</li>
     *   <li>{@code 49.99 USD}, {@code 39.50 EUR}, {@code 34.00 GBP}  — ISO suffix</li>
     * </ul>
     *
     * <pre>
     * Feature:  When the price is set to $49.99
     * Step:     public void step(Money price) { … }
     * </pre>
     *
     * <p>Tip: Use {@code name} when the method name would be misleading or
     * would clash with a Java keyword (e.g. you cannot name a method
     * {@code int} or {@code float}).</p>
     */
    @ParameterType(
        value = "\\$[0-9]+(?:\\.[0-9]{1,2})?|[0-9]+(?:\\.[0-9]{1,2})?\\s?(?:USD|EUR|GBP)",
        name  = "money"
    )
    public Money parseMoney(String value) {
        return Money.parse(value);
    }

    // ══════════════════════════════════════════════════════════════════════
    //  3.  DATE TYPE
    //      Regex matches ISO-8601 dates and delegates to LocalDate.parse().
    //      Method name "isoDate" → use {isoDate} in step annotations.
    // ══════════════════════════════════════════════════════════════════════

    /**
     * Maps an ISO-8601 date string ({@code YYYY-MM-DD}) to a {@link LocalDate}.
     *
     * <pre>
     * Feature:  When the release date is set to 2025-06-15
     * Step:     public void step(LocalDate date) { … }
     * </pre>
     *
     * <p>This shows how a structured-format regex replaces boilerplate
     * {@code LocalDate.parse()} calls in every step method.</p>
     */
    @ParameterType("\\d{4}-\\d{2}-\\d{2}")
    public LocalDate isoDate(String value) {
        return LocalDate.parse(value);
    }

    // ══════════════════════════════════════════════════════════════════════
    //  4.  BOOLEAN FLAG TYPE
    //      Demonstrates mapping "true"/"false" text to Boolean.
    //      Particularly useful in Scenario Outline Examples tables.
    //      Method name "flag" → use {flag} in step annotations.
    // ══════════════════════════════════════════════════════════════════════

    /**
     * Maps the literals {@code "true"} or {@code "false"} to a {@link Boolean}.
     *
     * <pre>
     * Feature:  And the product is urgent: true
     * Step:     public void step(Boolean urgent) { … }
     * </pre>
     *
     * <p>This is especially handy in Scenario Outline Examples where a
     * column holds boolean flags:</p>
     * <pre>
     * | priority | urgent |
     * | low      | false  |
     * | critical | true   |
     * </pre>
     */
    @ParameterType("true|false")
    public Boolean flag(String value) {
        return Boolean.parseBoolean(value);
    }

    // ══════════════════════════════════════════════════════════════════════
    //  5.  PERMISSIVE TYPE  (educational example)
    //      Uses ".*" as the regex — matches absolutely any text.
    //      Useful as a last resort; prefer specific patterns when possible.
    //      Explicit name "productNote" → use {productNote} in step annotations.
    // ══════════════════════════════════════════════════════════════════════

    /**
     * A Parameter Type with a permissive {@code .*} regex.
     *
     * <p>While {@code .*} works, it bypasses Cucumber's input validation
     * and makes step expressions ambiguous (anything matches).
     * Use it only when you genuinely need free-form text and are performing
     * your own validation inside the transformer or step method.</p>
     *
     * <pre>
     * Feature:  Given a product note This is free-form text with $pecial chars!
     * Step:     public void step(String note) { … }
     * </pre>
     */
    @ParameterType(value = ".*", name = "productNote")
    public String productNote(String value) {
        return value.trim();
    }
}

