package com.generalbytes.batm.server.extensions.accountwithdrawal;

import com.generalbytes.batm.common.currencies.FiatCurrency;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class AccountWithdrawalReservationRequest extends AccountWithdrawalTransactionRequest {

    /**
     * Not null code of the cryptocurrency that is withdrawn.
     */
    private String cryptocurrency;

    /**
     * Not null amount to reserve in the cryptocurrency, including fees.
     */
    private BigDecimal cryptoAmount;

    /**
     * Not null fiat currency of the cash handed out by the terminal. Informational (e.g. for the account statement).
     */
    private FiatCurrency fiatCurrency;

    /**
     * Not null amount of the cash handed out by the terminal in the fiat currency. Informational (e.g. for the account statement).
     */
    private BigDecimal fiatAmount;
}
