package com.generalbytes.batm.server.extensions;

import com.generalbytes.batm.common.currencies.FiatCurrency;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TransactionLimitOverridesTest {

    @Test
    void noneIsEmpty() {
        assertThat(TransactionLimitOverrides.none().isEmpty()).isTrue();
        assertThat(TransactionLimitOverrides.none().getLimits()).isEmpty();
        assertThat(TransactionLimitOverrides.builder().build()).isSameAs(TransactionLimitOverrides.none());
    }

    @Test
    void collectsLimitsPerCurrency() {
        TransactionLimitOverrides overrides = TransactionLimitOverrides.builder()
                .limit(FiatCurrency.USD, TransactionLimitKey.PER_DAY, BigDecimal.TEN)
                .limit(FiatCurrency.USD, TransactionLimitKey.PER_MONTH, BigDecimal.ONE)
                .limit(FiatCurrency.EUR, TransactionLimitKey.PER_DAY, BigDecimal.valueOf(5))
                .build();

        assertThat(overrides.isEmpty()).isFalse();
        assertThat(overrides.getLimits()).containsOnlyKeys(FiatCurrency.USD, FiatCurrency.EUR);
        assertThat(overrides.getLimits().get(FiatCurrency.USD)).isEqualTo(Map.of(
                TransactionLimitKey.PER_DAY, BigDecimal.TEN, TransactionLimitKey.PER_MONTH, BigDecimal.ONE));
        assertThat(overrides.getLimits().get(FiatCurrency.EUR)).isEqualTo(Map.of(TransactionLimitKey.PER_DAY, BigDecimal.valueOf(5)));
    }

    @Test
    void lastAmountOfTheSameLimitWins() {
        TransactionLimitOverrides overrides = TransactionLimitOverrides.builder()
                .limit(FiatCurrency.USD, TransactionLimitKey.PER_DAY, BigDecimal.TEN)
                .limit(FiatCurrency.USD, TransactionLimitKey.PER_DAY, BigDecimal.ONE)
                .build();

        assertThat(overrides.getLimits().get(FiatCurrency.USD)).isEqualTo(Map.of(TransactionLimitKey.PER_DAY, BigDecimal.ONE));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "0.00", "-1", "-0.01"})
    void rejectsAmountsThatAreNotPositive(String amount) {
        TransactionLimitOverrides.Builder builder = TransactionLimitOverrides.builder();

        assertThatThrownBy(() -> builder.limit(FiatCurrency.USD, TransactionLimitKey.PER_DAY, new BigDecimal(amount)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsNulls() {
        TransactionLimitOverrides.Builder builder = TransactionLimitOverrides.builder();

        assertThatThrownBy(() -> builder.limit(null, TransactionLimitKey.PER_DAY, BigDecimal.TEN))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> builder.limit(FiatCurrency.USD, null, BigDecimal.TEN))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> builder.limit(FiatCurrency.USD, TransactionLimitKey.PER_DAY, null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void builtOverridesAreImmutableAndIndependentOfTheBuilder() {
        TransactionLimitOverrides.Builder builder = TransactionLimitOverrides.builder()
                .limit(FiatCurrency.USD, TransactionLimitKey.PER_DAY, BigDecimal.TEN);
        TransactionLimitOverrides overrides = builder.build();

        builder.limit(FiatCurrency.USD, TransactionLimitKey.PER_WEEK, BigDecimal.ONE);

        assertThat(overrides.getLimits().get(FiatCurrency.USD)).containsOnlyKeys(TransactionLimitKey.PER_DAY);
        assertThatThrownBy(() -> overrides.getLimits().clear()).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> overrides.getLimits().get(FiatCurrency.USD).clear()).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void equalOverridesAreEqual() {
        TransactionLimitOverrides first = TransactionLimitOverrides.builder()
                .limit(FiatCurrency.USD, TransactionLimitKey.PER_DAY, BigDecimal.TEN).build();
        TransactionLimitOverrides second = TransactionLimitOverrides.builder()
                .limit(FiatCurrency.USD, TransactionLimitKey.PER_DAY, BigDecimal.TEN).build();

        assertThat(first).isEqualTo(second).hasSameHashCodeAs(second);
        assertThat(first).isNotEqualTo(TransactionLimitOverrides.none());
    }
}
