package app.sjshb57.patches.tieba.privacy

import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.callsMethod

@Suppress("unused")
val disableClipboardCommandsPatch = patch(
    name = "Disable Clipboard Commands",
    description = "Disables automatic clipboard checks for Baidu share tokens.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Privacy")

    execute {
        val token = mutableClassDefBy("Lcom/baidu/tbadk/BdToken/BdTokenController;")
        token.methods.single {
            it.parameterTypes == listOf("J") && it.returnType == "V" &&
                it.callsMethod("Lcom/baidu/tbadk/switchs/AsyncGetClipboardSwitch;", "isOn")
        }.returnEarly()
        val readers = token.methods.filter {
            it.callsMethod("Lcom/baidu/tbadk/core/util/UtilHelper;", "getClipBoardContent")
        }
        readers.single { it.returnType == "Ljava/lang/String;" }.returnEarly(null)
        readers.single { it.returnType == "Z" }.returnEarly(false)
    }
}
