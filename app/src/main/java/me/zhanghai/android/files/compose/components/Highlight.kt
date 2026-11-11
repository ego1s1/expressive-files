/*
 * Copyright (c) 2026 Expressive Files contributors
 * All Rights Reserved.
 */

package me.zhanghai.android.files.compose.components

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle

/**
 * Highlights every (non-overlapping, case-insensitive) occurrence of [query]
 * in [text] with [style], for search-result rows. Pure string logic so it
 * stays unit-testable without composition; callers memoize the result per
 * text/query pair instead of recomputing it on every recomposition.
 */
fun highlightMatches(text: String, query: String, style: SpanStyle): AnnotatedString {
    if (query.isEmpty()) {
        return AnnotatedString(text)
    }
    val builder = AnnotatedString.Builder(text)
    var index = text.indexOf(query, ignoreCase = true)
    while (index >= 0) {
        builder.addStyle(style, index, index + query.length)
        index = text.indexOf(query, index + query.length, ignoreCase = true)
    }
    return builder.toAnnotatedString()
}
