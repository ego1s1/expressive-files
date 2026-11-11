/*
 * Copyright (c) 2026 Expressive Files contributors
 * All Rights Reserved.
 */

package me.zhanghai.android.files.coil

import coil.ImageLoader
import coil.fetch.FetchResult
import coil.fetch.Fetcher
import coil.key.Keyer
import coil.request.Options
import java8.nio.file.Paths
import java8.nio.file.attribute.BasicFileAttributes
import me.zhanghai.android.files.provider.common.readAttributes

/**
 * Opaque thumbnail model for absolute local filesystem paths.
 *
 * The file list UI model only carries strings ([me.zhanghai.android.files.compose.model.FileEntryUi.thumbnailKey]),
 * while the legacy thumbnail pipeline works on `Pair<Path, BasicFileAttributes>`.
 * Wrapping the string in its own type (instead of handing Coil a raw [String])
 * guarantees only this factory claims it: the default `String` fetchers keep
 * handling URIs and everything else untouched.
 */
@JvmInline
value class ThumbnailPath(val value: String)

class ThumbnailPathKeyer : Keyer<ThumbnailPath> {
    override fun key(data: ThumbnailPath, options: Options): String = data.value
}

/**
 * Resolves an absolute local path into the legacy thumbnail pipeline
 * ([PathAttributesFetcher]), so Compose lists get the same app icons, video
 * frames, PDF pages and OS thumbnails as the legacy file list.
 *
 * Anything that is not an absolute local path (URIs, relative strings) or
 * cannot be resolved/attributes-read is declined with null, letting other
 * fetchers or the error placeholder take over. Resolution runs here in
 * [fetch], which Coil executes off the main thread.
 */
class ThumbnailPathFetcher(
    private val data: ThumbnailPath,
    private val options: Options,
    private val imageLoader: ImageLoader,
    private val delegateFactory: PathAttributesFetcher.Factory
) : Fetcher {
    override suspend fun fetch(): FetchResult? {
        val path = runCatching { Paths.get(data.value) }.getOrNull() ?: return null
        val attributes = runCatching {
            path.readAttributes(BasicFileAttributes::class.java)
        }.getOrNull() ?: return null
        return delegateFactory.create(path to attributes, options, imageLoader).fetch()
    }

    class Factory(
        private val delegateFactory: PathAttributesFetcher.Factory
    ) : Fetcher.Factory<ThumbnailPath> {
        override fun create(
            data: ThumbnailPath,
            options: Options,
            imageLoader: ImageLoader
        ): Fetcher? {
            if (!data.value.startsWith("/")) {
                return null
            }
            return ThumbnailPathFetcher(data, options, imageLoader, delegateFactory)
        }
    }
}
