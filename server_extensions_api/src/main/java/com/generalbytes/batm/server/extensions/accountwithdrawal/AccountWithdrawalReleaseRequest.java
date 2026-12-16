package com.generalbytes.batm.server.extensions.accountwithdrawal;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class AccountWithdrawalReleaseRequest extends AccountWithdrawalTransactionRequest {
}
