package com.chase.challenge.schoolsapp.data

import androidx.annotation.Keep

@Keep
data class SchoolScoreListItem(
    override val dbn: String,
    override val num_of_sat_test_takers: String,
    override val sat_critical_reading_avg_score: String,
    override val sat_math_avg_score: String,
    override val sat_writing_avg_score: String,
    val school_name: String
) : SatScore
