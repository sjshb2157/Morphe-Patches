package app.sjshb57.patches.baidumap.search

import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.sjshb57.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.Reference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

@Suppress("unused")
val hideSearchVoiceBarPatch = patch(
    name = "Hide Search Voice Bar",
    description = "Hides the floating voice prompt on the search page while retaining the keyboard.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_MAP)
    category("Search")

    execute {
        val owner = "Lcom/baidu/baidumaps/poi/newpoi/home/presenter/PoiKeyboardAndVoiceBarPresenter;"
        val voice = "Lcom/baidu/baidumaps/poi/newpoi/home/widget/VoiceBar;"
        val method = mutableClassDefBy(owner).methods.single { method ->
            method.parameterTypes.map(CharSequence::toString) == listOf("Z", owner) &&
                method.returnType == "V" && (method as Method).instructionsOrNull?.any {
                    it.opcode == Opcode.NEW_INSTANCE &&
                        it.getReference<TypeReference>()?.type == voice
                } == true
        }
        val implementation = checkNotNull(method.implementation)
        val instructions = implementation.instructions
        fun referenceAt(index: Int) =
            instructions.getOrNull(index)?.getReference<Reference>()?.toString()

        val start = instructions.indices.single {
            instructions[it].opcode == Opcode.NEW_INSTANCE && referenceAt(it) == voice
        }
        val pattern = listOf(
            Opcode.NEW_INSTANCE, Opcode.IGET_OBJECT, Opcode.MOVE_OBJECT, Opcode.CHECK_CAST,
            Opcode.INVOKE_STATIC, Opcode.CHECK_CAST, Opcode.IGET_OBJECT, Opcode.INVOKE_DIRECT,
            Opcode.IPUT_OBJECT, Opcode.SGET_OBJECT, Opcode.INVOKE_VIRTUAL,
        )
        val end = start + pattern.size
        check(referenceAt(start - 1) == "$owner->destoryVoiceBar()V" &&
            instructions.drop(start).take(pattern.size).map { it.opcode } == pattern &&
            referenceAt(start + 7) ==
                "$voice-><init>(Lcom/baidu/baidumaps/poi/newpoi/home/PoiSearchUIComponent;Landroidx/databinding/ObservableField;)V" &&
            referenceAt(start + 8) == "$owner->voiceBar:$voice" &&
            instructions.getOrNull(end)?.opcode == Opcode.RETURN_VOID &&
            implementation.tryBlocks.isEmpty() &&
            instructions.filterIsInstance<BuilderOffsetInstruction>().none {
                it.target.location.index in start until end
            }) { "Unexpected search voice bar creation path" }

        // Keep the previous bar cleanup and native keyboard lifecycle.
        method.removeInstructions(start, pattern.size)
    }
}
