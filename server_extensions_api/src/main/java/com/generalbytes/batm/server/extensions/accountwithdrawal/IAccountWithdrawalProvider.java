package com.generalbytes.batm.server.extensions.accountwithdrawal;

import com.generalbytes.batm.server.extensions.IExtension;
import com.generalbytes.batm.server.extensions.aml.IExternalIdentityProvider;

/**
 * Connects the server to an external system that holds customer accounts, so that a customer can withdraw cash
 * from a terminal against the balance of the account.
 * <p>
 * Flow of a withdrawal:
 * <ol>
 *     <li>{@link #getBalance(AccountWithdrawalBalanceRequest)} - the server finds out what the customer can withdraw.</li>
 *     <li>{@link #reserve(AccountWithdrawalReservationRequest)} - the server reserves the funds before the terminal dispenses cash.</li>
 *     <li>{@link #complete(AccountWithdrawalCompletionRequest)} - the terminal dispensed the cash, the reserved funds are debited.
 *     Or {@link #release(AccountWithdrawalReleaseRequest)} - the cash was not dispensed, the reservation is canceled.</li>
 * </ol>
 * <p>
 * Rules for all methods:
 * <ul>
 *     <li>The customer PIN is not a part of this interface. It is verified by
 *     {@link IExternalIdentityProvider#isPINCorrect(String, String)}.</li>
 *     <li>{@code reserve}, {@code release} and {@code complete} are idempotent by {@code withdrawalId}.
 *     The server calls them repeatedly (retries, restart of the server) and expects the same outcome as for the first call.
 *     The funds must never be reserved or debited twice. {@code getBalance} only reads and changes nothing.</li>
 *     <li>Methods are called synchronously with a timeout. A call that does not finish within the CAS timeout is
 *     treated as failed or unknown: it may or may not have had an effect in the extension. A failed or unknown
 *     {@code reserve} is followed by a {@code release}, a failed {@code getBalance} is not repeated (the customer
 *     authenticates again) and a failed {@code release} or {@code complete} is repeated by a background job.</li>
 *     <li>Methods must not return {@code null}. The results of {@code reserve}, {@code release} and {@code complete}
 *     carry only a flag whether the call succeeded. The result of {@code getBalance} carries only the balance and
 *     its cryptocurrency, a failure is reported by a {@code null} balance. An exception thrown from a method is
 *     handled by the server as a failure of the call.</li>
 *     <li>Nothing sensitive (PIN, tokens, authorization data) may be logged.</li>
 * </ul>
 *
 * @see IExtension#createAccountWithdrawalProvider(String)
 */
public interface IAccountWithdrawalProvider {

    /**
     * Returns the balance of the account that is available for withdrawals.
     * <p>
     * Called when the customer authenticates at the terminal, before any withdrawal exists, to calculate the maximum
     * amount the customer can withdraw. A failed call is not repeated, the customer authenticates again.
     *
     * @param request identifies the account and the cryptocurrency
     * @return the available balance, i.e. the account balance decreased by the active reservations. Zero means
     * insufficient balance, a {@code null} balance means a failure, see {@link AccountWithdrawalBalanceResult}.
     */
    AccountWithdrawalBalanceResult getBalance(AccountWithdrawalBalanceRequest request);

    /**
     * Reserves the funds of the account for the withdrawal. The funds are not available for other withdrawals
     * until the reservation is completed or released.
     * <p>
     * Called after the customer confirms the amount at the terminal, before CAS tells the terminal to dispense cash.
     * When the reservation is declined, fails or its outcome is unknown (timeout, restart of the server), CAS does not
     * call it again but calls {@link #release(AccountWithdrawalReleaseRequest)}.
     * <p>
     * <b>A repeated call with the same {@code withdrawalId} and the same data must not reserve the funds again
     * and returns the original outcome.</b>
     *
     * @param request identifies the withdrawal and the amount to reserve
     * @return whether the funds are reserved, see {@link AccountWithdrawalReservationResult}
     */
    AccountWithdrawalReservationResult reserve(AccountWithdrawalReservationRequest request);

    /**
     * Cancels the reservation, the funds become available again.
     * <p>
     * Called when the cash was not dispensed: CAS never told the terminal to dispense (the reservation was declined,
     * failed or timed out, or an error occurred after it), the terminal reported that nothing was dispensed, or the
     * operator resolved the withdrawal as not dispensed. A release that fails is retried by a background job.
     * <p>
     * The call must succeed also when the reservation is unknown or was already released.
     *
     * @param request identifies the withdrawal
     * @return whether the reservation is released, see {@link AccountWithdrawalReleaseResult}
     */
    AccountWithdrawalReleaseResult release(AccountWithdrawalReleaseRequest request);

    /**
     * Debits the account by the amount actually dispensed by the terminal. The rest of the reservation, if any,
     * is released. The amount can be lower than the reserved one, but never higher, and it is always greater than
     * zero: when nothing was dispensed, CAS calls {@link #release(AccountWithdrawalReleaseRequest)} instead.
     * <p>
     * Called by a background job after the terminal reports the dispensed amount. The delivery is asynchronous:
     * it can be delayed by an outage of the extension or of the server, and it is repeated until the call succeeds.
     * <p>
     * <b>A repeated call with the same {@code withdrawalId} must not debit the account again.</b>
     *
     * @param request identifies the withdrawal and the dispensed amount
     * @return whether the withdrawal is completed, see {@link AccountWithdrawalCompletionResult}
     */
    AccountWithdrawalCompletionResult complete(AccountWithdrawalCompletionRequest request);
}
