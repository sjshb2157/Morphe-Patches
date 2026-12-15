package app.sjshb57.patches.geometrydashsub.ads

import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.removeClasses
import app.sjshb57.patches.shared.compat.AppCompatibilities

private val clearOriginalClassesPatch = patch {
    execute {
        removeClasses { true }
    }
}

@Suppress("unused")
val replaceDexPatch = patch(
    name = "Replace Dex",
    description = "Replaces all original DEX files with a clean ad-free DEX.",
    default = true,
) {
    compatibleWith(AppCompatibilities.GEOMETRY_DASH_SUBZERO)
    category("Ads")
    dependsOn(clearOriginalClassesPatch)
    extendWith("extensions/geometrydashsub/classes.dex")

    execute {
        check(classDefByOrNull("Lcom/robtopx/geometryjump/GeometryJump;") != null) {
            "Missing replacement GeometryJump class"
        }
    }
}
