package com.example.todoapplication.ui.navigation

import androidx.annotation.StringRes
import com.example.todoapplication.R

enum class SortOption(@StringRes val labelRes: Int) {
    NEWEST_FIRST(R.string.sort_newest),
    OLDEST_FIRST(R.string.sort_oldest),
    TITLE_AZ(R.string.sort_title_az),
    PRIORITY_HIGH_FIRST(R.string.sort_priority_high)
}
