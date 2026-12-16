package com.generalbytes.batm.server.extensions.accountwithdrawal;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class AccountWithdrawalReleaseResult {

    /**
     * Not null status of the call.
     */
    private final AccountWithdrawalReleaseStatus status;

    /**
     * Optional human-readable detail, logged by the server. For {@link AccountWithdrawalReleaseStatus#DECLINED} it should
     * contain the reason. <b>Must not contain any sensitive data!</b>
     */
    private final String message;

    public static AccountWithdrawalReleaseResult success() {
        return new AccountWithdrawalReleaseResult(AccountWithdrawalReleaseStatus.SUCCESS, null);
    }

    public static AccountWithdrawalReleaseResult declined(String reason) {
        return new AccountWithdrawalReleaseResult(AccountWithdrawalReleaseStatus.DECLINED, reason);
    }

    public static AccountWithdrawalReleaseResult error(String message) {
        return new AccountWithdrawalReleaseResult(AccountWithdrawalReleaseStatus.ERROR, message);
    }
}
