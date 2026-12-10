package app.sjshb57.patches.vomic

import app.morphe.patcher.patch.resourceFile
import java.io.RandomAccessFile

internal fun patchNativeInstruction(offset: Long, expected: ByteArray, replacement: ByteArray) {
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
