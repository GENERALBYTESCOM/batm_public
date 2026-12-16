package com.generalbytes.batm.server.extensions.accountwithdrawal;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class AccountWithdrawalReservationResult {

    /**
     * Not null status of the call.
     */
    private final AccountWithdrawalReservationStatus status;

    /**
     * Optional human-readable detail, logged by the server. For {@link AccountWithdrawalReservationStatus#DECLINED} it should
     * contain the reason. <b>Must not contain any sensitive data!</b>
     */
    private final String message;

    public static AccountWithdrawalReservationResult success() {
        return new AccountWithdrawalReservationResult(AccountWithdrawalReservationStatus.SUCCESS, null);
    }

    public static AccountWithdrawalReservationResult declined(String reason) {
        return new AccountWithdrawalReservationResult(AccountWithdrawalReservationStatus.DECLINED, reason);
    }

    public static AccountWithdrawalReservationResult error(String message) {
        return new AccountWithdrawalReservationResult(AccountWithdrawalReservationStatus.ERROR, message);
    }
}
