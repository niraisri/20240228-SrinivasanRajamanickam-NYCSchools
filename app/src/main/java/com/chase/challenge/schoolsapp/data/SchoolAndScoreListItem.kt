package com.chase.challenge.schoolsapp.data

import androidx.annotation.Keep

@Keep
data class SchoolAndScoreListItem(
    override val school_name: String,
    override val phone_number: String,
    override val overview_paragraph: String,
    override val dbn: String,
    override val website: String,
    override var num_of_sat_test_takers: String,
    override var sat_critical_reading_avg_score: String,
    override var sat_math_avg_score: String,
    override var sat_writing_avg_score: String,
) : School, SatScore
