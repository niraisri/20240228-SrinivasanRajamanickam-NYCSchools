package com.chase.challenge.schoolsapp.data

/**
 * School attributes shared by the schools API response and the merged model.
 */
interface School {
    val dbn: String
    val school_name: String
    val phone_number: String
    val overview_paragraph: String
    val website: String
}

/**
 * SAT score attributes shared by the scores API response and the merged model.
 */
interface SatScore {
    val dbn: String
    val num_of_sat_test_takers: String
    val sat_critical_reading_avg_score: String
    val sat_math_avg_score: String
    val sat_writing_avg_score: String
}

fun School.withScores(score: SatScore?): SchoolAndScoreListItem = SchoolAndScoreListItem(
    dbn = dbn,
    school_name = school_name,
    overview_paragraph = overview_paragraph,
    phone_number = phone_number,
    website = website,
    num_of_sat_test_takers = score?.num_of_sat_test_takers.orEmpty(),
    sat_critical_reading_avg_score = score?.sat_critical_reading_avg_score.orEmpty(),
    sat_math_avg_score = score?.sat_math_avg_score.orEmpty(),
    sat_writing_avg_score = score?.sat_writing_avg_score.orEmpty()
)
