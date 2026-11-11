/*
 * Copyright (c) 2026 Expressive Files contributors
 * All Rights Reserved.
 */

package me.zhanghai.android.files.compose.state

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import kotlinx.coroutines.withContext
import me.zhanghai.android.files.file.FileItem
import me.zhanghai.android.files.provider.common.newInputStream
import me.zhanghai.android.files.util.CoroutineDispatchers

/** Text files larger than this are not loaded into the Compose editor. */
const val MAX_TEXT_FILE_SIZE_BYTES = 1024L * 1024L

/** Maximum preview dimension so large photos are downsampled instead of decoded at full size. */
const val IMAGE_PREVIEW_MAX_DIMENSION = 2048

/**
 * Reads [file] as UTF-8 text on [dispatchers.io]. Returns null when the file is
 * too large or cannot be read, so callers render loading/empty states instead.
 */
suspend fun loadTextFileContent(
    file: FileItem,
    dispatchers: CoroutineDispatchers = CoroutineDispatchers()
): String? = withContext(dispatchers.io) {
    runCatching {
        if (file.attributes.size() > MAX_TEXT_FILE_SIZE_BYTES) {
            null
        } else {
            file.path.newInputStream().use { stream ->
                stream.readBytes().toString(Charsets.UTF_8)
            }
        }
    }.getOrNull()
}

/**
 * Decodes [file] with `inSampleSize` downsampling on [dispatchers.io] so the
 * preview never holds a full-resolution bitmap in memory. Returns null when the
 * image cannot be decoded.
 */
suspend fun decodeBoundedBitmap(
    file: FileItem,
    dispatchers: CoroutineDispatchers = CoroutineDispatchers()
): Bitmap? = withContext(dispatchers.io) {
    runCatching {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        file.path.newInputStream().use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            return@runCatching null
        }
        var sampleSize = 1
        while (bounds.outWidth / sampleSize > IMAGE_PREVIEW_MAX_DIMENSION ||
            bounds.outHeight / sampleSize > IMAGE_PREVIEW_MAX_DIMENSION
        ) {
            sampleSize *= 2
        }
        val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        file.path.newInputStream().use { BitmapFactory.decodeStream(it, null, options) }
    }.getOrNull()
}
