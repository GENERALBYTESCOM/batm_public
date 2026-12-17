package com.generalbytes.batm.server.extensions.accountwithdrawal;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class AccountWithdrawalBalanceResult {

    /**
     * Code of the cryptocurrency the balance is in. It must be the same code as in the request, it is returned to
     * prevent mix-ups. CAS treats a different code as a failure. Not null, unless the call failed.
     */
    private final String cryptocurrency;

    /**
     * Balance available for withdrawals in the requested cryptocurrency, i.e. the account balance decreased by
     * the active reservations.
     * <ul>
     *     <li>Greater than zero: the balance that can be withdrawn.</li>
     *     <li>Zero: insufficient balance, CAS refuses the withdrawal.</li>
     *     <li>{@code null}: temporary or unexpected failure.</li>
     *     <li>Negative value: treated as a failure, the same as {@code null}.</li>
     * </ul>
     */
    private final BigDecimal cryptoBalance;

    public static AccountWithdrawalBalanceResult success(String cryptocurrency, BigDecimal cryptoBalance) {
        if (cryptocurrency == null) {
            throw new IllegalArgumentException("cryptocurrency is null");
        }
        if (cryptoBalance == null) {
            throw new IllegalArgumentException("cryptoBalance is null");
        }
        return new AccountWithdrawalBalanceResult(cryptocurrency, cryptoBalance);
    }

    public static AccountWithdrawalBalanceResult failure() {
        return new AccountWithdrawalBalanceResult(null, null);
    }
}
