package com.generalbytes.batm.server.extensions.accountwithdrawal;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class AccountWithdrawalBalanceRequest extends AccountWithdrawalProviderRequest {

    /**
     * Not null code of the cryptocurrency the balance is requested in.
     */
    private String cryptocurrency;
}
