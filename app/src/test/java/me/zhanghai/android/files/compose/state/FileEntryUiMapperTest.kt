/*
 * Copyright (c) 2026 Expressive Files contributors
 * All Rights Reserved.
 */

package me.zhanghai.android.files.compose.state

import androidx.test.core.app.ApplicationProvider
import java.text.Collator
import me.zhanghai.android.files.file.FileItem
import me.zhanghai.android.files.file.MimeType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Thumbnail-key wiring guards (Compose thumbnail P0 slice). The mapper must
 * populate `thumbnailKey` when the caller reports thumbnail support so
 * `FileEntryIcon` can load it with Coil, and leave it null otherwise so the
 * file-type icon renders exactly as before.
 *
 * The support predicate is injected because the real
 * `FileItem.supportsThumbnail` reads the Settings backend, which cannot
 * initialize on the JVM (it needs the device filesystem provider); the
 * production overload passes the real predicate through. Uses shared fakes.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class FileEntryUiMapperTest {

    private val context get() = ApplicationProvider.getApplicationContext<android.content.Context>()

    private fun fileItem(): FileItem = FileItem(
        path = FakeTestPath("/note.jpg"),
        nameCollationKey = Collator.getInstance().getCollationKey("note.jpg"),
        attributesNoFollowLinks = FakeTestAttrs(100),
        symbolicLinkTarget = null,
        symbolicLinkTargetAttributes = null,
        isHidden = false,
        mimeType = MimeType("image/jpeg")
    )

    @Test
    fun supportedEntry_populatesThumbnailKey() {
        val entry = fileItem().toFileEntryUi(context, false, supportsThumbnail = true)

        assertEquals("/note.jpg", entry.thumbnailKey)
    }

    @Test
    fun unsupportedEntry_leavesThumbnailKeyNull() {
        val entry = fileItem().toFileEntryUi(context, false, supportsThumbnail = false)

        assertNull(entry.thumbnailKey)
    }
}
