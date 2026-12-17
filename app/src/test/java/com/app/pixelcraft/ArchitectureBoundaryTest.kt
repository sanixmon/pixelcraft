package com.app.pixelcraft

import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.File

/**
 * Enforces the layer boundaries the architecture claims:
 * domain and data must not depend on presentation or ui.
 * EditorArchitectureTest covers editor behaviour; this covers structure.
 */
class ArchitectureBoundaryTest {

    private fun sourceRoot(): File {
        var dir: File? = File("").absoluteFile
        while (dir != null) {
            val direct = File(dir, "src/main/java/com/app/pixelcraft")
            if (direct.isDirectory) return direct
            val nested = File(dir, "app/src/main/java/com/app/pixelcraft")
            if (nested.isDirectory) return nested
            dir = dir.parentFile
        }
        fail("Could not locate PixelCraft source root from ${File("").absolutePath}")
        error("unreachable")
    }

    private fun importsOf(layer: String): List<Pair<String, String>> {
        val layerDir = File(sourceRoot(), layer)
        assertTrue("Layer directory missing: $layerDir", layerDir.isDirectory)
        return layerDir.walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .flatMap { file ->
                file.readLines()
                    .filter { it.startsWith("import com.app.pixelcraft.") }
                    .map { file.name to it.removePrefix("import ").trim() }
            }
            .toList()
    }

    @Test
    fun domainDoesNotDependOnPresentationOrUi() {
        val violations = importsOf("domain").filter { (_, imported) ->
            imported.startsWith("com.app.pixelcraft.presentation") ||
                imported.startsWith("com.app.pixelcraft.ui")
        }
        assertTrue(
            "domain must not import presentation/ui, found: $violations",
            violations.isEmpty()
        )
    }

    @Test
    fun dataDoesNotDependOnPresentationOrUi() {
        val violations = importsOf("data").filter { (_, imported) ->
            imported.startsWith("com.app.pixelcraft.presentation") ||
                imported.startsWith("com.app.pixelcraft.ui")
        }
        assertTrue(
            "data must not import presentation/ui, found: $violations",
            violations.isEmpty()
        )
    }
}
