/*
 * Copyright (c) 2026 Expressive Files contributors
 * All Rights Reserved.
 */

package me.zhanghai.android.files.coil

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import coil.ImageLoader
import coil.request.Options
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Guards for the Compose thumbnail bridge (parity P0 slice). The wrapper model
 * exists so only [ThumbnailPathFetcher.Factory] claims it; absolute local
 * paths resolve into the legacy pipeline while everything else is declined
 * for the default fetchers. Resolution needs the device filesystem provider,
 * so [fetch][ThumbnailPathFetcher.fetch] is pinned to null on JVM.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ThumbnailPathFetcherTest {

    private lateinit var options: Options
    private lateinit var imageLoader: ImageLoader
    private lateinit var factory: ThumbnailPathFetcher.Factory

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        options = Options(context = context)
        imageLoader = ImageLoader.Builder(context).build()
        factory = ThumbnailPathFetcher.Factory(PathAttributesFetcher.Factory(context))
    }

    @Test
    fun factory_acceptsAbsoluteLocalPaths() {
        assertNotNull(factory.create(ThumbnailPath("/storage/emulated/0/a.jpg"), options, imageLoader))
    }

    @Test
    fun factory_declinesNonAbsoluteModels() {
        assertNull(factory.create(ThumbnailPath("relative/a.jpg"), options, imageLoader))
        assertNull(factory.create(ThumbnailPath("content://media/a.jpg"), options, imageLoader))
        assertNull(factory.create(ThumbnailPath("https://example.com/a.jpg"), options, imageLoader))
        assertNull(factory.create(ThumbnailPath(""), options, imageLoader))
    }

    @Test
    fun fetch_returnsNullWithoutFilesystemProvider() = runTest {
        val fetcher = factory.create(ThumbnailPath("/storage/emulated/0/a.jpg"), options, imageLoader)

        assertNotNull(fetcher)
        assertNull(fetcher!!.fetch())
    }

    @Test
    fun keyer_returnsRawPath() {
        assertEquals("/a/b.jpg", ThumbnailPathKeyer().key(ThumbnailPath("/a/b.jpg"), options))
    }
}
