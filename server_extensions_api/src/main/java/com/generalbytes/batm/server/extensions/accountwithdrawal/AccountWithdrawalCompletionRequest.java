package com.generalbytes.batm.server.extensions.accountwithdrawal;

import com.generalbytes.batm.common.currencies.FiatCurrency;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class AccountWithdrawalCompletionRequest extends AccountWithdrawalTransactionRequest {

    /**
     * Not null code of the cryptocurrency that was withdrawn.
     */
    private String cryptocurrency;

    /**
     * Not null amount in the cryptocurrency that corresponds to the cash actually dispensed by the terminal, including fees.
     * Always greater than zero, when nothing was dispensed CAS calls
     * {@link IAccountWithdrawalProvider#release(AccountWithdrawalReleaseRequest)} instead.
     * It can be lower than the reserved amount but never higher, the rest of the reservation is released.
     */
    private BigDecimal cryptoAmount;

    /**
     * Not null fiat currency of the cash dispensed by the terminal. Informational (e.g. for the account statement).
     */
    private FiatCurrency fiatCurrency;

    /**
     * Not null amount of the cash actually dispensed by the terminal in the fiat currency.
     * Informational (e.g. for the account statement).
     */
    private BigDecimal fiatAmount;
}
