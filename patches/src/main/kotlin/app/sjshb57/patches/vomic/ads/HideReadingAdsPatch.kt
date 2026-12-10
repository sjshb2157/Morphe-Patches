package app.sjshb57.patches.vomic.ads

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.sjshb57.patches.shared.compat.AppCompatibilities
import java.io.RandomAccessFile

internal fun patchReadingAdInstruction(offset: Long, expected: ByteArray, replacement: ByteArray) {
    RandomAccessFile(resourceFile("lib/arm64-v8a/libapp.so"), "rw").use { file ->
        check(file.length() == 16122760L)
        check(offset % 4L == 0L && expected.isNotEmpty() && expected.size % 4 == 0 && expected.size == replacement.size)
        file.seek(offset)
        val actual = ByteArray(expected.size)
        file.readFully(actual)
        check(actual.contentEquals(expected)) { "Unexpected libapp.so instruction at 0x${offset.toString(16)}" }
        file.seek(offset)
        file.write(replacement)
    }
}

@Suppress("unused")
val hideReadingAdsPatch = patch(
    name = "Hide Reading Ads",
    description = "Hides chapter advertising areas and the reward-ad promotion entry without changing membership status.",
    default = true,
) {
    compatibleWith(AppCompatibilities.VOMIC)
    category("Ads")
    execute {
        patchReadingAdInstruction(0x977FF8L,
            byteArrayOf(0x76, 0x8D.toByte(), 0xF6.toByte(), 0x97.toByte(), 0x01, 0xF0.toByte(), 0x5F, 0xF8.toByte()),
            byteArrayOf(0x00, 0x00, 0x80.toByte(), 0xD2.toByte(), 0x21, 0x00, 0x00, 0x14))
    }
}
