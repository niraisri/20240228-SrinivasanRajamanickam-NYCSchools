package com.chase.challenge.schoolsapp.viewmodels

import androidx.lifecycle.ViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Test

class NYCSchoolsViewModelFactoryTest {

    private val factory = NYCSchoolsViewModelFactory()

    @Test
    fun `create returns a NYCSchoolsViewModel`() {
        val viewModel: ViewModel = factory.create(NYCSchoolsViewModel::class.java)

        assertEquals(NYCSchoolsViewModel::class.java, viewModel.javaClass)
    }

    @Test
    fun `create returns a new instance on every call`() {
        assertNotSame(
            factory.create(NYCSchoolsViewModel::class.java),
            factory.create(NYCSchoolsViewModel::class.java)
        )
    }
}
