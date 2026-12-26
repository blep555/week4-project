package com.mse.expensesplit.data

data class ExpenseErrors(val title: String? = null, val amount: String? = null, val payer: String? = null, val participants: String? = null)

object ExpenseValidator {
    fun validate(title: String, amountText: String, payerId: String?, participantIds: List<String>, members: List<Member>): ExpenseErrors {
        val memberIds = members.map { it.id }.toSet()
        return ExpenseErrors(
            title = if (title.isBlank()) "Enter a title." else null,
            amount = if (amountText.toLongOrNull() == 0L) "The amount must be more than zero." else null,
            payer = if (payerId == null || payerId !in memberIds) "Choose who paid." else null,
            participants = if (participantIds.isEmpty()) "Choose at least one participant." else null
        )
    }
}
