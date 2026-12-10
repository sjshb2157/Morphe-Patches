package app.sjshb57.patches.pixelstudio.cleanup

import app.morphe.patcher.patch.patch
import app.sjshb57.patches.pixelstudio.patchNativeInstruction

internal val unityAdsCompatibilityPatch = patch {
    execute {
        patchNativeInstruction(
            offsets = listOf(0x1E491CCL),
            expected = byteArrayOf(0x80.toByte(), 0x02, 0x40, 0xF9.toByte()),
            replacement = byteArrayOf(0x52, 0x00, 0x00, 0x14),
        )
    }
}
