package com.generalbytes.batm.server.extensions;

import com.generalbytes.batm.common.currencies.FiatCurrency;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * The customer limits an extension overrides in {@link ITransactionListener#overrideTransactionLimits(ILimitOverrideContext)}.
 *
 * <pre>{@code
 * TransactionLimitOverrides.builder()
 *         .limit(FiatCurrency.USD, TransactionLimitKey.PER_DAY, new BigDecimal("500"))
 *         .limit(FiatCurrency.USD, TransactionLimitKey.PER_MONTH, new BigDecimal("2000"))
 *         .build();
 * }</pre>
 */
@Getter
public final class TransactionLimitOverrides {

    private static final TransactionLimitOverrides NONE = new TransactionLimitOverrides(Collections.emptyMap());

    /**
     * The new limit amounts per fiat currency, never {@code null} and not modifiable
     */
    private final Map<FiatCurrency, Map<TransactionLimitKey, BigDecimal>> limits;

    private TransactionLimitOverrides(Map<FiatCurrency, Map<TransactionLimitKey, BigDecimal>> limits) {
        this.limits = limits;
    }

    /**
     * @return overrides that change nothing
     */
    public static TransactionLimitOverrides none() {
        return NONE;
    }

    /**
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * @return {@code true} if no limit is overridden
     */
    public boolean isEmpty() {
        return limits.isEmpty();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TransactionLimitOverrides)) {
            return false;
        }
        return limits.equals(((TransactionLimitOverrides) o).limits);
    }

    @Override
    public int hashCode() {
        return limits.hashCode();
    }

    @Override
    public String toString() {
        return "TransactionLimitOverrides" + limits;
    }

    /**
     * Builds {@link TransactionLimitOverrides}.
     */
    public static final class Builder {

        private final Map<FiatCurrency, Map<TransactionLimitKey, BigDecimal>> limits = new LinkedHashMap<>();

        private Builder() {
        }

        /**
         * Sets the new amount of a limit. If the same limit is set again, the last amount is used.
         *
         * @param fiatCurrency the currency of the amount
         * @param key          the limit to override
         * @param amount       the new amount of the limit, must be greater than zero
         * @return this builder
         * @throws NullPointerException     if an argument is {@code null}
         * @throws IllegalArgumentException if the amount is not greater than zero
         */
        public Builder limit(FiatCurrency fiatCurrency, TransactionLimitKey key, BigDecimal amount) {
            Objects.requireNonNull(fiatCurrency, "fiatCurrency");
            Objects.requireNonNull(key, "key");
            Objects.requireNonNull(amount, "amount");
            if (amount.signum() <= 0) {
                throw new IllegalArgumentException("The amount of the " + key + " limit must be greater than zero but was " + amount);
            }
            limits.computeIfAbsent(fiatCurrency, currency -> new EnumMap<>(TransactionLimitKey.class)).put(key, amount);
            return this;
        }

        /**
         * @return the overrides, which do not change when this builder is used again
         */
        public TransactionLimitOverrides build() {
            if (limits.isEmpty()) {
                return NONE;
            }
            Map<FiatCurrency, Map<TransactionLimitKey, BigDecimal>> copy = new LinkedHashMap<>();
            limits.forEach((currency, amounts) ->
                    copy.put(currency, Collections.unmodifiableMap(new EnumMap<>(amounts))));
            return new TransactionLimitOverrides(Collections.unmodifiableMap(copy));
        }
    }
}
