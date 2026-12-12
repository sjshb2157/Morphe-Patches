package app.sjshb57.patches.baidumap.search

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.sjshb57.patches.baidumap.baiduMapMethod
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.shared.registerName
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val hideSearchDetailAiTabPatch = patch(
    name = "Hide Search Detail AI Tab",
    description = "Hides the AI assistant tab on the place detail page.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_MAP)
    category("Search")
    extendWith("extensions/baidumap/diagnostics.mpe")

    execute {
        val callback = "Lcom/baidu/mapframework/braavos/CallbackContext;"
        val method = baiduMapMethod(
            "poi/newpoi/detail/presenter/PoiDetailTitlePresenter",
            "dispatchMessage(Ljava/lang/String;Lorg/json/JSONArray;$callback)V"
        )
        val instructions = checkNotNull(method.implementation).instructions
        val index = instructions.indices.single { i ->
            instructions[i].opcode == Opcode.INVOKE_VIRTUAL &&
                instructions[i].getReference<MethodReference>()?.toString() ==
                "Lcom/baidu/entity/pb/Template;->getDetailheadH5TabData()Ljava/lang/String;" &&
                instructions.getOrNull(i + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT &&
                instructions.getOrNull(i + 2)?.opcode == Opcode.INVOKE_VIRTUAL &&
                instructions[i + 2].getReference<MethodReference>()?.toString() ==
                "$callback->success(Ljava/lang/String;)V"
        }
        val result = instructions[index + 1] as OneRegisterInstruction
        val call = instructions[index + 2] as FiveRegisterInstruction
        check(call.registerCount == 2 && call.registerD == result.registerA) {
            "Unexpected detail tab callback data flow"
        }
        val register = method.registerName(result.registerA)
        method.addInstructions(index + 2, """
            invoke-static/range {$register .. $register}, Lapp/morphe/extension/baidumap/search/SearchDetailAiTabFilter;->filter(Ljava/lang/String;)Ljava/lang/String;
            move-result-object $register
        """.trimIndent())
    }
}
