package com.example.nallanudi.utils

object Constants {
    const val PREF_NAME = "nalla_nudi_prefs"

    const val KEY_USER_NAME = "user_name"
    const val KEY_USER_EMAIL = "user_email"
    const val KEY_USER_PASSWORD = "user_password"
    const val KEY_IS_LOGGED_IN = "is_logged_in"
    const val KEY_THEME_DARK = "theme_dark"
    const val KEY_DB_SEEDED = "db_seeded"

    const val EXTRA_WORD_ID = "extra_word_id"
    const val MIN_SEARCH_QUERY_LENGTH = 2
    const val MAX_SEARCH_RESULTS = 40
    const val MAX_SECTION_RANDOM_WORDS = 10

    const val SUBJECT_ALL = "All"
    const val SUBJECT_SCIENCE = "Science"
    const val SUBJECT_MATHEMATICS = "Mathematics"
    const val SUBJECT_COMMERCE = "Commerce"
    const val SUBJECT_COMPUTER_SCIENCE = "Computer Science"

    val SUBJECTS = listOf(
        SUBJECT_ALL,
        SUBJECT_SCIENCE,
        SUBJECT_MATHEMATICS,
        SUBJECT_COMMERCE,
        SUBJECT_COMPUTER_SCIENCE
    )
}
