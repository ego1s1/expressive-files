/*
 * Copyright (c) 2026 Expressive Files contributors
 * All Rights Reserved.
 */

package me.zhanghai.android.files.compose

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Source-tree regression guards for the token contract (DESIGN.md "tokens, not
 * literals" + COMPOSE_CONTRACT.md rules). These are intentionally pure JVM tests
 * that scan `compose/` sources: a new hardcoded color, `sp` size, non-mirrored
 * chevron, or off-home `spring()` should fail here before any screenshot test.
 *
 * Known exceptions are allowlisted with reasons below; extending the allowlist
 * requires a decision record, not a silent addition.
 */
class StaticGuardTest {

    private fun composeDir(): File {
        val candidates = sequence {
            var dir: File? = File(System.getProperty("user.dir"))
            repeat(5) {
                if (dir != null) {
                    yield(File(dir, "src/main/java/me/zhanghai/android/files/compose"))
                    yield(File(dir, "app/src/main/java/me/zhanghai/android/files/compose"))
                    dir = dir.parentFile
                }
            }
        }
        return candidates.firstOrNull { it.isDirectory }
            ?: throw IllegalStateException(
                "Cannot locate compose/ sources from user.dir=" +
                    System.getProperty("user.dir")
            )
    }

    private fun ktFiles(): List<File> =
        composeDir().walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .toList()

    private fun relative(file: File): String {
        val base = composeDir().toURI()
        return base.relativize(file.toURI()).path
    }

    @Test
    fun noColorHexOutsideTheme() {
        val offenders = ktFiles()
            .filter { it.readText().contains("Color(0x") }
            .map { relative(it) }
            .filter { !it.startsWith("theme/") }
        assertTrue(
            "Color(0x...) outside theme/: $offenders. " +
                "Add the token to compose/theme instead.",
            offenders.isEmpty()
        )
    }

    @Test
    fun noFontSizeLiterals() {
        val sp = Regex("""\.sp\b""")
        val fontSize = Regex("""fontSize\s*=""")
        val offenders = ktFiles()
            .filter { f ->
                val text = f.readText()
                sp.containsMatchIn(text) || fontSize.containsMatchIn(text)
            }
            .map { relative(it) }
        assertTrue(
            "Hardcoded font sizes (.sp / fontSize =) in: $offenders. " +
                "Use MaterialTheme.typography only.",
            offenders.isEmpty()
        )
    }

    @Test
    fun noNonMirroredDirectionalIcons() {
        val offenders = ktFiles()
            .filter { f ->
                val text = f.readText()
                text.contains("Icons.Filled.KeyboardArrowRight") ||
                    text.contains("Icons.Filled.ArrowBack")
            }
            .map { relative(it) }
        assertTrue(
            "Non-mirrored directional icons in: $offenders. " +
                "Use Icons.AutoMirrored.Filled.* for RTL.",
            offenders.isEmpty()
        )
    }

    @Test
    fun noSpringOutsideMotionScheme() {
        val offenders = ktFiles()
            .filter { it.readText().contains("spring(") }
            .map { relative(it) }
            .filter { it != "theme/Motion.kt" }
        assertTrue(
            "spring() outside theme/Motion.kt: $offenders. " +
                "Use ExpressiveMotion.spatial()/effects() instead.",
            offenders.isEmpty()
        )
    }

    @Test
    fun noNewHardcodedMonochrome() {
        // Allowlisted: theme variant (Theme.kt), vector fill tinted by callers
        // (ExpressiveIcons.kt), and the documented black media canvas
        // (ImageViewerScreen.kt). Any new file here is a regression.
        val expected = setOf(
            "theme/Theme.kt",
            "icons/ExpressiveIcons.kt",
            "features/viewer/ImageViewerScreen.kt"
        )
        val actual = ktFiles()
            .filter { f ->
                val text = f.readText()
                text.contains("Color.Black") || text.contains("Color.White")
            }
            .map { relative(it) }
            .toSet()
        assertEquals(
            "Color.Black/White allowlist changed (actual=$actual). " +
                "Use colorScheme tokens; extend the allowlist only with a reason.",
            expected,
            actual
        )
    }

    @Test
    fun noNumericRoundedCornersOutsideShapeScale() {
        // Only the predictive-back card morph in ExpressiveFilesApp.kt may
        // compute a radius (36.dp * progress); it cannot be a static token.
        // SettingsComponents.kt:191 derives from shapes.large (no digits) and
        // is therefore not matched by the numeric pattern below.
        val numeric = Regex("""RoundedCornerShape\s*\(\s*\d""")
        val offenders = ktFiles()
            .filter { f ->
                numeric.containsMatchIn(f.readText()) &&
                    relative(f) != "theme/Shape.kt" &&
                    relative(f) != "ExpressiveFilesApp.kt"
            }
            .map { relative(it) }
        assertTrue(
            "Numeric RoundedCornerShape(...) outside theme/Shape.kt: $offenders. " +
                "Use MaterialTheme.shapes.*.",
            offenders.isEmpty()
        )
    }

    @Test
    fun migratedViewModels_useInjectedDispatchers() {
        // DI/testability P0 slice: migrated ViewModels must honor the injected
        // CoroutineDispatchers holder instead of hardcoding Dispatchers.IO /
        // Dispatchers.Default. These ViewModels live outside compose/, so
        // resolve them from the compose dir's parent.
        val base = composeDir().parentFile
        val ioOnly = listOf(
            "storage/EditFtpServerViewModel.kt",
            "storage/EditSmbServerViewModel.kt",
            "storage/EditSftpServerViewModel.kt",
            "storage/EditWebDavServerViewModel.kt",
            "filejob/FileJobErrorViewModel.kt",
            "fileproperties/basic/FilePropertiesBasicTabFragment.kt",
            "viewer/image/ImageViewerAdapter.kt"
        )
        for (relativePath in ioOnly) {
            val file = base.resolve(relativePath)
            assertTrue("Missing migrated ViewModel: ${file.path}", file.isFile)
            val text = file.readText()
            assertTrue(
                "$relativePath must take a CoroutineDispatchers holder.",
                text.contains("CoroutineDispatchers")
            )
            assertTrue(
                "$relativePath must use dispatchers.io.",
                text.contains("dispatchers.io")
            )
            assertTrue(
                "$relativePath regressed to Dispatchers.IO.",
                !text.contains("Dispatchers.IO")
            )
        }
        val textFile = base.resolve("viewer/text/TextEditorViewModel.kt")
        assertTrue("Missing migrated ViewModel: ${textFile.path}", textFile.isFile)
        val text = textFile.readText()
        assertTrue(
            "TextEditorViewModel must take a CoroutineDispatchers holder.",
            text.contains("CoroutineDispatchers")
        )
        assertTrue(
            "TextEditorViewModel must use dispatchers.io.",
            text.contains("dispatchers.io")
        )
        assertTrue(
            "TextEditorViewModel must use dispatchers.default.",
            text.contains("dispatchers.default")
        )
        assertTrue(
            "TextEditorViewModel regressed to Dispatchers.IO.",
            !text.contains("Dispatchers.IO")
        )
        assertTrue(
            "TextEditorViewModel regressed to Dispatchers.Default.",
            !text.contains("Dispatchers.Default")
        )
        val geocoderFile = base.resolve("util/GeocoderExtensions.kt")
        assertTrue("Missing migrated helper: ${geocoderFile.path}", geocoderFile.isFile)
        val geocoderText = geocoderFile.readText()
        assertTrue(
            "GeocoderExtensions must use dispatchers.io.",
            geocoderText.contains("dispatchers.io")
        )
        assertTrue(
            "GeocoderExtensions regressed to Dispatchers.IO.",
            !geocoderText.contains("Dispatchers.IO")
        )
    }

    @Test
    fun lazyItems_haveKeys() {
        // Every LazyColumn/LazyRow/LazyVerticalGrid items()/itemsIndexed()/
        // item() call must carry a key so rows survive resorting and selection
        // without reshuffling. Matches the call's own argument list by
        // parenthesis depth (string literals stripped first).
        val callPattern = Regex("""\bitems?(Indexed)?\s*\(""")
        val literalPattern = Regex(""""([^"\\]|\\.)*"""")
        val offenders = mutableListOf<String>()
        for (file in ktFiles()) {
            val stripped = literalPattern.replace(file.readText(), "\"\"")
            for (match in callPattern.findAll(stripped)) {
                var depth = 0
                var end = -1
                for (i in match.range.first until stripped.length) {
                    when (stripped[i]) {
                        '(' -> depth++
                        ')' -> {
                            depth--
                            if (depth == 0) {
                                end = i
                                break
                            }
                        }
                    }
                }
                val args = if (end >= 0) {
                    stripped.substring(match.range.first, end)
                } else {
                    ""
                }
                if (!args.contains("key =")) {
                    offenders.add("${relative(file)}: ${match.value.trim()}")
                }
            }
        }
        assertTrue(
            "Unkeyed lazy items (add key = { ... }): $offenders",
            offenders.isEmpty()
        )
    }

    @Test
    fun noFeatureToFeatureImports() {
        // Modularization P0 slice: feature packages must not depend on each
        // other (only on model/components/theme/icons/state). FileRow used to
        // live in features.filelist while search imported it; it now lives in
        // components. Any new cross-feature import fails here.
        val featuresDir = composeDir().resolve("features")
        assertTrue("Missing features dir: ${featuresDir.path}", featuresDir.isDirectory)
        val importPattern = Regex(
            """^import\s+me\.zhanghai\.android\.files\.compose\.features\.(\w+)""",
            RegexOption.MULTILINE
        )
        val offenders = mutableListOf<String>()
        featuresDir.walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .forEach { file ->
                val own = featuresDir.toURI().relativize(file.toURI()).path
                    .substringBefore('/')
                importPattern.findAll(file.readText()).forEach { match ->
                    if (match.groupValues[1] != own) {
                        offenders.add("$own/${file.name}: ${match.value}")
                    }
                }
            }
        assertTrue(
            "Cross-feature imports (move the shared unit to components/): $offenders",
            offenders.isEmpty()
        )
    }

    @Test
    fun operationSheet_usesExpressiveLoadingIndicator() {
        // P1 expressive-component adoption: the operation sheet must use the
        // first-party determinate/indeterminate LoadingIndicator instead of
        // LinearProgressIndicator.
        val file = composeDir().resolve("features/operations/OperationSheet.kt")
        assertTrue("Missing OperationSheet: ${file.path}", file.isFile)
        val text = file.readText()
        assertTrue(
            "OperationSheet must use LoadingIndicator.",
            text.contains("LoadingIndicator(")
        )
        assertTrue(
            "OperationSheet regressed to LinearProgressIndicator.",
            !text.contains("LinearProgressIndicator")
        )
    }

    @Test
    fun sheets_shareOneScaffold() {
        // Sheet dedup slice: every modal bottom sheet must go through the
        // shared ExpressiveSheet scaffold instead of repeating the container,
        // shape, handle and skip-partially-expanded setup inline.
        val base = composeDir().parentFile
        val sheetFiles = listOf(
            "compose/features/operations/ShareSheet.kt",
            "compose/features/operations/ConflictSheet.kt",
            "compose/features/operations/OperationSheet.kt",
            "compose/features/operations/CreateEntrySheet.kt",
            "compose/features/operations/ArchiveSheet.kt",
            "compose/features/filelist/SelectionOptionsSheet.kt",
            "compose/features/filelist/ListOptionsSheet.kt",
            "compose/features/filelist/SortSheet.kt",
            "compose/features/onboarding/PermissionRationaleSheet.kt",
            "compose/ExpressiveFilesApp.kt"
        )
        for (relativePath in sheetFiles) {
            val file = base.resolve(relativePath)
            assertTrue("Missing sheet: ${file.path}", file.isFile)
            val text = file.readText()
            assertTrue(
                "$relativePath must use ExpressiveSheet.",
                text.contains("ExpressiveSheet(")
            )
            assertTrue(
                "$relativePath regressed to an inline ModalBottomSheet.",
                !text.contains("ModalBottomSheet(")
            )
        }
    }

    @Test
    fun searchResults_highlightMatches() {
        // Search must pass its query into FileRow so matches render with
        // emphasis instead of plain text.
        val file = composeDir().resolve("features/search/SearchScreen.kt")
        assertTrue("Missing SearchScreen: ${file.path}", file.isFile)
        assertTrue(
            "SearchScreen must forward its query for match highlighting.",
            file.readText().contains("highlightQuery")
        )
    }

    @Test
    fun backHandlers_routeThroughResolver() {
        // NavHost prep: both back handlers must decide via resolveBackDestination
        // rather than duplicating the priority when(). Exactly two call sites
        // (predictive + fallback); the legacy inline whens are gone.
        val file = composeDir().resolve("ExpressiveFilesApp.kt")
        assertTrue("Missing shell: ${file.path}", file.isFile)
        val count = Regex("resolveBackDestination\\(").findAll(file.readText()).toList().size
        assertEquals(
            "Expected exactly the predictive + fallback resolver calls, found $count",
            2,
            count
        )
        assertTrue(
            "Legacy inline back when() must be gone.",
            !file.readText().contains("route == ROUTE_ABOUT || route in SettingsSubRoutes -> route = ROUTE_SETTINGS")
        )
    }

    @Test
    fun noUnscopedGlobalScopeLaunches() {
        // Every fire-and-forget animation helper must go through
        // View.launchAnimation (lifecycle-bound when possible) instead of
        // launching into GlobalScope directly.
        val file = composeDir().parentFile.resolve("util/ViewExtensions.kt")
        assertTrue("Missing ViewExtensions: ${file.path}", file.isFile)
        val text = file.readText()
        assertTrue(
            "Unsafe animation wrappers must delegate to View.launchAnimation.",
            text.contains("fun View.launchAnimation(")
        )
        assertTrue(
            "Regressed to bare GlobalScope.launch(Dispatchers.Main.immediate).",
            !text.contains("GlobalScope.launch(Dispatchers.Main.immediate)")
        )
    }

    @Test
    fun listItems_useOnClickOverload() {
        // M3 1.5 deprecation hygiene: ListItem rows must use the onClick
        // overload (semantics + ripple for free) instead of wrapping ListItem
        // in Modifier.clickable.
        val base = composeDir()
        val files = listOf(
            "features/filelist/ListOptionsSheet.kt",
            "features/filelist/SelectionOptionsSheet.kt",
            "features/navigation/LocationsScreen.kt"
        )
        for (relativePath in files) {
            val file = base.resolve(relativePath)
            assertTrue("Missing file: ${file.path}", file.isFile)
            val text = file.readText()
            assertTrue(
                "$relativePath must pass onClick to ListItem.",
                text.contains("onClick = onClick")
            )
            assertTrue(
                "$relativePath regressed to ListItem + Modifier.clickable.",
                !text.contains(".clickable(")
            )
        }
    }

    @Test
    fun noBareFadeTransitions() {
        // Motion token conformance: fades must use ExpressiveMotion.effects()
        // (critically damped, motion-gated) instead of the framework default
        // tween. Spatial expand/shrink already uses ExpressiveMotion.spatial().
        val bareFade = Regex("""fade(In|Out)\(\)""")
        val offenders = ktFiles()
            .filter { bareFade.containsMatchIn(it.readText()) }
            .map { relative(it) }
        assertTrue(
            "Bare fadeIn()/fadeOut() found (pass ExpressiveMotion.effects()): $offenders",
            offenders.isEmpty()
        )
    }

    @Test
    fun composeIo_useInjectedDispatchers() {
        // Non-VM dispatcher P0 slice: the Compose shell inlined
        // withContext(Dispatchers.IO) reads; the IO now lives in
        // FileContentLoader helpers with injected dispatchers.
        val file = composeDir().resolve("ExpressiveFilesApp.kt")
        assertTrue("Missing shell: ${file.path}", file.isFile)
        val text = file.readText()
        assertTrue(
            "ExpressiveFilesApp must load text through the helper.",
            text.contains("loadTextFileContent(")
        )
        assertTrue(
            "ExpressiveFilesApp must decode bitmaps through the helper.",
            text.contains("decodeBoundedBitmap(")
        )
        assertTrue(
            "ExpressiveFilesApp regressed to Dispatchers.IO.",
            !text.contains("Dispatchers.IO")
        )
        assertTrue(
            "ExpressiveFilesApp regressed to Dispatchers.Default.",
            !text.contains("Dispatchers.Default")
        )
    }

    @Test
    fun fileRow_rendersThumbnails() {
        // Compose thumbnail P0 slice: FileEntryIcon must load thumbnailKey
        // with Coil and keep the icon as placeholder/error fallback.
        val file = composeDir().resolve("components/FileRow.kt")
        assertTrue("Missing FileRow: ${file.path}", file.isFile)
        val text = file.readText()
        assertTrue(
            "FileRow must load thumbnails with Coil AsyncImage.",
            text.contains("AsyncImage(")
        )
        assertTrue(
            "FileRow must route through the wrapper model only ThumbnailPathFetcher claims.",
            text.contains("ThumbnailPath(")
        )
        assertTrue(
            "FileRow must fall back to the icon when the load fails.",
            text.contains("error =")
        )
    }

    @Test
    fun bomTriple_staysCoordinated() {
        // BOM coordination P0 slice: the mixed pair only works as a triple
        // (alpha BOM + explicit M3 RC + activity/lifecycle alphas). A drive-by
        // "upgrade" to the stable BOM would silently drop the expressive APIs
        // the theme depends on (MotionScheme.expressive(), ButtonGroup,
        // LoadingIndicator, SplitButton, MaterialShapes).
        val root = generateSequence(composeDir()) { it.parentFile }
            .firstOrNull { it.resolve("settings.gradle").isFile }
            ?: throw IllegalStateException("Cannot locate repo root from ${composeDir()}")
        val buildFile = root.resolve("app/build.gradle")
        assertTrue("Missing build file: ${buildFile.path}", buildFile.isFile)
        val text = buildFile.readText()
        assertTrue(
            "Alpha backend BOM pin missing; see docs/RELEASE.md bump procedure.",
            text.contains("androidx.compose:compose-bom-alpha:2026.11.00")
        )
        assertTrue(
            "Explicit Material3 RC pin missing; it must stay newer than any BOM.",
            text.contains("androidx.compose.material3:material3:1.5.0-rc01")
        )
        assertTrue(
            "Coordinated activity-compose alpha missing.",
            text.contains("activity-compose:1.14.0-alpha03")
        )
        assertTrue(
            "Coordinated lifecycle alpha missing.",
            text.contains("2.12.0-alpha05")
        )
        val stableBom = Regex("""platform\('androidx\.compose:compose-bom:""")
        assertTrue(
            "Stable compose-bom platform line must not sit alongside the alpha " +
                "BOM; follow docs/RELEASE.md and bump as a triple.",
            !stableBom.containsMatchIn(text)
        )
    }

    @Test
    fun legacyThumbnailLoads_specifyExplicitSize() {
        // Coil perf P0 slice: thumbnail loads without an explicit size fall back
        // to ViewSizeResolver/ORIGINAL during bind and skip the fetcher's OS
        // thumbnail fast path, decoding full-res sources for a 40dp view.
        // Grid tiles intentionally keep the measured size for quality.
        val base = composeDir().parentFile
        val files = listOf(
            "filelist/FileListAdapter.kt",
            "filejob/FileJobConflictDialogFragment.kt"
        )
        val loadPattern = Regex("""load\(path to attributes\)""")
        for (relativePath in files) {
            val file = base.resolve(relativePath)
            assertTrue("Missing file: ${file.path}", file.isFile)
            val text = file.readText()
            val matches = loadPattern.findAll(text).toList()
            assertTrue(
                "$relativePath: expected thumbnail loads.",
                matches.isNotEmpty()
            )
            val missing = matches.filter { match ->
                val end = (match.range.first + 400).coerceAtMost(text.length)
                !text.substring(match.range.first, end).contains("size(")
            }
            assertTrue(
                "$relativePath: ${missing.size} thumbnail load(s) without " +
                    "explicit size(). Fixed thumbs must pass size() so " +
                    "PathAttributesFetcher can use the OS thumbnail fast path.",
                missing.isEmpty()
            )
        }
    }

    @Test
    fun routePaths_useConstants() {
        // Route-string P0 slice: sub-route paths must come from the ROUTE_*
        // constants in BackNavigation.kt, not string literals. Two sites
        // (pill destinations, legacy standard-dirs entry) hardcoded them
        // before consolidation; a new literal fails here.
        val base = composeDir().parentFile
        val literal = Regex(""""settings/""")
        val offenders = base.walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .filter { it.name != "BackNavigation.kt" }
            .filter { literal.containsMatchIn(it.readText()) }
            .map { it.relativeTo(base).path }
            .toList()
        assertTrue(
            "Hardcoded settings/* route path (use the ROUTE_* constant " +
                "from BackNavigation.kt): $offenders",
            offenders.isEmpty()
        )
    }

    @Test
    fun composeFiles_stayWithinContractSizeLimit() {
        // Contract rule 11 (~400 lines/file): keeps feature/state/components
        // units reviewable and forces early splits before they accrete. The
        // integrator-owned ExpressiveFilesApp shell is the only exemption;
        // every other over-limit file must split first.
        val exempt = setOf("ExpressiveFilesApp.kt")
        val offenders = ktFiles()
            .filter { it.name !in exempt }
            .map { it to it.readLines().size }
            .filter { (_, lines) -> lines > 400 }
            .map { (file, lines) -> "${relative(file)}: $lines lines" }
        assertTrue(
            "Compose files over the ~400-line contract limit (split first, " +
                "only ExpressiveFilesApp.kt is exempt): $offenders",
            offenders.isEmpty()
        )
    }

    @Test
    fun featurePackages_shipPreviews() {
        // Contract rule 12: each feature package's main screen ships a
        // @Preview so visual regressions surface in review. A package with
        // no preview file fails here until one is added.
        val featuresDir = composeDir().resolve("features")
        assertTrue("Missing features dir: ${featuresDir.path}", featuresDir.isDirectory)
        val offenders = featuresDir.listFiles()!!
            .filter { it.isDirectory }
            .filter { dir ->
                !dir.walkTopDown().any { f ->
                    f.isFile && f.extension == "kt" &&
                        f.readText().contains("@Preview")
                }
            }
            .map { it.name }
        assertTrue(
            "Feature packages without any @Preview (add one per rule 12): $offenders",
            offenders.isEmpty()
        )
    }

    @Test
    fun icons_stayWithinAllowlistOutsideSettingsBuilder() {
        // Icon contract P1 slice: feature/components/theme code may only use
        // the baseline allowlist in docs/COMPOSE_CONTRACT.md (core vectors +
        // AutoMirrored directionals). The extended set lives in
        // state/SettingsStateBuilder.kt only. A new vector elsewhere must
        // update the contract allowlist first, so the drift fails here.
        val allowlisted = setOf(
            "Add", "ArrowBack", "Check", "Clear", "Close", "Delete", "Edit",
            "Folder", "Home", "Info", "KeyboardArrowDown", "KeyboardArrowRight",
            "List", "MoreVert", "Person", "Refresh", "Search", "Settings",
            "Share", "Warning"
        )
        val iconPattern = Regex("""Icons\.(?:AutoMirrored\.Filled|Filled)\.([A-Za-z]+)""")
        val offenders = mutableListOf<String>()
        for (file in ktFiles()) {
            if (relative(file) == "state/SettingsStateBuilder.kt") {
                continue
            }
            for (match in iconPattern.findAll(file.readText())) {
                if (match.groupValues[1] !in allowlisted) {
                    offenders.add("${relative(file)}: ${match.value}")
                }
            }
        }
        assertTrue(
            "Non-allowlisted icons outside SettingsStateBuilder (update " +
                "docs/COMPOSE_CONTRACT.md first): $offenders",
            offenders.isEmpty()
        )
    }
}
