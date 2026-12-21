package com.yousef.quran

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The page's type comes from one number: the reader's own setting, scaled up in landscape, with the line
 * height a multiple of it. Portrait must stay exactly what she picked.
 */
class PageTypeTest {

    @Test
    fun portraitKeepsTheChosenSize() {
        for (setting in listOf(20, 25, 27)) {
            assertEquals(setting.toFloat(), pageTextSize(setting, landscape = false), 0f)
        }
    }

    @Test
    fun landscapeIsThreeTenthsLarger() {
        assertEquals(26f, pageTextSize(20, landscape = true), 0.001f)
        assertEquals(32.5f, pageTextSize(25, landscape = true), 0.001f)
        assertEquals(35.1f, pageTextSize(27, landscape = true), 0.001f)
    }

    @Test
    fun lineSpacingIsARatioOfTheSizeAndWidensInLandscape() {
        assertEquals(1.72f, pageLineHeightEm(landscape = false), 0f)
        assertEquals(1.86f, pageLineHeightEm(landscape = true), 0f)
        val portraitGap = pageTextSize(25, landscape = false) * pageLineHeightEm(landscape = false)
        val landscapeGap = pageTextSize(25, landscape = true) * pageLineHeightEm(landscape = true)
        assertTrue("landscape lines sit further apart", landscapeGap > portraitGap)
        assertEquals(43f, portraitGap, 0.01f)
        assertEquals(60.45f, landscapeGap, 0.01f)
    }

    /**
     * The page keeps a real margin on each side in landscape, and portrait keeps exactly the margin it had. The landscape
     * margin is the rail's width plus 8dp, so the floating rail can never cover the text - and it is derived from
     * RAIL_WIDTH, so widening the rail widens the margin with it.
     */
    /**
     * The floating search box sits on the page's own margin in landscape, so it lines up with the page's text and clears
     * the rail; portrait keeps exactly the gutter it has today.
     */
    @Test
    fun searchBoxLinesUpWithThePageInLandscape() {
        assertEquals(16f, searchLayerInset(landscape = false).value, 0f)
        assertEquals(16f + pageSidePadding(landscape = true).value, searchLayerInset(landscape = true).value, 0.001f)
        assertEquals(104f, searchLayerInset(landscape = true).value, 0.001f)
        assertTrue("the box never runs under the rail", searchLayerInset(landscape = true) > RAIL_WIDTH + 16.dp)
    }

    @Test
    fun landscapeMarginIsWiderThanTheRail() {
        assertEquals(12f, pageSidePadding(landscape = false).value, 0f)
        assertTrue("landscape margin is wider than portrait's", pageSidePadding(landscape = true) > pageSidePadding(landscape = false))
        assertEquals(RAIL_WIDTH.value + 8f, pageSidePadding(landscape = true).value, 0.001f)
        assertTrue("the rail never reaches the text", pageSidePadding(landscape = true) > RAIL_WIDTH)
    }
}
