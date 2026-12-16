package com.generalbytes.batm.server.extensions.accountwithdrawal;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class AccountWithdrawalReservationResult {

    /**
     * <ul>
     *     <li>{@code true}: the funds are reserved. Also returned when the same withdrawal was already reserved before.</li>
     *     <li>{@code false}: the funds are not reserved, e.g. the account does not exist or is blocked, the available
     *     balance is lower than the requested amount, or a temporary or unexpected failure occurred. CAS refuses the
     *     withdrawal and calls {@link IAccountWithdrawalProvider#release(AccountWithdrawalReleaseRequest)}.</li>
     * </ul>
     */
    private final boolean success;

    public static AccountWithdrawalReservationResult success() {
        return new AccountWithdrawalReservationResult(true);
    }

    public static AccountWithdrawalReservationResult failure() {
        return new AccountWithdrawalReservationResult(false);
    }
}
