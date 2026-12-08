package com.hexaware.matcharena.entity;

/**
 * Contract for domain entities that enforce encapsulation and self-validation
 * without requiring database access.
 */
public interface Validatable {

    /**
     * Validates all invariant constraints on this entity.
     *
     * @throws IllegalArgumentException if any business or field invariant is violated
     */
    void validate();

    /**
     * Returns whether this entity currently satisfies all domain invariants.
     *
     * @return true if valid, false otherwise
     */
    default boolean isValid() {
        try {
            validate();
            return true;
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }
}
