package com.generalbytes.batm.server.extensions.accountwithdrawal;

/**
 * Status of {@link IAccountWithdrawalProvider#complete(AccountWithdrawalCompletionRequest)}.
 */
public enum AccountWithdrawalCompletionStatus {
    /**
     * The withdrawal is completed. Also returned when the same withdrawal was already completed before.
     */
    SUCCESS,

    /**
     * The withdrawal cannot be completed, e.g. there is no reservation for it, or it was already released.
     * CAS handles it as a failure: the operator is alerted and the call is never dropped.
     */
    DECLINED,

    /**
     * Temporary or unexpected failure. CAS may call the method again.
     */
    ERROR
}
