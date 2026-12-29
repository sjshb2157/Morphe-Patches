package app.sjshb57.patches.tieba

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.getMutableMethod
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.iface.Method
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
    instructions.indices.single {
        val instruction = instructions[it]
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

internal fun MutableMethod.clearFieldRead(field: String, opcode: Opcode = Opcode.IGET_OBJECT) {
    require(opcode == Opcode.IGET_OBJECT || opcode == Opcode.IGET_BOOLEAN || opcode == Opcode.IGET)
    val index = referenceIndex(opcode, field)
    val read = instructions[index] as TwoRegisterInstruction
    replaceInstruction(index, BuilderInstruction11n(Opcode.CONST_4, read.registerA, 0))
}

internal fun Method.callsMethod(owner: String, name: String): Boolean = instructionsOrNull?.any {
    val call = it.getReference<MethodReference>()
    call?.definingClass == owner && call.name == name
} == true

internal fun disableAdTest(name: String) {
    mutableClassDefBy("Lcom/baidu/tbadk/abtest/UbsABTestHelper;").methods.single {
        it.name == name && it.parameterTypes.isEmpty() && it.returnType == "Z"
    }.returnEarly(false)
}

internal fun postResponse() = classDefBy("Lcom/baidu/tieba/pb/pb/main/pbPageHttpResponseMessage;")
    .methods.single { it.name == "decodeInBackGround" && "[B" in it.parameterTypes }
    .instructionsOrNull!!.mapNotNull { it.getReference<MethodReference>() }.single {
        it.parameterTypes == listOf("Ltbclient/PbPage/DataRes;") && it.returnType == "V"
    }.getMutableMethod()

internal fun postParser() = classDefByStrings("pri_content_assist").flatMap { it.methods }.single {
    it.parameterTypes == listOf("Ltbclient/Post;", "Lcom/baidu/tbadk/core/data/ThreadData;") &&
        it.returnType == "V" && it.readsObject("Ltbclient/Post;->outer_item:Ltbclient/Item;")
}.getMutableMethod()
