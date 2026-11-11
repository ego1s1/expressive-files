/*
 * Copyright (c) 2026 Expressive Files contributors
 * All Rights Reserved.
 */

package me.zhanghai.android.files.compose.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Verifies that the theme settings actually reach MaterialTheme.colorScheme. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ThemeComposeTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun trueBlackTheme_usesBlackSurfaces() {
        composeRule.setContent {
            ExpressiveFilesTheme(
                darkTheme = true,
                dynamicColor = false,
                blackTheme = true
            ) {
                assertEquals(Color.Black, MaterialTheme.colorScheme.surface)
                assertEquals(Color.Black, MaterialTheme.colorScheme.surfaceContainerLowest)
                assertEquals(Color(0xFF0F0F0F), MaterialTheme.colorScheme.surfaceContainerLow)
                assertEquals(Color(0xFF1A1A1A), MaterialTheme.colorScheme.surfaceContainer)
                assertEquals(Color(0xFF252525), MaterialTheme.colorScheme.surfaceContainerHigh)
                assertEquals(Color(0xFF303030), MaterialTheme.colorScheme.surfaceContainerHighest)
            }
        }
    }

    @Test
    fun trueBlackTheme_containerRampIsOrdered() {
        composeRule.setContent {
            ExpressiveFilesTheme(
                darkTheme = true,
                dynamicColor = false,
                blackTheme = true
            ) {
                val scheme = MaterialTheme.colorScheme
                fun luminance(color: Color): Double {
                    fun channel(v: Float): Double {
                        val s = v.toDouble()
                        return if (s <= 0.03928) s / 12.92 else Math.pow((s + 0.055) / 1.055, 2.4)
                    }
                    return 0.2126 * channel(color.red) +
                        0.7152 * channel(color.green) +
                        0.0722 * channel(color.blue)
                }
                fun contrast(a: Color, b: Color): Double {
                    val l1 = luminance(a)
                    val l2 = luminance(b)
                    return (maxOf(l1, l2) + 0.05) / (minOf(l1, l2) + 0.05)
                }
                val low = scheme.surfaceContainerLow
                val container = scheme.surfaceContainer
                val high = scheme.surfaceContainerHigh
                val highest = scheme.surfaceContainerHighest
                assert(luminance(low) < luminance(container))
                assert(luminance(container) < luminance(high))
                assert(luminance(high) < luminance(highest))
                // Key regression guard: sheet header/track (container) on sheet
                // (high) must stay visibly separated. True black cannot reach
                // 1.5:1 here; guard the raised floor instead of the old ~1.08:1.
                assert(contrast(container, high) >= 1.12)
            }
        }
    }

    @Test
    fun standardDarkTheme_keepsTonalSurface() {
        composeRule.setContent {
            ExpressiveFilesTheme(
                darkTheme = true,
                dynamicColor = false,
                blackTheme = false
            ) {
                assertEquals(ExpressiveDarkColorScheme.surface, MaterialTheme.colorScheme.surface)
            }
        }
    }
}
