package app.sjshb57.patches.tieba.ads

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getMutableMethod
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.callsMethod
import app.sjshb57.patches.tieba.hasString
import app.sjshb57.patches.tieba.referenceIndex
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val hideSplashAdsPatch = patch(
    name = "Hide Splash Ads",
    description = "Uses the built-in splash skip path on startup and resume.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Ads")

    execute {
        // Take the existing disabled branch so both launchers receive the close callback.
        val splash = classDefByStrings("ad_baichuan_open").flatMap { it.methods }.single {
            it.returnType == "V" && it.parameterTypes.isEmpty() && it.hasString("ad_baichuan_open") &&
                it.callsMethod("Lcom/baidu/adp/lib/featureSwitch/SwitchManager;", "findType") &&
                it.callsMethod("Lcom/baidu/adp/framework/MessageManager;", "findTask")
        }.getMutableMethod()
        val call = splash.referenceIndex(
            Opcode.INVOKE_VIRTUAL,
            "Lcom/baidu/adp/lib/featureSwitch/SwitchManager;->findType(Ljava/lang/String;)I"
        )
        val result = splash.instructions[call + 1] as OneRegisterInstruction
        val branch = splash.instructions[call + 2] as OneRegisterInstruction
        check(result.opcode == Opcode.MOVE_RESULT && branch.opcode == Opcode.IF_NEZ &&
            result.registerA == branch.registerA && splash.instructions[call + 5].opcode == Opcode.RETURN_VOID)
        splash.removeInstruction(call + 2)

        val marker = "TestTest => hotSplashMaxTime: "
        classDefByStrings(marker).flatMap { it.methods }.single {
            it.returnType == "Z" && it.parameterTypes.isEmpty() && it.hasString(marker) && it.hasString(" interval: ")
        }.getMutableMethod().returnEarly(false)
    }
}
