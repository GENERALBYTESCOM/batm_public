package com.generalbytes.batm.server.extensions.accountwithdrawal;

/**
 * Status of {@link IAccountWithdrawalProvider#reserve(AccountWithdrawalReservationRequest)}.
 */
public enum AccountWithdrawalReservationStatus {
    /**
     * The funds are reserved. Also returned when the same withdrawal was already reserved before.
     */
    SUCCESS,

    /**
     * The reservation is refused, e.g. the account does not exist or is blocked, or the available balance is lower
     * than the requested amount. CAS refuses the withdrawal.
     */
    DECLINED,

    /**
     * Temporary or unexpected failure. CAS may call the method again.
     */
    ERROR
}
