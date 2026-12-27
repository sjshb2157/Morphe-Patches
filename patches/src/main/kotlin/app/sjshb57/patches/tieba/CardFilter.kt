package app.sjshb57.patches.tieba

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

internal fun MutableMethod.skipCardTypes(field: String, vararg types: String) {
    val reference = "${parameterTypes.first()}->$field:Ljava/lang/String;"
    check(returnType.startsWith("L") && checkNotNull(implementation).instructions.any {
        it.getReference<FieldReference>()?.toString() == reference
    })
    val input = if (AccessFlags.STATIC.isSet(accessFlags)) "p0" else "p1"
    addInstructions(0, buildString {
        appendLine("move-object/from16 t0, $input")
        appendLine("iget-object t0, t0, $reference")
        for ((index, type) in types.withIndex()) {
            appendLine("const-string t1, \"$type\"")
            appendLine("invoke-virtual {t1, t0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z")
            appendLine("move-result t1")
            appendLine(if (index == types.lastIndex) "if-eqz t1, :keep" else "if-nez t1, :skip")
        }
        appendLine(":skip")
        appendLine("const/4 t0, 0x0")
        appendLine("return-object t0")
        appendLine(":keep")
    })
}
