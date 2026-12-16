package com.generalbytes.batm.server.extensions.accountwithdrawal;

/**
 * Status of {@link IAccountWithdrawalProvider#release(AccountWithdrawalReleaseRequest)}.
 */
public enum AccountWithdrawalReleaseStatus {
    /**
     * The reservation is released. Also returned when the reservation is unknown or was already released.
     */
    SUCCESS,

    /**
     * The reservation cannot be released, e.g. the withdrawal was already completed. CAS handles it as a failure:
     * the operator is alerted and the call is never dropped.
     */
    DECLINED,

    /**
     * Temporary or unexpected failure. CAS may call the method again.
     */
    ERROR
}
