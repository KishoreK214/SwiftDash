package com.smartspend.ai.domain.model

import java.util.Date

enum class TransactionType { DEBIT, CREDIT, UNKNOWN }

data class SmsTransaction(
    val amount: Double = 0.0,
    val merchant: String = "",
    val type: TransactionType = TransactionType.UNKNOWN,
    val date: Date = Date(),
    val rawSms: String = "",
    val bank: String = "",
    val paymentMethod: PaymentMethod = PaymentMethod.OTHER
)
