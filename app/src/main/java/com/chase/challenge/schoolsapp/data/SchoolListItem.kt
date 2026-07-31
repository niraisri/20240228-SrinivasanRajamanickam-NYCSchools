package com.chase.challenge.schoolsapp.data

import androidx.annotation.Keep

@Keep
data class SchoolListItem(
    override val school_name: String,
    override val phone_number: String,
    override val overview_paragraph: String,
    override val dbn: String,
    override val website: String,
) : School
