package app.sjshb57.patches.tieba.navigation

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.hasString
import app.sjshb57.patches.tieba.referenceIndex
import app.sjshb57.patches.tieba.tiebaMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

@Suppress("unused")
val hidePromotionalRedDotsPatch = patch(
    name = "Hide Promotional Red Dots",
    description = "Hides promotional red dots on the home, profile and membership tabs while keeping unread notifications.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Navigation")

    execute {
        fun ignore(method: String, vararg fields: String) {
            val notify = tiebaMethod("redtip/PersonRedTipManager", "$method()V")
            for (field in fields) {
                notify.clearFlag(Opcode.IGET_BOOLEAN, "${notify.definingClass}->$field:Z")
            }
        }
        ignore("initTabTip", "mShowSettingTip")
        ignore("syncPersonTip", "mShowSettingTip", "mShowMemberTip", "mShowActivityTip", "mShowNewGodInvitedTip")
        ignore("updateTabTip", "mHasNewVersion", "mIsShowActivityNewMsg")

        val strip = "homepage/framework/indicator/PagerSlidingTabStrip"
        val draw = tiebaMethod(strip, "onDraw(Landroid/graphics/Canvas;)V")
        for (setter in listOf("setShowHotTopicRedTip(Z)V", "setYouLiaoTabRedDotShow(I)V")) {
            val method = tiebaMethod(strip, setter)
            val flag = checkNotNull(method.implementation).instructions.single {
                it.opcode == Opcode.IPUT_BOOLEAN || it.opcode == Opcode.IPUT
            }.getReference<FieldReference>()!!
            draw.clearFlag(if (flag.type == "Z") Opcode.IGET_BOOLEAN else Opcode.IGET, flag.toString())
        }

        val marker = "maintab_member_center_red_tip_"
        val listener = classDefByStrings(marker).single {
            it.type.startsWith("Lcom/baidu/tieba/memberCenter/index/MemberCenterDelegateStatic\$")
        }
        mutableClassDefBy(listener).methods.single { it.name == "onMessage" && it.hasString(marker) }.returnEarly()
    }
}

private fun MutableMethod.clearFlag(opcode: Opcode, field: String) {
    val index = referenceIndex(opcode, field)
    val read = checkNotNull(implementation).instructions[index] as TwoRegisterInstruction
    replaceInstruction(index, BuilderInstruction11n(Opcode.CONST_4, read.registerA, 0))
}
