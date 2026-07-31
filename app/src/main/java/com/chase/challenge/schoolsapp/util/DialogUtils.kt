package com.chase.challenge.schoolsapp.util

import android.app.AlertDialog
import android.content.Context

fun Context.showAlertDialog(
    title: String,
    message: String,
    positiveButtonTextResId: Int = android.R.string.ok,
    onPositiveClick: () -> Unit = {}
) {
    AlertDialog.Builder(this)
        .setTitle(title)
        .setMessage(message)
        .setPositiveButton(positiveButtonTextResId) { dialog, _ ->
            dialog.dismiss()
            onPositiveClick()
        }
        .create()
        .show()
}
