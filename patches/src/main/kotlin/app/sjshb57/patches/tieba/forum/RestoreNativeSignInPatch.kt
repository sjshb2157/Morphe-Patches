package app.sjshb57.patches.tieba.forum

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.hasString
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

@Suppress("unused")
val restoreNativeSignInPatch = patch(
    name = "Restore Native One-Click Sign-In",
    description = "Opens the original native one-click sign-in page instead of the web promotion page.",
    default = false
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Forum")

    execute {
        val url = "https://tieba.baidu.com/mo/q/hybrid-business-vip/oneClickSign?nonavigationbar=1&customfullscreen=1&loadingSignal=1"
        for (owner in listOf(
            "Lcom/baidu/tbadk/dispatcher/OneKeySignDispatcher;",
            "Lcom/baidu/tieba/homepage/personalize/view/HomePageRecentForumLayout;"
        )) {
            val method = mutableClassDefBy(owner).methods.single { it.hasString(url) }
            val instructions = method.implementation!!.instructions
            val index = instructions.indices.single {
                instructions[it].getReference<StringReference>()?.string == url
            }
            val register = (instructions[index] as OneRegisterInstruction).registerA
            method.replaceInstruction(index, "const-string v$register, \"onekeysign:\"")
        }
    }
}
