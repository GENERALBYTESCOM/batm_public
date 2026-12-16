package com.generalbytes.batm.server.extensions.accountwithdrawal;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class AccountWithdrawalCompletionResult {

    /**
     * Not null status of the call.
     */
    private final AccountWithdrawalCompletionStatus status;

    /**
     * Optional human-readable detail, logged by the server. For {@link AccountWithdrawalCompletionStatus#DECLINED} it should
     * contain the reason. <b>Must not contain any sensitive data!</b>
     */
    private final String message;

    public static AccountWithdrawalCompletionResult success() {
        return new AccountWithdrawalCompletionResult(AccountWithdrawalCompletionStatus.SUCCESS, null);
    }

    public static AccountWithdrawalCompletionResult declined(String reason) {
        return new AccountWithdrawalCompletionResult(AccountWithdrawalCompletionStatus.DECLINED, reason);
    }

    public static AccountWithdrawalCompletionResult error(String message) {
        return new AccountWithdrawalCompletionResult(AccountWithdrawalCompletionStatus.ERROR, message);
    }
}
