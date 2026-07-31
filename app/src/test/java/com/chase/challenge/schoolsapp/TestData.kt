package com.chase.challenge.schoolsapp

import com.chase.challenge.schoolsapp.data.SchoolAndScoreListItem
import com.chase.challenge.schoolsapp.data.SchoolList
import com.chase.challenge.schoolsapp.data.SchoolListItem
import com.chase.challenge.schoolsapp.data.SchoolScoreList
import com.chase.challenge.schoolsapp.data.SchoolScoreListItem

object TestData {

    fun schoolListItem(
        dbn: String = "21K728",
        schoolName: String = "Liberation Diploma Plus High School",
        phoneNumber: String = "718-946-6812",
        website: String = "www.theclintonschool.net",
        overview: String = "The mission of Liberation Diploma Plus High School",
    ) = SchoolListItem(
        school_name = schoolName,
        phone_number = phoneNumber,
        overview_paragraph = overview,
        dbn = dbn,
        website = website,
    )

    fun schoolScoreListItem(
        dbn: String = "21K728",
        schoolName: String = "Liberation Diploma Plus High School",
        testTakers: String = "29",
        reading: String = "355",
        math: String = "404",
        writing: String = "363",
    ) = SchoolScoreListItem(
        dbn = dbn,
        num_of_sat_test_takers = testTakers,
        sat_critical_reading_avg_score = reading,
        sat_math_avg_score = math,
        sat_writing_avg_score = writing,
        school_name = schoolName,
    )

    fun schoolAndScoreListItem(dbn: String = "21K728") = SchoolAndScoreListItem(
        school_name = "Liberation Diploma Plus High School",
        phone_number = "718-946-6812",
        overview_paragraph = "The mission of Liberation Diploma Plus High School",
        dbn = dbn,
        website = "www.theclintonschool.net",
        num_of_sat_test_takers = "29",
        sat_critical_reading_avg_score = "355",
        sat_math_avg_score = "404",
        sat_writing_avg_score = "363",
    )

    fun schoolList(vararg items: SchoolListItem) = SchoolList().apply { addAll(items) }

    fun schoolScoreList(vararg items: SchoolScoreListItem) = SchoolScoreList().apply { addAll(items) }
}
