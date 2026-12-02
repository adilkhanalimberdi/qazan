package com.css216.qazan

import com.css216.qazan.data.model.MealSummary
import com.css216.qazan.ui.components.mealMeta
import org.junit.Assert.assertEquals
import org.junit.Test

class MealMetaTest {
    @Test
    fun areaAndCategoryAreSeparatedByDot() {
        assertEquals("French · Side", mealMeta(MealSummary("1", "Soup", null, "Side", "French")))
    }

    @Test
    fun missingValuesLeaveNoSeparator() {
        assertEquals("", mealMeta(MealSummary("1", "Soup", null)))
        assertEquals("Side", mealMeta(MealSummary("1", "Soup", null, "Side")))
    }
}
