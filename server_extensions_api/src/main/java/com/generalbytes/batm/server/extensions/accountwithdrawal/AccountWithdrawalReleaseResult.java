package com.generalbytes.batm.server.extensions.accountwithdrawal;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class AccountWithdrawalReleaseResult {

    /**
     * <ul>
     *     <li>{@code true}: the reservation is released. Also returned when the reservation is unknown or was already
     *     released.</li>
     *     <li>{@code false}: the reservation is not released, the extension refuses or a temporary or unexpected
     *     failure occurred. CAS repeats the call by a background job with growing intervals and alerts the operator
     *     after repeated failures, the call is never dropped.</li>
     * </ul>
     */
    private final boolean success;

    public static AccountWithdrawalReleaseResult success() {
        return new AccountWithdrawalReleaseResult(true);
    }

    public static AccountWithdrawalReleaseResult failure() {
        return new AccountWithdrawalReleaseResult(false);
    }
}
