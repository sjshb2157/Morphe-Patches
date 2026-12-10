package app.sjshb57.patches.pixelstudio.cleanup

import app.morphe.patcher.patch.patch
import app.sjshb57.patches.pixelstudio.patchNativeInstruction

internal val metricaCompatibilityPatch = patch {
    execute {
        patchNativeInstruction(
            offsets = listOf(0xEF4264L),
            expected = byteArrayOf(0x01, 0x02, 0x00, 0x54),
            replacement = byteArrayOf(0x10, 0x00, 0x00, 0x14),
        )
    }
}
