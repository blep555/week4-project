package com.mse.expensesplit.data

data class ExpenseErrors(
    val title: String? = null,
    val amount: String? = null,
    val payer: String? = null,
    val participants: String? = null
)

object ExpenseValidator {
    fun validate(
        title: String,
        amountText: String,
        payerId: String?,
        participantIds: List<String>,
        members: List<Member>
    ): ExpenseErrors {
        val amount = amountText.toLongOrNull()
        val knownIds = members.map { it.id }.toSet()
        return ExpenseErrors(
            title = when {
                title.isBlank() -> "Enter a title."
                title.trim().length > 80 -> "Use at most 80 characters."
                else -> null
            },
            amount = when {
                amountText.isBlank() -> "Enter an amount."
                amount == null -> "Enter a whole number of tomans."
                amount <= 0L -> "The amount must be more than zero."
                amount < participantIds.size -> "Allow at least one toman per participant."
                else -> null
            },
            payer = if (payerId !in knownIds) "Choose who paid." else null,
            participants = when {
                participantIds.isEmpty() -> "Choose at least one participant."
                participantIds.any { it !in knownIds } -> "Choose only group members."
                else -> null
            }
        )
    }
}
