/*
 * Copyright (c) 2026 Expressive Files contributors
 * All Rights Reserved.
 */

package me.zhanghai.android.files.compose.state

import java8.nio.file.Path
import java8.nio.file.WatchEvent
import java8.nio.file.WatchKey
import java8.nio.file.WatchService
import java8.nio.file.attribute.BasicFileAttributes
import java8.nio.file.attribute.FileTime
import java.text.Collator
import kotlinx.coroutines.test.runTest
import me.zhanghai.android.files.file.FileItem
import me.zhanghai.android.files.file.MimeType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Failure-contract guards for the extracted Compose IO helpers (non-VM
 * dispatcher P0 slice). The shell used to inline `withContext(Dispatchers.IO)`
 * reads; the helpers centralize the size caps and the null-on-failure contract
 * so the UI renders loading/empty states instead of crashing.
 *
 * Uses fakes because the `java8.nio` backport requires an installed filesystem
 * provider, which is only available on a device.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class FileContentLoaderTest {

    @Test
    fun limits_matchDocumentedCaps() {
        assertEquals(1024L * 1024L, MAX_TEXT_FILE_SIZE_BYTES)
        assertEquals(2048, IMAGE_PREVIEW_MAX_DIMENSION)
    }

    @Test
    fun loadText_returnsNullWhenTooLarge() = runTest {
        val file = fileItem(size = MAX_TEXT_FILE_SIZE_BYTES + 1)
        assertNull(loadTextFileContent(file))
    }

    @Test
    fun loadText_returnsNullWhenUnreadable() = runTest {
        val file = fileItem(size = 100)
        assertNull(loadTextFileContent(file))
    }

    @Test
    fun decodeBoundedBitmap_returnsNullWhenUndecodable() = runTest {
        val file = fileItem(size = 100)
        assertNull(decodeBoundedBitmap(file))
    }

    private fun fileItem(size: Long): FileItem = FileItem(
        path = FakePath("/note.txt"),
        nameCollationKey = Collator.getInstance().getCollationKey("note.txt"),
        attributesNoFollowLinks = FakeAttrs(size),
        symbolicLinkTarget = null,
        symbolicLinkTargetAttributes = null,
        isHidden = false,
        mimeType = MimeType("text/plain")
    )

    private class FakeAttrs(private val size: Long) : BasicFileAttributes {
        override fun lastModifiedTime(): FileTime = FileTime.fromMillis(0)
        override fun lastAccessTime(): FileTime = FileTime.fromMillis(0)
        override fun creationTime(): FileTime = FileTime.fromMillis(0)
        override fun isRegularFile(): Boolean = true
        override fun isDirectory(): Boolean = false
        override fun isSymbolicLink(): Boolean = false
        override fun isOther(): Boolean = false
        override fun size(): Long = size
        override fun fileKey(): Any? = null
    }

    private class FakePath(private val value: String) : Path {
        override fun getFileSystem(): java8.nio.file.FileSystem =
            throw UnsupportedOperationException()

        override fun isAbsolute(): Boolean = value.startsWith("/")

        override fun getRoot(): Path? = if (isAbsolute()) FakePath("/") else null

        override fun getFileName(): Path? =
            value.substringAfterLast('/').takeIf { it.isNotEmpty() }?.let(::FakePath)

        override fun getParent(): Path? =
            value.substringBeforeLast('/', "").takeIf { it.isNotEmpty() }?.let(::FakePath)

        override fun getNameCount(): Int = 0

        override fun getName(index: Int): Path = throw UnsupportedOperationException()

        override fun subpath(beginIndex: Int, endIndex: Int): Path =
            throw UnsupportedOperationException()

        override fun startsWith(other: Path): Boolean = false

        override fun startsWith(other: String): Boolean = value.startsWith(other)

        override fun endsWith(other: Path): Boolean = false

        override fun endsWith(other: String): Boolean = value.endsWith(other)

        override fun normalize(): Path = this

        override fun resolve(other: Path): Path = throw UnsupportedOperationException()

        override fun resolve(other: String): Path = throw UnsupportedOperationException()

        override fun resolveSibling(other: Path): Path = throw UnsupportedOperationException()

        override fun resolveSibling(other: String): Path = throw UnsupportedOperationException()

        override fun relativize(other: Path): Path = throw UnsupportedOperationException()

        override fun toUri(): java.net.URI = throw UnsupportedOperationException()

        override fun toAbsolutePath(): Path = this

        override fun toRealPath(vararg options: java8.nio.file.LinkOption): Path = this

        override fun toFile(): java.io.File = java.io.File(value)

        override fun register(
            watcher: WatchService,
            vararg events: WatchEvent.Kind<*>
        ): WatchKey = throw UnsupportedOperationException()

        override fun register(
            watcher: WatchService,
            events: Array<out WatchEvent.Kind<*>>,
            vararg modifiers: WatchEvent.Modifier
        ): WatchKey = throw UnsupportedOperationException()

        override fun iterator(): MutableIterator<Path> = mutableListOf<Path>().iterator()

        override fun compareTo(other: Path): Int = value.compareTo(other.toString())

        override fun equals(other: Any?): Boolean = other is FakePath && other.value == value

        override fun hashCode(): Int = value.hashCode()

        override fun toString(): String = value
    }
}
