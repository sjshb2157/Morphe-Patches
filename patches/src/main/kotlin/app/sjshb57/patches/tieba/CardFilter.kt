package app.sjshb57.patches.tieba

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.sjshb57.patches.shared.registerName
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

internal fun feedComponentParser(component: String): MutableMethod {
    val parser = classDefByStrings(component).flatMap { it.methods }.single {
        it.returnType == "V" && it.hasString(component) && it.hasString("feedExtraData")
    }
    return mutableClassDefBy(parser.definingClass).methods.single { it == parser }
}

internal fun skipHomeThreadsWhen(predicate: String) {
    val thread = "Lcom/baidu/tbadk/core/data/ThreadData;"
    val test = classDefBy(thread).methods.single {
        it.name == predicate && it.parameterTypes.isEmpty() && it.returnType == "Z"
    }
    val parser = mutableClassDefBy(classDefByStrings("解析page_data").single()).methods.single {
        it.returnType == "Landroid/util/Pair;" && "Ltbclient/Personalized/DataRes\$Builder;" in it.parameterTypes &&
            it.calls(thread)
    }
    val loop = parser.referenceIndex(Opcode.INVOKE_INTERFACE, "Ljava/util/Iterator;->hasNext()Z")
    val position = parser.referenceIndex(Opcode.IPUT, "$thread->floorPosition:I")
    val store = checkNotNull(parser.implementation).instructions[position] as TwoRegisterInstruction
    val item = parser.registerName(store.registerB)
    parser.addInstructions(
        position,
        """
            invoke-virtual {$item}, $test
            move-result t0
            if-nez t0, :next
        """,
        ExternalLabel("next", loop)
    )
}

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
