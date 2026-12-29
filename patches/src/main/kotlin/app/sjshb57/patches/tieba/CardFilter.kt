package app.sjshb57.patches.tieba

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.util.getMutableMethod
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.sjshb57.patches.shared.registerName
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val THREAD = "Lcom/baidu/tbadk/core/data/ThreadData;"
internal const val HOME = "Ltbclient/Personalized/DataRes\$Builder;"

internal fun homeParser() = classDefByStrings("home_page_max_thread_count").single { owner ->
    owner.methods.any { HOME in it.parameterTypes && it.callsMethod(THREAD, "isFunAdPlaceHolder") }
}

internal fun skipHomeThreadsWhen(predicate: String) {
    val method = homeParser().methods.single {
        HOME in it.parameterTypes && it.callsMethod(THREAD, "isFunAdPlaceHolder")
    }.getMutableMethod()
    method.skipThreadsWhen(predicate)
}

internal fun skipForumThreadsWhen(predicate: String) {
    val method = classDefByStrings("frs_service_version_").flatMap { it.methods }.single {
        it.name == "convertThreadInfoToThreadData" && "Ltbclient/FrsPage/DataRes;" in it.parameterTypes
    }.getMutableMethod()
    method.skipThreadsWhen(predicate)
}

private fun MutableMethod.skipThreadsWhen(predicate: String) {
    val test = classDefBy(THREAD).methods.single {
        it.name == predicate && it.parameterTypes.isEmpty() && it.returnType == "Z"
    }
    val parse = referenceIndex(Opcode.INVOKE_VIRTUAL, "$THREAD->parserProtobuf(Ltbclient/ThreadInfo;)V")
    val next = (0 until parse).last {
        instructions[it].getReference<MethodReference>()?.toString() == "Ljava/util/Iterator;->hasNext()Z"
    }
    val thread = registerName((instructions[parse] as FiveRegisterInstruction).registerC)
    addInstructions(
        parse + 1,
        """
            invoke-virtual {$thread}, $test
            move-result t0
            if-nez t0, :next
        """,
        ExternalLabel("next", next)
    )
}
