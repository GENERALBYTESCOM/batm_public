package com.generalbytes.batm.server.extensions;

/**
 * {@link ITransactionRequest} after the transaction has been processed, with the outcome of the processing.
 */
public interface IProcessedTransactionRequest extends ITransactionRequest {

    /**
     * Whether the transaction was processed without error. A transaction that was queued or is waiting for the customer's
     * deposit counts as successful. A transaction that failed or was refused by an extension does not.
     *
     * @return {@code true} if the transaction was processed without error
     */
    boolean isSuccessful();
}
