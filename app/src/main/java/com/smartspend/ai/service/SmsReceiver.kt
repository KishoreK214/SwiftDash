package com.smartspend.ai.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import com.smartspend.ai.data.repository.ExpenseRepository
import com.smartspend.ai.domain.model.Expense
import com.smartspend.ai.domain.model.PaymentMethod
import com.smartspend.ai.domain.model.TransactionType
import com.smartspend.ai.util.SmsParser
import com.smartspend.ai.util.UserPreferences
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class SmsReceiver : BroadcastReceiver() {

    @Inject
    lateinit var expenseRepo: ExpenseRepository

    @Inject
    lateinit var userPrefs: UserPreferences

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return

        scope.launch {
            if (!userPrefs.isSmsEnabled.first()) return@launch

            val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
            for (sms in messages) {
                val body = sms.displayMessageBody
                val address = sms.originatingAddress
                
                val transaction = SmsParser.parse(body, address)
                if (transaction != null && transaction.type == TransactionType.DEBIT) {
                    val expense = Expense(
                        title = "Auto: ${transaction.merchant}",
                        amount = transaction.amount,
                        category = SmsParser.getCategory(transaction.merchant),
                        paymentMethod = PaymentMethod.CARD, // Assuming digital for SMS alerts
                        date = transaction.date,
                        isAutoDetected = true,
                        merchant = transaction.merchant,
                        note = "Detected from SMS: ${transaction.bank}"
                    )
                    expenseRepo.addExpense(expense)
                }
            }
        }
    }
}
