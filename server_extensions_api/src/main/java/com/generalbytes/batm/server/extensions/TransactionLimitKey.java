package com.generalbytes.batm.server.extensions;

/**
 * Identifies a customer limit that can be overridden in
 * {@link ITransactionListener#overrideTransactionLimits(ILimitOverrideContext)}.
 *
 * @see TransactionLimitOverrides
 */
public enum TransactionLimitKey {

    /** Cash per transaction. */
    PER_TRANSACTION,
    /** Cash per hour. */
    PER_HOUR,
    /** Cash per day. */
    PER_DAY,
    /** Cash per week. */
    PER_WEEK,
    /** Cash per month. */
    PER_MONTH,
    /** Cash per 3 floating months. */
    PER_3_MONTHS,
    /** Cash per 6 floating months. */
    PER_6_MONTHS,
    /** Cash per 12 floating months. */
    PER_12_MONTHS,
    /** Cash per calendar quarter. */
    PER_QUARTER,
    /** Cash per calendar year. */
    PER_YEAR,
    /** Total cash identity limit. */
    TOTAL,

    // Limits per crypto address. They apply only to transactions with a crypto address, so never to sell transactions.

    /** Cash per hour to one crypto address. Compliance scheme terminals only. */
    PER_HOUR_PER_ADDRESS,
    /** Cash per day to one crypto address. */
    PER_DAY_PER_ADDRESS,
    /** Cash per week to one crypto address. Compliance scheme terminals only. */
    PER_WEEK_PER_ADDRESS,
    /** Cash per month to one crypto address. */
    PER_MONTH_PER_ADDRESS,
    /** Cash per 3 floating months to one crypto address. Compliance scheme terminals only. */
    PER_3_MONTHS_PER_ADDRESS,
    /** Cash per 6 floating months to one crypto address. */
    PER_6_MONTHS_PER_ADDRESS,
    /** Cash per 12 floating months to one crypto address. Compliance scheme terminals only. */
    PER_12_MONTHS_PER_ADDRESS,
    /** Cash per calendar quarter to one crypto address. Compliance scheme terminals only. */
    PER_QUARTER_PER_ADDRESS,
    /** Cash per calendar year to one crypto address. Compliance scheme terminals only. */
    PER_YEAR_PER_ADDRESS,
    /** Total cash to one crypto address, for anonymous customers. Compliance scheme terminals only. */
    TOTAL_PER_ADDRESS
}
