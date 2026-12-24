package com.example.financial.presentation.screen.reports

import com.example.financial.domain.model.Transaction
import com.example.financial.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test
import java.util.Calendar

class ReportSummaryTest {
    @Test
    fun filtersTransactionsByCutoffAndExcludesBudgetTransactions() {
        val transactions = listOf(
            Transaction(
                id = "included",
                type = TransactionType.EXPENSE,
                fromAccountId = "account",
                amount = 5.0,
                date = 200,
                budgetId = null
            ),
            Transaction(
                id = "too-old",
                type = TransactionType.EXPENSE,
                fromAccountId = "account",
                amount = 10.0,
                date = 99
            ),
            Transaction(
                id = "budget",
                type = TransactionType.EXPENSE,
                fromAccountId = "account",
                amount = 20.0,
                date = 200,
                budgetId = "budget"
            )
        )

        assertEquals(
            listOf("included"),
            filterReportTransactions(transactions, cutoffMillis = 100).map { it.id }
        )
    }

    @Test
    fun aggregatesTotalsAndExpenseCategories() {
        val summary = aggregateReportTransactions(
            listOf(
                Transaction(
                    id = "income",
                    type = TransactionType.INCOME,
                    fromAccountId = "account",
                    amount = 100.0
                ),
                Transaction(
                    id = "food",
                    type = TransactionType.EXPENSE,
                    fromAccountId = "account",
                    amount = 40.0,
                    categoryId = "Food"
                ),
                Transaction(
                    id = "rent",
                    type = TransactionType.EXPENSE,
                    fromAccountId = "account",
                    amount = 50.0,
                    payee = "Rent"
                ),
                Transaction(
                    id = "utilities",
                    type = TransactionType.EXPENSE,
                    fromAccountId = "account",
                    amount = 10.0,
                    description = "Utilities"
                ),
                Transaction(
                    id = "transfer",
                    type = TransactionType.TRANSFER,
                    fromAccountId = "account",
                    amount = 999.0
                )
            )
        )

        assertEquals(100.0, summary.income, 0.0)
        assertEquals(100.0, summary.expense, 0.0)
        assertEquals(listOf("Rent", "Food", "Utilities"), summary.categoryExpenses.map { it.key })
        assertEquals(listOf(50f, 40f, 10f), summary.categoryExpenses.map { it.value })
    }

    @Test
    fun accumulatesCategoryAmountsAsDoubleBeforeConvertingForDisplay() {
        val transactions = List(1_000) { index ->
            Transaction(
                id = "small-expense-$index",
                type = TransactionType.EXPENSE,
                fromAccountId = "account",
                amount = 0.01,
                categoryId = "Food"
            )
        }

        val summary = aggregateReportTransactions(transactions)

        assertEquals(10.0f, summary.categoryExpenses.single().value, 0.0f)
    }

    @Test
    fun reportDataCacheReturnsEntryOnlyForSameTransactionsSnapshot() {
        val cache = ReportDataCache<Long>()
        val transactions = listOf(
            Transaction(id = "a", type = TransactionType.INCOME, fromAccountId = "x", amount = 1.0)
        )
        assertNull(cache.get(transactions, 0L))
        val value = transactions to aggregateReportTransactions(transactions)
        cache.put(0L, value)
        assertSame(value, cache.get(transactions, 0L))
        assertNull(cache.get(transactions.toList(), 0L))
    }

    @Test
    fun reportDataCacheEvictsLeastRecentlyUsedEntry() {
        val cache = ReportDataCache<Long>(maxEntries = 2)
        val transactions = emptyList<Transaction>()
        cache.get(transactions, 0L)
        val summary = aggregateReportTransactions(transactions)
        cache.put(1L, transactions to summary)
        cache.put(2L, transactions to summary)
        cache.get(transactions, 1L)
        cache.put(3L, transactions to summary)
        assertNull(cache.get(transactions, 2L))
        assertSame(summary, cache.get(transactions, 1L)?.second)
    }

    @Test
    fun monthlyCashflowKeepsLatestMonthsInChronologicalOrder() {
        // Newest first, as the DAO returns them: Dec 2026 back to Dec 2024.
        val transactions = (0 until 25).map { monthsAgo ->
            monthTransaction(2026, Calendar.DECEMBER - monthsAgo, TransactionType.INCOME, 1.0)
        }
        val expected = (Calendar.JULY..Calendar.DECEMBER).map { 2026 * 12 + it }

        assertEquals(expected, recentMonthlyCashflow(transactions).map { it.monthKey })
        assertEquals(expected, recentMonthlyCashflow(transactions.reversed()).map { it.monthKey })
    }

    @Test
    fun monthlyCashflowSeparatesYearsAndIgnoresTransfers() {
        val months = recentMonthlyCashflow(
            listOf(
                monthTransaction(2026, Calendar.JANUARY, TransactionType.INCOME, 30.0),
                monthTransaction(2026, Calendar.JANUARY, TransactionType.TRANSFER, 999.0),
                monthTransaction(2025, Calendar.DECEMBER, TransactionType.EXPENSE, 20.0),
                monthTransaction(2025, Calendar.JANUARY, TransactionType.INCOME, 10.0)
            )
        )

        assertEquals(
            listOf(
                MonthCashflow(2025 * 12, 10f, 0f),
                MonthCashflow(2025 * 12 + 11, 0f, 20f),
                MonthCashflow(2026 * 12, 30f, 0f)
            ),
            months
        )
        assertEquals(emptyList<MonthCashflow>(), recentMonthlyCashflow(emptyList()))
    }

    @Test
    fun downsampledTrendKeepsEndpointsAndExtremes() {
        // A long flat series with one short peak and one short trough between the sampled positions.
        val values = MutableList(10_000) { it / 10_000f }
        values[4_321] = 500f
        values[7_654] = -500f

        val sampled = downsampleMinMax(values)

        assertEquals(MAX_TREND_POINTS, sampled.size)
        assertEquals(values.first(), sampled.first())
        assertEquals(values.last(), sampled.last())
        assertEquals(500f, sampled.max())
        assertEquals(-500f, sampled.min())
        assertEquals(true, sampled.indexOf(500f) < sampled.indexOf(-500f))
    }

    @Test
    fun shortTrendIsNotDownsampled() {
        val values = List(MAX_TREND_POINTS) { it.toFloat() }
        assertSame(values, downsampleMinMax(values))
        assertEquals(MAX_TREND_POINTS, downsampleMinMax(values + 1f).size)
    }

    @Test
    fun categorySlicesStayWithinSevenAndKeepTheTotal() {
        fun entries(count: Int) = List(count) { java.util.AbstractMap.SimpleImmutableEntry("c$it", (count - it).toFloat()) }

        assertEquals(7, categorySlices(entries(7)).size)
        assertEquals("c6", categorySlices(entries(7)).last().key)
        val slices = categorySlices(entries(10))
        assertEquals(MAX_CATEGORY_SLICES, slices.size)
        assertEquals("Other", slices.last().key)
        assertEquals(entries(10).sumOf { it.value.toDouble() }, slices.sumOf { it.value.toDouble() }, 0.001)
    }

    private fun monthTransaction(year: Int, month: Int, type: TransactionType, amount: Double) =
        Transaction(
            id = "$year-$month-$type",
            type = type,
            fromAccountId = "account",
            amount = amount,
            date = Calendar.getInstance().apply {
                clear()
                set(year, month, 15)
            }.timeInMillis
        )
}
