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
        org.junit.Assert.assertNull(errors.title)
        org.junit.Assert.assertNull(errors.amount)
        org.junit.Assert.assertNull(errors.payer)
    }

    @Test
    fun validate_blankTitle_returnsOnlyTitleError() {
        val errors = ExpenseValidator.validate(
            title = "   ", amountText = "90000",
            payerId = sara.id, participantIds = listOf(sara.id),
            members = members
        )
        assertNotNull(errors.title)
        org.junit.Assert.assertNull(errors.amount)
        org.junit.Assert.assertNull(errors.payer)
        org.junit.Assert.assertNull(errors.participants)
    }

    @Test
    fun validate_unknownPayer_returnsOnlyPayerError() {
        val errors = ExpenseValidator.validate(
            title = "Taxi", amountText = "90000",
            payerId = "outsider", participantIds = listOf(sara.id),
            members = members
        )
        assertNotNull(errors.payer)
        org.junit.Assert.assertNull(errors.title)
        org.junit.Assert.assertNull(errors.amount)
        org.junit.Assert.assertNull(errors.participants)
    }

    @Test
    fun validate_invalidAmount_returnsOnlyAmountError() {
        for (invalid in listOf("", "-5", "1.5", "not a number", "9223372036854775808")) {
            val errors = ExpenseValidator.validate("Taxi", invalid, sara.id, listOf(sara.id), members)
            assertNotNull("Expected error for amount: $invalid", errors.amount)
            org.junit.Assert.assertNull(errors.title)
            org.junit.Assert.assertNull(errors.payer)
            org.junit.Assert.assertNull(errors.participants)
        }
    }

    @Test
    fun validate_participantsOutsideGroup_returnsParticipantsError() {
        val errors = ExpenseValidator.validate(
            title = "Taxi", amountText = "90000",
            payerId = sara.id, participantIds = listOf("outsider"),
            members = members
        )
        assertNotNull(errors.participants)
        org.junit.Assert.assertNull(errors.title)
        org.junit.Assert.assertNull(errors.amount)
        org.junit.Assert.assertNull(errors.payer)
    }

    @Test
    fun validate_longTitle_rejectsOverLimitButAcceptsBoundary() {
        val longTitle = ExpenseValidator.validate("x".repeat(81), "90000", sara.id, listOf(sara.id), members)
        assertNotNull(longTitle.title)
        org.junit.Assert.assertNull(longTitle.amount)
        org.junit.Assert.assertNull(longTitle.payer)
        org.junit.Assert.assertNull(longTitle.participants)
        val boundary = ExpenseValidator.validate("x".repeat(80), "90000", sara.id, listOf(sara.id), members)
        org.junit.Assert.assertNull(boundary.title)
    }

    @Test
    fun validate_groupedAmounts_acceptsThousandsAndRejectsMalformedGroups() {
        val grouped = ExpenseValidator.validate("Taxi", "90,000", sara.id, listOf(sara.id), members)
        org.junit.Assert.assertNull(grouped.amount)
        val large = ExpenseValidator.validate("Dinner", "1,234,567", sara.id, listOf(sara.id), members)
        org.junit.Assert.assertNull(large.amount)
        for (invalid in listOf("90,00", ",900", "1,,000", "0,000", "9,223,372,036,854,775,808")) {
            assertNotNull(ExpenseValidator.validate("Taxi", invalid, sara.id, listOf(sara.id), members).amount)
        }
    }

    @Test
    fun groupStore_rejectsReceiptTotalOverflowWithoutChangingReceipt() {
        val store = com.mse.expensesplit.data.GroupStore
        val group = store.createGroup("Overflow boundary")
        val payer = store.addMember(group.id, "Sara")
        val first = com.mse.expensesplit.data.Expense(title = "Boundary", amount = Long.MAX_VALUE, paidById = payer.id, participantIds = listOf(payer.id))
        val next = com.mse.expensesplit.data.Expense(title = "Overflow", amount = 1L, paidById = payer.id, participantIds = listOf(payer.id))
        try {
            store.addExpense(group.id, first)
            org.junit.Assert.assertTrue(runCatching { store.addExpense(group.id, next) }.exceptionOrNull() is IllegalArgumentException)
            org.junit.Assert.assertEquals(listOf(first), store.groupById(group.id)!!.expenses)
        } finally {
            store.resetForTests()
        }
    }
}
