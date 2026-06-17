package com.smartexpense

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.smartexpense.data.local.ExpenseDao
import com.smartexpense.data.local.ExpenseEntity
import com.smartexpense.data.local.SmartExpenseDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ExpenseDaoTest {

    private lateinit var database: SmartExpenseDatabase
    private lateinit var dao: ExpenseDao

    private fun entity(title: String, merchant: String, category: String = "Food") = ExpenseEntity(
        title = title, amount = 100.0, category = category,
        merchant = merchant, date = 0, note = "", createdAt = 0
    )

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            SmartExpenseDatabase::class.java
        ).allowMainThreadQueries().build()
        dao = database.expenseDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun insertAndReadBack() = runTest {
        val id = dao.insert(entity("Lunch", "Swiggy"))
        val loaded = dao.getExpenseById(id)
        assertEquals("Lunch", loaded?.title)
    }

    @Test
    fun searchMatchesMerchant() = runTest {
        dao.insert(entity("Ride", "Uber"))
        dao.insert(entity("Food", "Swiggy"))
        val results = dao.searchExpenses("uber").first()
        assertEquals(1, results.size)
        assertEquals("Uber", results.first().merchant)
    }

    @Test
    fun deleteRemovesRow() = runTest {
        val id = dao.insert(entity("Temp", "Store"))
        val saved = dao.getExpenseById(id)!!
        dao.delete(saved)
        assertNull(dao.getExpenseById(id))
    }
}
