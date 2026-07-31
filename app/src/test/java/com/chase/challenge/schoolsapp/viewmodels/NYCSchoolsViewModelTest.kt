package com.chase.challenge.schoolsapp.viewmodels

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.chase.challenge.schoolsapp.TestData
import com.chase.challenge.schoolsapp.network.NYCSchoolsApi
import com.chase.challenge.schoolsapp.network.NYCSchoolsRestClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.MockitoAnnotations

@OptIn(ExperimentalCoroutinesApi::class)
class NYCSchoolsViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @Mock
    private lateinit var nycSchoolsApi: NYCSchoolsApi

    private lateinit var restClient: NYCSchoolsRestClient
    private lateinit var viewModel: NYCSchoolsViewModel

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        Dispatchers.setMain(UnconfinedTestDispatcher())
        restClient = NYCSchoolsRestClient()
        restClient.cityOfNewYorkApi = nycSchoolsApi
        viewModel = NYCSchoolsViewModel(restClient)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `fetchListOfSchools publishes the fetched schools on live data`() = runTest {
        val schools = TestData.schoolList(
            TestData.schoolListItem(dbn = "21K728"),
            TestData.schoolListItem(dbn = "21K729"),
        )
        Mockito.`when`(nycSchoolsApi.getListOfSchools()).thenReturn(schools)

        viewModel.fetchListOfSchools()

        assertEquals(schools, viewModel.schoolListLiveData.value)
    }

    @Test
    fun `fetchSchoolScores publishes the fetched scores on live data`() = runTest {
        val scores = TestData.schoolScoreList(
            TestData.schoolScoreListItem(dbn = "21K728"),
        )
        Mockito.`when`(nycSchoolsApi.getScoreOfSchools()).thenReturn(scores)

        viewModel.fetchSchoolScores()

        assertEquals(scores, viewModel.schoolScoreLiveData.value)
    }

    @Test
    fun `mergeSchoolAndScores combines schools with their matching scores`() {
        viewModel.setSchoolsData(
            TestData.schoolList(
                TestData.schoolListItem(dbn = "21K728", schoolName = "Liberation"),
                TestData.schoolListItem(dbn = "21K729", schoolName = "Clinton"),
            )
        )

        val merged = viewModel.mergeSchoolAndScores(
            TestData.schoolScoreList(
                TestData.schoolScoreListItem(dbn = "21K729", math = "500", reading = "480", writing = "470"),
            )
        )

        assertEquals(1, merged.size)
        with(merged.first()) {
            assertEquals("21K729", dbn)
            assertEquals("Clinton", school_name)
            assertEquals("500", sat_math_avg_score)
            assertEquals("480", sat_critical_reading_avg_score)
            assertEquals("470", sat_writing_avg_score)
        }
    }

    @Test
    fun `mergeSchoolAndScores skips scores without a matching school`() {
        viewModel.setSchoolsData(TestData.schoolList(TestData.schoolListItem(dbn = "21K728")))

        val merged = viewModel.mergeSchoolAndScores(
            TestData.schoolScoreList(TestData.schoolScoreListItem(dbn = "unknown-dbn"))
        )

        assertTrue(merged.isEmpty())
    }

    @Test
    fun `mergeSchoolAndScores returns an empty list when there are no scores`() {
        viewModel.setSchoolsData(TestData.schoolList(TestData.schoolListItem()))

        assertTrue(viewModel.mergeSchoolAndScores(TestData.schoolScoreList()).isEmpty())
    }

    @Test
    fun `mergeSchoolAndScores returns an empty list when no schools have been set`() {
        val merged = viewModel.mergeSchoolAndScores(
            TestData.schoolScoreList(TestData.schoolScoreListItem())
        )

        assertTrue(merged.isEmpty())
    }

    @Test
    fun `getAdapter returns the same adapter instance`() {
        val adapter = viewModel.getAdapter()

        assertNotNull(adapter)
        assertSame(adapter, viewModel.getAdapter())
    }

    @Test
    fun `isConnectedToNetwork returns true for wifi, cellular and ethernet transports`() {
        listOf(
            NetworkCapabilities.TRANSPORT_WIFI,
            NetworkCapabilities.TRANSPORT_CELLULAR,
            NetworkCapabilities.TRANSPORT_ETHERNET,
        ).forEach { transport ->
            assertTrue(
                "expected transport $transport to be treated as connected",
                viewModel.isConnectedToNetwork(contextWithTransports(transport))
            )
        }
    }

    @Test
    fun `isConnectedToNetwork returns false for an unsupported transport`() {
        assertFalse(viewModel.isConnectedToNetwork(contextWithTransports(NetworkCapabilities.TRANSPORT_VPN)))
    }

    @Test
    fun `isConnectedToNetwork returns false when there are no network capabilities`() {
        assertFalse(viewModel.isConnectedToNetwork(contextWithTransports(null)))
    }

    private fun contextWithTransports(transport: Int?): Context {
        val context = Mockito.mock(Context::class.java)
        val connectivityManager = Mockito.mock(ConnectivityManager::class.java)
        val network = Mockito.mock(Network::class.java)
        Mockito.`when`(context.getSystemService(Context.CONNECTIVITY_SERVICE)).thenReturn(connectivityManager)
        Mockito.`when`(connectivityManager.activeNetwork).thenReturn(network)

        val capabilities = transport?.let {
            Mockito.mock(NetworkCapabilities::class.java).also { caps ->
                Mockito.`when`(caps.hasTransport(Mockito.anyInt())).thenReturn(false)
                Mockito.`when`(caps.hasTransport(it)).thenReturn(true)
            }
        }
        Mockito.`when`(connectivityManager.getNetworkCapabilities(network)).thenReturn(capabilities)
        return context
    }
}
