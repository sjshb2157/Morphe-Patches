package app.sjshb57.patches.tieba

import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.Reference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val PREFIX = "Lcom/baidu/tieba/"

internal fun tiebaMethod(owner: String, signature: String): MutableMethod =
    mutableClassDefBy("$PREFIX$owner;").methods.single {
        "${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" == signature
    }

internal fun MutableMethod.referenceIndex(opcode: Opcode, reference: String): Int =
    implementation!!.instructions.indices.single {
        val instruction = implementation!!.instructions[it]
        instruction.opcode == opcode && instruction.getReference<Reference>()?.toString() == reference
    }

internal fun Method.calls(owner: String): Boolean = instructionsOrNull?.any {
    it.getReference<MethodReference>()?.definingClass == owner
} == true

internal fun Method.hasString(value: String): Boolean = instructionsOrNull?.any {
    it.getReference<StringReference>()?.string == value
} == true

internal fun Method.readsObject(field: String): Boolean = instructionsOrNull?.any {
    it.opcode == Opcode.IGET_OBJECT && it.getReference<FieldReference>()?.toString() == field
} == true

internal fun MutableMethod.clearObjectRead(field: String) {
    val instructions = checkNotNull(implementation).instructions
    val index = instructions.indices.single {
        instructions[it].opcode == Opcode.IGET_OBJECT &&
            instructions[it].getReference<FieldReference>()?.toString() == field
    }
    val register = (instructions[index] as TwoRegisterInstruction).registerA
    replaceInstruction(index, BuilderInstruction11n(Opcode.CONST_4, register, 0))
}

internal fun MutableMethod.skipOptionalField(owner: String, name: String) {
    val instructions = checkNotNull(implementation).instructions
    val index = instructions.indices.first { i ->
        val field = instructions[i].getReference<FieldReference>()
        instructions[i].opcode == Opcode.IGET_OBJECT && field?.definingClass == owner && field.name == name
    }
    val register = (instructions[index] as TwoRegisterInstruction).registerA
    val guard = instructions[index + 1]
    check(guard.opcode == Opcode.IF_EQZ && (guard as OneRegisterInstruction).registerA == register)
    replaceInstruction(index, BuilderInstruction11n(Opcode.CONST_4, register, 0))
}

internal fun forumDataConverter(field: String): MutableMethod {
    val converter = classDefByStrings("page_data_tab_id").flatMap { it.methods }.single {
        it.parameterTypes == listOf("Ltbclient/FrsPage/DataRes;") &&
            it.returnType.startsWith(PREFIX) && it.readsObject(field)
    }
    return mutableClassDefBy(converter.definingClass).methods.single { it == converter }
}

internal fun postDataConverter(field: String): MutableMethod {
    val converter = classDefByStrings("game_ext").flatMap { it.methods }.single {
        it.parameterTypes == listOf("Ltbclient/PbPage/DataRes;") && it.returnType == "V" && it.readsObject(field)
    }
    return mutableClassDefBy(converter.definingClass).methods.single { it == converter }
}
