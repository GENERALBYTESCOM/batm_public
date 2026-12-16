package com.generalbytes.batm.server.extensions.accountwithdrawal;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class AccountWithdrawalBalanceResult {

    /**
     * Not null status of the call.
     */
    private final AccountWithdrawalBalanceStatus status;

    /**
     * Balance available for withdrawals in the requested cryptocurrency, i.e. the account balance decreased by
     * the active reservations. Not null if and only if the status is {@link AccountWithdrawalBalanceStatus#SUCCESS}.
     */
    private final BigDecimal cryptoBalance;

    /**
     * Optional human-readable detail, logged by the server. For {@link AccountWithdrawalBalanceStatus#DECLINED} it should
     * contain the reason. <b>Must not contain any sensitive data!</b>
     */
    private final String message;

    public static AccountWithdrawalBalanceResult success(BigDecimal cryptoBalance) {
        if (cryptoBalance == null) {
            throw new IllegalArgumentException("cryptoBalance is null");
        }
        return new AccountWithdrawalBalanceResult(AccountWithdrawalBalanceStatus.SUCCESS, cryptoBalance, null);
    }

    public static AccountWithdrawalBalanceResult declined(String reason) {
        return new AccountWithdrawalBalanceResult(AccountWithdrawalBalanceStatus.DECLINED, null, reason);
    }

    public static AccountWithdrawalBalanceResult error(String message) {
        return new AccountWithdrawalBalanceResult(AccountWithdrawalBalanceStatus.ERROR, null, message);
    }
}
