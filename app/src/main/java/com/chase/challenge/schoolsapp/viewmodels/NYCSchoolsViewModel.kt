package com.chase.challenge.schoolsapp.viewmodels

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chase.challenge.schoolsapp.network.NYCSchoolsRestClient
import com.chase.challenge.schoolsapp.adapter.SchoolsListItemAdapter
import com.chase.challenge.schoolsapp.data.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.io.IOException

enum class SchoolsRequest { SCHOOL_LIST, SCHOOL_SCORES }

data class SchoolsError(val request: SchoolsRequest, val isNetworkError: Boolean, val cause: Throwable)

class NYCSchoolsViewModel (private val nycRestClient: NYCSchoolsRestClient) : ViewModel() {
    private val TAG = "NYCSchoolsViewModel"

    private val _schoolListLiveData = MutableLiveData<SchoolList>()
    val schoolListLiveData: LiveData<SchoolList> get() = _schoolListLiveData

    private val _schoolScoreLiveData = MutableLiveData<SchoolScoreList>()
    val schoolScoreLiveData: LiveData<SchoolScoreList> get() = _schoolScoreLiveData

    private val _errorLiveData = MutableLiveData<SchoolsError>()
    val errorLiveData: LiveData<SchoolsError> get() = _errorLiveData

    private var dataAdapter: SchoolsListItemAdapter = SchoolsListItemAdapter()

    private var schoolList  = SchoolList()

    fun getAdapter(): SchoolsListItemAdapter {
        return dataAdapter
    }

    fun setSchoolsData(data: SchoolList){
        this.schoolList = data
    }

    fun setAdapterData(data: SchoolAndScoreList){
        dataAdapter.setData(data)
        dataAdapter.notifyDataSetChanged()
    }

    fun fetchListOfSchools() {
        viewModelScope.launch {
            try {
                _schoolListLiveData.value = nycRestClient.getListOfSchools()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                publishError(SchoolsRequest.SCHOOL_LIST, e)
            }
        }
    }

    fun fetchSchoolScores() {
        viewModelScope.launch {
            try {
                _schoolScoreLiveData.value = nycRestClient.getScoreOfSchools()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                publishError(SchoolsRequest.SCHOOL_SCORES, e)
            }
        }
    }

    private fun publishError(request: SchoolsRequest, cause: Throwable) {
        Log.e(TAG, "Request $request failed", cause)
        _errorLiveData.value = SchoolsError(request, cause is IOException, cause)
    }

    fun mergeSchoolAndScores(schoolScoreList: SchoolScoreList): SchoolAndScoreList {
        val results = SchoolAndScoreList()
        val schoolsById: Map<String, SchoolListItem> = schoolList.associateBy { it.dbn }
        for (item in schoolScoreList) {
            if(schoolsById[item.dbn] != null){
                schoolsById[item.dbn]?.let { createSchoolAndScoreListItem(it, item) }?.let { results.add(it) }
            }
        }
        return results
    }

    private fun createSchoolAndScoreListItem(nycSchool: SchoolListItem, satScore: SchoolScoreListItem?): SchoolAndScoreListItem = SchoolAndScoreListItem(
        dbn = nycSchool.dbn.orEmpty(),
        school_name = nycSchool.school_name.orEmpty(),
        overview_paragraph = nycSchool.overview_paragraph.orEmpty(),
        phone_number = nycSchool.phone_number.orEmpty(),
        website = nycSchool.website.orEmpty(),
        num_of_sat_test_takers = satScore?.num_of_sat_test_takers.orEmpty(),
        sat_critical_reading_avg_score = satScore?.sat_critical_reading_avg_score.orEmpty(),
        sat_math_avg_score = satScore?.sat_math_avg_score.orEmpty(),
        sat_writing_avg_score = satScore?.sat_writing_avg_score.orEmpty()
    )

    fun isConnectedToNetwork(context: Context): Boolean {
        val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return false
        val capabilities =
            connectivityManager.getNetworkCapabilities(connectivityManager.activeNetwork)
                ?: return false
        return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
                || capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                || capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
    }
}
