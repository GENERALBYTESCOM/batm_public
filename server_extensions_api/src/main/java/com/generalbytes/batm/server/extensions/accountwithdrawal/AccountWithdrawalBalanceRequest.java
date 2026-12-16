package com.generalbytes.batm.server.extensions.accountwithdrawal;

import com.generalbytes.batm.server.extensions.aml.IExternalIdentityProvider;
import lombok.Data;

@Data
public class AccountWithdrawalBalanceRequest {

    /**
     * Not null identifier of the account holder defined by the external system. It is the same identifier that is
     * passed to {@link IExternalIdentityProvider#isPINCorrect(String, String)}.
     */
    private String externalIdentityId;

    /**
     * Not null serial number of the terminal the customer is using.
     */
    private String terminalSerialNumber;

    /**
     * Not null code of the cryptocurrency the balance is requested in.
     */
    private String cryptocurrency;
}
