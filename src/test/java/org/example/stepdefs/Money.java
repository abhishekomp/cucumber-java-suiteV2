package org.example.stepdefs;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Immutable value object representing a monetary amount with a currency code.
 *
 * <p>Supported input formats (used by {@link #parse(String)}):</p>
 * <ul>
 *   <li>{@code $49.99}     → USD 49.99</li>
 *   <li>{@code $1299}      → USD 1299</li>
 *   <li>{@code 49.99 USD}  → USD 49.99</li>
 *   <li>{@code 39.50 EUR}  → EUR 39.50</li>
 *   <li>{@code 34.00 GBP}  → GBP 34.00</li>
 * </ul>
 *
 * <p>Used as a Cucumber custom Parameter Type via
 * {@link ProductParameterTypes#parseMoney(String)}.</p>
 *
 * @see ProductParameterTypes
 */
public class Money {

    private final BigDecimal amount;
    private final String currency;

    public Money(BigDecimal amount, String currency) {
        this.amount   = amount;
        this.currency = currency;
    }

    // ── Factory ───────────────────────────────────────────────────────────

    /**
     * Parses a money string produced by the Cucumber regex.
     *
     * <p>Called internally by the {@code @ParameterType} transformer in
     * {@link ProductParameterTypes}.</p>
     */
    public static Money parse(String raw) {
        raw = raw.trim();
        if (raw.startsWith("$")) {
            return new Money(new BigDecimal(raw.substring(1)), "USD");
        }
        // "49.99 USD"  or  "39.50 EUR"
        String[] parts    = raw.split("\\s+");
        String   currency = parts.length > 1 ? parts[1] : "USD";
        return new Money(new BigDecimal(parts[0]), currency);
    }

    // ── Business logic ────────────────────────────────────────────────────

    /**
     * Demo business rule: a product is "affordable" when its price is ≤ $100.
     */
    public boolean isAffordable() {
        return amount.compareTo(new BigDecimal("100.00")) <= 0;
    }

    // ── Accessors ─────────────────────────────────────────────────────────

    public BigDecimal getAmount()   { return amount; }
    public String     getCurrency() { return currency; }

    // ── Object contract ───────────────────────────────────────────────────

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Money m)) return false;
        return Objects.equals(amount, m.amount) && Objects.equals(currency, m.currency);
    }

    @Override
    public int hashCode() { return Objects.hash(amount, currency); }

    @Override
    public String toString() {
        return currency.equals("USD") ? "$" + amount : amount + " " + currency;
    }
}

