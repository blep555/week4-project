package com.mse.expensesplit

import com.mse.expensesplit.data.ExpenseValidator
import com.mse.expensesplit.data.Member
import org.junit.Assert.assertNotNull
import org.junit.Test

class ExpenseValidatorTest {
    private val sara = Member(id = "sara", name = "Sara")
    private val members = listOf(sara)

    @Test
    fun validate_zeroAmount_returnsAmountError() {
        val errors = ExpenseValidator.validate(
            title = "Taxi", amountText = "0",
            payerId = sara.id, participantIds = listOf(sara.id),
            members = members
        )
        assertNotNull(errors.amount)
    }

    @Test
    fun validate_noParticipants_returnsError() {
        val errors = ExpenseValidator.validate(
            title = "Taxi", amountText = "90000",
            payerId = sara.id, participantIds = emptyList(),
            members = members
        )
        assertNotNull(errors.participants)
    }

    @Test
    fun titleLimit_accepts80AndRejects81() {
        fun validate(title: String) = ExpenseValidator.validate(
            title, "90000", sara.id, listOf(sara.id), members
        )
        org.junit.Assert.assertNull(validate("a".repeat(80)).title)
        assertNotNull(validate("a".repeat(81)).title)
    }

    @Test
    fun amount_mustAllowOneTomanPerParticipant() {
        val ali = Member(id = "ali", name = "Ali")
        fun validate(amount: String) = ExpenseValidator.validate(
            "Tea", amount, sara.id, listOf(sara.id, ali.id), listOf(sara, ali)
        )
        org.junit.Assert.assertNull(validate("2").amount)
        assertNotNull(validate("1").amount)
    }
}
