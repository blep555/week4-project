package com.mse.expensesplit

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mse.expensesplit.data.GroupStore
import com.mse.expensesplit.ui.screens.GroupScreen
import com.mse.expensesplit.ui.theme.ExpenseSplitTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class IncompleteExpenseTest {
    @get:Rule val rule = createComposeRule()

    @Test
    fun blankExpense_showsAllErrorsAndLeavesReceiptEmpty() {
        val group = GroupStore.createGroup("Workshop")
        GroupStore.addMember(group.id, "Sara")
        rule.setContent { ExpenseSplitTheme { GroupScreen(group.id) } }

        rule.onNodeWithTag("saveExpense").performScrollTo().performClick()
        listOf("titleError", "amountError", "payerError", "participantsError", "receiptEmpty").forEach {
            rule.onNodeWithTag(it).performScrollTo().assertIsDisplayed()
        }
        rule.onNodeWithTag("receiptRow").assertDoesNotExist()
        rule.runOnIdle { assertTrue(GroupStore.groupById(group.id)!!.expenses.isEmpty()) }
    }
}
