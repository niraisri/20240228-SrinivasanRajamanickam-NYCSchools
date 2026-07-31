package com.chase.challenge.schoolsapp.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities

private val INTERNET_TRANSPORTS = intArrayOf(
    NetworkCapabilities.TRANSPORT_CELLULAR,
    NetworkCapabilities.TRANSPORT_WIFI,
    NetworkCapabilities.TRANSPORT_ETHERNET
)

fun Context.isConnectedToNetwork(): Boolean {
    val connectivityManager =
        getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
    val capabilities =
        connectivityManager.getNetworkCapabilities(connectivityManager.activeNetwork) ?: return false
    return INTERNET_TRANSPORTS.any { capabilities.hasTransport(it) }
}
