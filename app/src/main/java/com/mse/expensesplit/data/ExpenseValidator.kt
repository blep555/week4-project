package com.mse.expensesplit.data

data class ExpenseErrors(val title: String? = null, val amount: String? = null, val payer: String? = null, val participants: String? = null)

object ExpenseValidator {
    private val groupedAmount = Regex("[0-9]{1,3}(,[0-9]{3})+")
    fun parseAmount(text: String): Long? = if (groupedAmount.matches(text)) text.replace(",", "").toLongOrNull() else text.toLongOrNull()

    fun validate(title: String, amountText: String, payerId: String?, participantIds: List<String>, members: List<Member>): ExpenseErrors {
        val memberIds = members.map { it.id }.toSet()
        val amount = parseAmount(amountText)
        return ExpenseErrors(
            title = when { title.isBlank() -> "Enter a title."; title.trim().length > 80 -> "Use at most 80 characters."; else -> null },
            amount = when {
                amountText.isBlank() -> "Enter an amount."
                amount == null -> "Enter a whole number of tomans."
                amount <= 0 -> "The amount must be more than zero."
                else -> null
            },
            payer = if (payerId == null || payerId !in memberIds) "Choose who paid." else null,
            participants = if (participantIds.none { it in memberIds }) "Choose at least one participant." else null
        )
    }
}
