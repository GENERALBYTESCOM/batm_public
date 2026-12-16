package com.generalbytes.batm.server.extensions.accountwithdrawal;

/**
 * Status of {@link IAccountWithdrawalProvider#getBalance(AccountWithdrawalBalanceRequest)}.
 */
public enum AccountWithdrawalBalanceStatus {
    /**
     * The balance was determined.
     */
    SUCCESS,

    /**
     * The account does not exist or cannot be used for withdrawals (blocked, suspended, closed...).
     * CAS refuses the withdrawal.
     */
    DECLINED,

    /**
     * Temporary or unexpected failure. CAS may call the method again.
     */
    ERROR
}
