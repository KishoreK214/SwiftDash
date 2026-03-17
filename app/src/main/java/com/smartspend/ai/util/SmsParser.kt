package com.smartspend.ai.util

import com.smartspend.ai.domain.model.ExpenseCategory
import com.smartspend.ai.domain.model.SmsTransaction
import com.smartspend.ai.domain.model.TransactionType
import com.smartspend.ai.domain.model.PaymentMethod
import java.util.Date

object SmsParser {

    private fun String.matchesAny(vararg keywords: String) = keywords.any { this.contains(it) }

    fun getCategory(merchant: String): ExpenseCategory {
        val m = merchant.lowercase().trim()
        return when {
            m.matchesAny(
                "swiggy", "zomato", "restaurant", "hotel", "food", "cafe", "bake",
                "dominos", "pizza", "kfc", "biryani", "burger", "mcdonald", "subway",
                "haldiram", "blinkit", "zepto", "instamart", "dunzo"
            ) -> ExpenseCategory.FOOD

            m.matchesAny(
                "uber", "ola", "rapido", "irctc", "petrol", "fuel", "shell",
                "hpcl", "bpcl", "metro", "bus", "parking", "toll", "fastag",
                "namma metro", "bmtc"
            ) -> ExpenseCategory.TRANSPORT

            m.matchesAny(
                "amazon", "flipkart", "myntra", "ajio", "mart", "store", "ekart",
                "dmart", "reliance", "meesho", "nykaa", "bigbasket", "grofers",
                "jiomart", "tatacliq", "snapdeal"
            ) -> ExpenseCategory.SHOPPING

            m.matchesAny(
                "netflix", "prime", "hotstar", "movie", "pvr", "inox",
                "ticket", "spotify", "youtube", "bookmyshow", "zee5", "sonyliv",
                "hungama", "gaana"
            ) -> ExpenseCategory.ENTERTAINMENT

            m.matchesAny(
                "hospital", "pharmacy", "medplus", "apollo", "clinic", "doctor",
                "1mg", "netmeds", "practo", "medlife", "health", "diagnostic",
                "lab", "dental", "optician"
            ) -> ExpenseCategory.HEALTH

            m.matchesAny(
                "school", "college", "fee", "udemy", "coursera", "education",
                "institute", "tuition", "coaching", "byju", "unacademy", "vedantu",
                "library"
            ) -> ExpenseCategory.EDUCATION

            m.matchesAny(
                "electricity", "water", "gas", "recharge", "jio", "airtel",
                "vi", "broadband", "wifi", "tata power", "bescom", "msedcl",
                "bsnl", "act fibernet", "hathway", "bses"
            ) -> ExpenseCategory.UTILITIES

            m.matchesAny(
                "rent", "maintenance", "broker", "society", "housing",
                "property", "landlord", "flat", "pg", "hostel"
            ) -> ExpenseCategory.HOUSING

            m.matchesAny(
                "flight", "travel", "makemytrip", "goibibo", "booking",
                "redbus", "abhibus", "yatra", "oyo", "airbnb", "cleartrip",
                "ixigo", "easemytrip"
            ) -> ExpenseCategory.TRAVEL

            m.matchesAny(
                "salary", "investment", "mutual fund", "sip", "fd", "ppf",
                "zerodha", "groww", "upstox", "coin", "nps"
            ) -> ExpenseCategory.SAVINGS

            m.matchesAny(
                "office", "client", "vendor", "invoice", "gst", "tds",
                "subscription", "domain", "hosting", "aws", "google cloud"
            ) -> ExpenseCategory.BUSINESS

            m.matchesAny(
                "salon", "spa", "gym", "fitness", "cult.fit", "decathlon",
                "personal", "grooming", "barber"
            ) -> ExpenseCategory.PERSONAL

            else -> ExpenseCategory.OTHER
        }
    }

    fun parse(smsBody: String, sender: String? = ""): SmsTransaction? {
        val body = smsBody.lowercase()

        if (!looksLikeTransactionSms(body)) return null

        val amount = extractAmount(smsBody) ?: return null
        val type = detectTransactionType(body)
        val merchant = extractMerchant(smsBody)
        val bank = extractBank(sender ?: "", body)
        val paymentMethod = detectPaymentMethod(body)

        return SmsTransaction(
            amount = amount,
            merchant = merchant,
            type = type,
            date = Date(),
            rawSms = smsBody,
            bank = bank,
            paymentMethod = paymentMethod
        )
    }

    private fun looksLikeTransactionSms(body: String): Boolean {
        val bankKeywords = listOf(
            "debited", "credited", "debit", "credit", "spent", "paid",
            "payment", "transaction", "transferred", "withdrawn", "balance",
            "a/c", "acct", "account", "upi", "neft", "imps", "rtgs",
            "rs.", "inr", "₹"
        )
        return bankKeywords.any { body.contains(it) }
    }

    private fun extractAmount(sms: String): Double? {
        val patterns = listOf(
            Regex("""(?:rs\.?|inr|₹)\s*([0-9,]+(?:\.[0-9]{1,2})?)""", RegexOption.IGNORE_CASE),
            Regex("""([0-9,]+(?:\.[0-9]{1,2})?)\s*(?:rs\.?|inr|₹)""", RegexOption.IGNORE_CASE)
        )
        for (pattern in patterns) {
            val match = pattern.find(sms)
            if (match != null) {
                return match.groupValues[1].replace(",", "").toDoubleOrNull()
            }
        }
        return null
    }

    private fun detectTransactionType(body: String): TransactionType {
        val debitScore = listOf(
            "debited", "debit", "spent", "paid", "payment", "withdrawn",
            "purchase", "transferred to", "sent to", "dr "
        ).count { body.contains(it) }

        val creditScore = listOf(
            "credited", "credit", "received", "refund", "cashback",
            "transferred from", "received from", "cr "
        ).count { body.contains(it) }

        return when {
            debitScore > creditScore -> TransactionType.DEBIT
            creditScore > debitScore -> TransactionType.CREDIT
            else -> TransactionType.UNKNOWN
        }
    }

    private fun extractMerchant(sms: String): String {
        // High priority: UPI structure (Axis/HDFC format)
        val upiPattern = Regex("""UPI/(?:P2M|P2A)/[0-9]+/([^/|\s]+)""", RegexOption.IGNORE_CASE)
        val upiMatch = upiPattern.find(sms)
        if (upiMatch != null) {
            val name = upiMatch.groupValues[1].trim()
            if (name.length >= 3) return name
        }

        // Specific merchant extraction patterns
        val patterns = listOf(
            Regex("""(?:paid\s+to|sent\s+to|towards)\s+([A-Za-z0-9\s&'-]{3,30})""", RegexOption.IGNORE_CASE),
            Regex("""at\s+([A-Za-z0-9\s&'-]{3,30})""", RegexOption.IGNORE_CASE),
            Regex("""VPA\s+([A-Za-z0-9@._-]+)""", RegexOption.IGNORE_CASE),
            Regex("""UPI[-/\s]+([A-Za-z0-9@._-]+)""", RegexOption.IGNORE_CASE)
        )

        for (pattern in patterns) {
            val match = pattern.find(sms)
            if (match != null) {
                val merchant = match.groupValues[1].trim()
                    .replace(Regex("""(?i)\b(on|the|your|a|an|is|has|been)\b"""), "")
                    .trim()
                if (merchant.length >= 3) return merchant
            }
        }
        return ""
    }

    private fun extractBank(sender: String, body: String): String {
        val s = sender.uppercase()
        return when {
            s.contains("SBI") || body.contains("sbi") -> "SBI"
            s.contains("HDFC") || body.contains("hdfc") -> "HDFC"
            s.contains("ICICI") || body.contains("icici") -> "ICICI"
            s.contains("AXIS") || body.contains("axis bank") -> "Axis"
            s.contains("KOTAK") || body.contains("kotak") -> "Kotak"
            s.contains("PNB") || body.contains("punjab national") -> "PNB"
            s.contains("BOI") || body.contains("bank of india") -> "BOI"
            s.contains("INDUS") || body.contains("indusind") -> "IndusInd"
            s.contains("YES") || body.contains("yes bank") -> "Yes Bank"
            s.contains("PAYTM") || body.contains("paytm") -> "PayTM"
            s.contains("PHONEPE") || body.contains("phonepe") -> "PhonePe"
            s.contains("AMAZON") || body.contains("amazon pay") -> "Amazon Pay"
            else -> "Unknown"
        }
    }

    private fun detectPaymentMethod(body: String): PaymentMethod {
        return when {
            body.contains("upi") || body.contains("vpa") -> PaymentMethod.UPI
            body.contains("card") || body.contains("ending in") || body.contains("spent on") -> PaymentMethod.CARD
            body.contains("net banking") || body.contains("neft") || body.contains("imps") -> PaymentMethod.NET_BANKING
            else -> PaymentMethod.OTHER
        }
    }
}
