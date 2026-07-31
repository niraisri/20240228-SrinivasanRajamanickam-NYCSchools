package com.chase.challenge.schoolsapp.viewmodels

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.chase.challenge.schoolsapp.network.NYCSchoolsRestClient
import com.chase.challenge.schoolsapp.adapter.SchoolsListItemAdapter
import com.chase.challenge.schoolsapp.data.*
import com.chase.challenge.schoolsapp.util.isConnectedToNetwork
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.lang.Exception

class NYCSchoolsViewModel (private val nycRestClient: NYCSchoolsRestClient) : ViewModel() {
    private val _schoolListLiveData = MutableLiveData<SchoolList>()
    val schoolListLiveData: LiveData<SchoolList> get() = _schoolListLiveData

    private val _schoolScoreLiveData = MutableLiveData<SchoolScoreList>()
    val schoolScoreLiveData: LiveData<SchoolScoreList> get() = _schoolScoreLiveData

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
        fetchInto(_schoolListLiveData) { nycRestClient.getListOfSchools() }
    }

    fun fetchSchoolScores() {
        fetchInto(_schoolScoreLiveData) { nycRestClient.getScoreOfSchools() }
    }

    private fun <T> fetchInto(liveData: MutableLiveData<T>, apiCall: suspend () -> T?) {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val response = apiCall()
                withContext(Dispatchers.Main) {
                    liveData.value = response
                }
            } catch (e: Exception) {
                throw SocketTimeoutException("API call timed out")
            }
        }
    }

    fun mergeSchoolAndScores(schoolScoreList: SchoolScoreList): SchoolAndScoreList {
        val results = SchoolAndScoreList()
        val schoolsById: Map<String, SchoolListItem> = schoolList.associateBy { it.dbn }
        for (item in schoolScoreList) {
            schoolsById[item.dbn]?.let { results.add(it.withScores(item)) }
        }
        return results
    }

    fun isConnectedToNetwork(context: Context): Boolean = context.isConnectedToNetwork()
}

class SocketTimeoutException(message: String) : Exception(message)
