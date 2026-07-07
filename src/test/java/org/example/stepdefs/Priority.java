package org.example.stepdefs;

/**
 * Represents the urgency level of a product in the catalog.
 *
 * <p>Used as a Cucumber custom Parameter Type via
 * {@link ProductParameterTypes#priority(String)}.
 * Cucumber automatically converts the plain-text value in a feature file
 * (e.g. {@code "high"}) into the matching enum constant ({@code Priority.HIGH})
 * before the step method is invoked.</p>
 *
 * @see ProductParameterTypes
 */
public enum Priority {

    LOW,
    MEDIUM,
    HIGH,
    CRITICAL;

    /**
     * Returns {@code true} when this priority level is considered urgent.
     * Business rule: only {@code HIGH} and {@code CRITICAL} are urgent.
     */
    public boolean isUrgent() {
        return this == HIGH || this == CRITICAL;
    }
}

