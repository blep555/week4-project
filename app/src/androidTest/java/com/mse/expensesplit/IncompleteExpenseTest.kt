package com.mse.expensesplit

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mse.expensesplit.data.GroupStore
import com.mse.expensesplit.ui.screens.GroupScreen
import com.mse.expensesplit.ui.theme.ExpenseSplitTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class IncompleteExpenseTest {
    @get:Rule val rule = createComposeRule()

    @Test
    fun incompleteExpense_showsErrorsAndLeavesReceiptEmpty() {
        val group = GroupStore.createGroup("Incomplete Expense Test")
        GroupStore.addMember(group.id, "Sara")
        rule.setContent { ExpenseSplitTheme { GroupScreen(group.id) } }
        rule.onNodeWithTag("saveExpense").performScrollTo().performClick()
        rule.onNodeWithTag("titleError").assertExists()
        rule.onNodeWithTag("amountError").assertExists()
        rule.onNodeWithTag("payerError").assertExists()
        rule.onNodeWithTag("participantsError").assertExists()
        rule.onNodeWithTag("receiptEmpty").assertExists()
        assertEquals(0, GroupStore.groupById(group.id)!!.expenses.size)
    }
}
