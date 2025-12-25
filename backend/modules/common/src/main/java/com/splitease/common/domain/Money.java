package com.splitease.common.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Value object representing money.
 * Amount is stored in minor units (cents/paise) to avoid floating point issues.
 */
@Data
@Embeddable
@NoArgsConstructor
@AllArgsConstructor
public class Money {
    
    @Column(name = "amount_minor")
    private Long amountMinor;
    
    @Column(name = "currency", length = 3)
    private String currency;
    
    public static Money of(long amountMinor, String currency) {
        return new Money(amountMinor, currency.toUpperCase());
    }
    
    public static Money zero(String currency) {
        return new Money(0L, currency.toUpperCase());
    }
    
    public Money add(Money other) {
        validateSameCurrency(other);
        return new Money(this.amountMinor + other.amountMinor, this.currency);
    }
    
    public Money subtract(Money other) {
        validateSameCurrency(other);
        return new Money(this.amountMinor - other.amountMinor, this.currency);
    }
    
    public Money negate() {
        return new Money(-this.amountMinor, this.currency);
    }
    
    public boolean isPositive() {
        return amountMinor > 0;
    }
    
    public boolean isNegative() {
        return amountMinor < 0;
    }
    
    public boolean isZero() {
        return amountMinor == 0;
    }
    
    private void validateSameCurrency(Money other) {
        if (!this.currency.equals(other.currency)) {
            throw new IllegalArgumentException(
                "Cannot operate on different currencies: " + this.currency + " vs " + other.currency);
        }
    }
    
    /**
     * Convert to display format (e.g., 1234 cents -> "12.34")
     */
    public String toDisplayString() {
        double amount = amountMinor / 100.0;
        return String.format("%.2f %s", amount, currency);
    }
}
