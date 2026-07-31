package com.chase.challenge.schoolsapp.data

import com.chase.challenge.schoolsapp.TestData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class SchoolDataTest {

    @Test
    fun `school list items with the same values are equal`() {
        assertEquals(TestData.schoolListItem(), TestData.schoolListItem())
        assertEquals(TestData.schoolListItem().hashCode(), TestData.schoolListItem().hashCode())
        assertNotEquals(TestData.schoolListItem(), TestData.schoolListItem(dbn = "other"))
    }

    @Test
    fun `school score list items with the same values are equal`() {
        assertEquals(TestData.schoolScoreListItem(), TestData.schoolScoreListItem())
        assertNotEquals(TestData.schoolScoreListItem(), TestData.schoolScoreListItem(math = "800"))
    }

    @Test
    fun `school and score list item exposes mutable score fields`() {
        val item = TestData.schoolAndScoreListItem()

        item.sat_math_avg_score = "800"

        assertEquals("800", item.sat_math_avg_score)
        assertEquals("21K728", item.dbn)
    }

    @Test
    fun `school and score list item copy overrides only the requested field`() {
        val item = TestData.schoolAndScoreListItem()

        val copy = item.copy(dbn = "21K729")

        assertEquals("21K729", copy.dbn)
        assertEquals(item.school_name, copy.school_name)
        assertEquals(item.sat_math_avg_score, copy.sat_math_avg_score)
    }

    @Test
    fun `list wrappers behave like array lists of their items`() {
        val schools = SchoolList().apply { add(TestData.schoolListItem()) }
        val scores = SchoolScoreList().apply { add(TestData.schoolScoreListItem()) }
        val schoolsAndScores = SchoolAndScoreList().apply { add(TestData.schoolAndScoreListItem()) }

        assertEquals(1, schools.size)
        assertEquals(1, scores.size)
        assertEquals(1, schoolsAndScores.size)
        assertEquals("21K728", schools[0].dbn)
        assertEquals("21K728", scores[0].dbn)
        assertEquals("21K728", schoolsAndScores[0].dbn)
    }
}
