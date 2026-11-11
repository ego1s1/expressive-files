/*
 * Copyright (c) 2026 Expressive Files contributors
 * All Rights Reserved.
 */

package me.zhanghai.android.files.compose.state

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.exifinterface.media.ExifInterface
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
 * preview never holds a full-resolution bitmap in memory. The EXIF orientation
 * is honored (unlike a raw decode, phones store photos rotated with an
 * orientation flag). Returns null when the image cannot be decoded.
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
        val orientation = file.path.newInputStream().use { stream ->
            runCatching {
                ExifInterface(stream).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL
                )
            }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)
        }
        val options = BitmapFactory.Options().apply {
            inSampleSize = computeSampleSize(bounds.outWidth, bounds.outHeight)
        }
        val bitmap = file.path.newInputStream().use {
            BitmapFactory.decodeStream(it, null, options)
        } ?: return@runCatching null
        applyExifOrientation(bitmap, orientation)
    }.getOrNull()
}

/**
 * Power-of-two downsampling so neither dimension exceeds
 * [IMAGE_PREVIEW_MAX_DIMENSION]. Pure arithmetic so the memory bound stays
 * testable without a filesystem.
 */
fun computeSampleSize(width: Int, height: Int): Int {
    var sampleSize = 1
    while (width / sampleSize > IMAGE_PREVIEW_MAX_DIMENSION ||
        height / sampleSize > IMAGE_PREVIEW_MAX_DIMENSION
    ) {
        sampleSize *= 2
    }
    return sampleSize
}

/**
 * Applies an EXIF orientation flag to [bitmap], returning the original when no
 * transform is needed. Mirrors the platform viewer behavior (which applies
 * orientation on render) for viewers that draw the raw bitmap.
 */
fun applyExifOrientation(bitmap: Bitmap, orientation: Int): Bitmap {
    val matrix = Matrix()
    when (orientation) {
        ExifInterface.ORIENTATION_NORMAL,
        ExifInterface.ORIENTATION_UNDEFINED -> return bitmap
        ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.setScale(-1f, 1f)
        ExifInterface.ORIENTATION_ROTATE_180 -> matrix.setRotate(180f)
        ExifInterface.ORIENTATION_FLIP_VERTICAL -> {
            matrix.setRotate(180f)
            matrix.postScale(-1f, 1f)
        }
        ExifInterface.ORIENTATION_TRANSPOSE -> {
            matrix.setRotate(90f)
            matrix.postScale(-1f, 1f)
        }
        ExifInterface.ORIENTATION_ROTATE_90 -> matrix.setRotate(90f)
        ExifInterface.ORIENTATION_TRANSVERSE -> {
            matrix.setRotate(-90f)
            matrix.postScale(-1f, 1f)
        }
        ExifInterface.ORIENTATION_ROTATE_270 -> matrix.setRotate(-90f)
        else -> return bitmap
    }
    return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
}
