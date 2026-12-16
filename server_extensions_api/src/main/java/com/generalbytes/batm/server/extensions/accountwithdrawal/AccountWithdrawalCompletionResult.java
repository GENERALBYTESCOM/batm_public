package com.generalbytes.batm.server.extensions.accountwithdrawal;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class AccountWithdrawalCompletionResult {

    /**
     * <ul>
     *     <li>{@code true}: the withdrawal is completed. Also returned when the same withdrawal was already completed
     *     before.</li>
     *     <li>{@code false}: the withdrawal is not completed, the extension refuses or a temporary or unexpected
     *     failure occurred. CAS repeats the call by a background job with growing intervals and alerts the operator
     *     after repeated failures, the call is never dropped.</li>
     * </ul>
     */
    private final boolean success;

    public static AccountWithdrawalCompletionResult success() {
        return new AccountWithdrawalCompletionResult(true);
    }

    public static AccountWithdrawalCompletionResult failure() {
        return new AccountWithdrawalCompletionResult(false);
    }
}
