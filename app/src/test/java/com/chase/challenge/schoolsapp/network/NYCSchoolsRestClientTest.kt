package com.chase.challenge.schoolsapp.network

import com.chase.challenge.schoolsapp.TestData
import com.chase.challenge.schoolsapp.data.SchoolList
import com.chase.challenge.schoolsapp.data.SchoolListItem
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.MockitoAnnotations

class NYCSchoolsRestClientTest {

    @Mock
    private lateinit var nycSchoolsApi: NYCSchoolsApi

    private lateinit var nycSchoolsRestClient: NYCSchoolsRestClient

    @Before
    fun setup(){
        MockitoAnnotations.openMocks(this)
        nycSchoolsRestClient = NYCSchoolsRestClient()
        //Initializing mock object for cityOfNewYorkApi
        nycSchoolsRestClient.cityOfNewYorkApi = nycSchoolsApi
    }

    @Test
    fun testFetchSchoolsApi() = runBlocking{
        val schoolListItemOne = SchoolListItem(
            dbn = "21K728",
            school_name = "Liberation Diploma Plus High School",
            phone_number = "718-946-6812",
            website = "www.theclintonschool.net",
            overview_paragraph = "The mission of Liberation Diploma Plus High School",
        )
        val schoolListItemTwo = SchoolListItem(
            dbn = "21K729",
            school_name = "Liberation Diploma Plus High School",
            phone_number = "718-946-6812",
            website = "www.theclintonschool.net",
            overview_paragraph = "The mission of Liberation Diploma Plus High School",
        )
        val schoolList  = SchoolList()
        schoolList.add(schoolListItemOne)
        schoolList.add(schoolListItemTwo)

        //Mock the API Response
        Mockito.`when`(nycSchoolsApi.getListOfSchools()).thenReturn(schoolList)

        //Call API using test
        val result = nycSchoolsRestClient.getListOfSchools()

        Mockito.verify(nycSchoolsApi).getListOfSchools()

        assert(2 == result!!.size)
    }

    @Test
    fun testFetchSchoolScoresApi() = runBlocking {
        val scoreList = TestData.schoolScoreList(
            TestData.schoolScoreListItem(dbn = "21K728"),
        )
        Mockito.`when`(nycSchoolsApi.getScoreOfSchools()).thenReturn(scoreList)

        val result = nycSchoolsRestClient.getScoreOfSchools()

        Mockito.verify(nycSchoolsApi).getScoreOfSchools()
        assertEquals(1, result!!.size)
        assertEquals("21K728", result[0].dbn)
    }

    @Test
    fun `api calls return null when no api implementation is available`() = runBlocking {
        nycSchoolsRestClient.cityOfNewYorkApi = null

        assertNull(nycSchoolsRestClient.getListOfSchools())
        assertNull(nycSchoolsRestClient.getScoreOfSchools())
    }

    @Test
    fun `rest client creates a retrofit backed api by default`() {
        assertNotNull(NYCSchoolsRestClient().cityOfNewYorkApi)
    }

    @Test(expected = IllegalStateException::class)
    fun `getListOfSchools propagates api failures`() = runBlocking {
        Mockito.`when`(nycSchoolsApi.getListOfSchools()).thenThrow(IllegalStateException("boom"))

        nycSchoolsRestClient.getListOfSchools()
        Unit
    }
}
