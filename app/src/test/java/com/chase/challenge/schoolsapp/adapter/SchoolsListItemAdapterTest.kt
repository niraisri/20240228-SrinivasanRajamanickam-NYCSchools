package com.chase.challenge.schoolsapp.adapter

import com.chase.challenge.schoolsapp.TestData
import com.chase.challenge.schoolsapp.data.SchoolAndScoreList
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SchoolsListItemAdapterTest {

    private lateinit var adapter: SchoolsListItemAdapter

    @Before
    fun setup() {
        adapter = SchoolsListItemAdapter()
    }

    @Test
    fun `adapter starts empty`() {
        assertEquals(0, adapter.itemCount)
        assertTrue(adapter.items.isEmpty())
    }

    @Test
    fun `setData replaces the items and updates the item count`() {
        val data = SchoolAndScoreList().apply {
            add(TestData.schoolAndScoreListItem(dbn = "21K728"))
            add(TestData.schoolAndScoreListItem(dbn = "21K729"))
        }

        adapter.setData(data)

        assertEquals(2, adapter.itemCount)
        assertEquals("21K729", adapter.items[1].dbn)
    }

    @Test
    fun `getItemViewType is the item position`() {
        adapter.setData(
            SchoolAndScoreList().apply {
                add(TestData.schoolAndScoreListItem(dbn = "21K728"))
                add(TestData.schoolAndScoreListItem(dbn = "21K729"))
            }
        )

        assertEquals(0, adapter.getItemViewType(0))
        assertEquals(1, adapter.getItemViewType(1))
    }
}
