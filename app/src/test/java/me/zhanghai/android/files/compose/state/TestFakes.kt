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

/**
 * Shared fakes for unit tests. The `java8.nio` backport requires an installed
 * filesystem provider, which is only available on a device, so tests that need
 * a [Path] or attributes use these instead of the real filesystem.
 */
internal class FakeTestPath(private val value: String) : Path {
    override fun getFileSystem(): java8.nio.file.FileSystem =
        throw UnsupportedOperationException()

    override fun isAbsolute(): Boolean = value.startsWith("/")

    override fun getRoot(): Path? = if (isAbsolute()) FakeTestPath("/") else null

    override fun getFileName(): Path? =
        value.substringAfterLast('/').takeIf { it.isNotEmpty() }?.let(::FakeTestPath)

    override fun getParent(): Path? =
        value.substringBeforeLast('/', "").takeIf { it.isNotEmpty() }?.let(::FakeTestPath)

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

    override fun equals(other: Any?): Boolean = other is FakeTestPath && other.value == value

    override fun hashCode(): Int = value.hashCode()

    override fun toString(): String = value
}

internal class FakeTestAttrs(
    private val size: Long,
    private val directory: Boolean = false
) : BasicFileAttributes {
    override fun lastModifiedTime(): FileTime = FileTime.fromMillis(0)
    override fun lastAccessTime(): FileTime = FileTime.fromMillis(0)
    override fun creationTime(): FileTime = FileTime.fromMillis(0)
    override fun isRegularFile(): Boolean = !directory
    override fun isDirectory(): Boolean = directory
    override fun isSymbolicLink(): Boolean = false
    override fun isOther(): Boolean = false
    override fun size(): Long = size
    override fun fileKey(): Any? = null
}
