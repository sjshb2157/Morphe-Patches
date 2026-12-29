package app.sjshb57.patches.tieba.ads

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.callsMethod
import app.sjshb57.patches.tieba.hasString
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val disableAdPreloadingPatch = patch(
    name = "Disable Ad Preloading",
    description = "Skips automatic Bear SDK startup and home and forum ad preloads.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Ads")

    execute {
        val init = mutableClassDefBy("Lcom/baidu/searchbox/task/sync/appcreate/InitBearTask;")
        init.methods.single { it.name == "initBearSdk" && it.returnType == "V" }.returnEarly()

        val startup = mutableClassDefBy("Lcom/baidu/tieba/tblauncher/MainTabActivity;").methods.single {
            it.hasString("personalize") && it.hasString("frs_feed") &&
                it.callsMethod("Lcom/baidu/tbadk/abtest/UbsABTestHelper;", "isGetFunAdPreLoadABTest")
        }
        val ads = classDefByStrings("frs广告位").single { owner ->
            owner.methods.any { it.hasString("pb评论区广告位") }
        }
        val calls = startup.instructions.indices.filter { i ->
            val call = startup.instructions[i].getReference<MethodReference>()
            call?.definingClass == ads.type && call.returnType == "Z" &&
                call.parameterTypes.firstOrNull() == "Landroid/app/Activity;" &&
                startup.instructions[i + 1].opcode != Opcode.MOVE_RESULT
        }
        check(calls.isNotEmpty()) { "Missing startup ad preloads" }
        calls.asReversed().forEach { startup.removeInstruction(it) }
    }
}
