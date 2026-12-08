package app.sjshb57.patches.qqmusic.my

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities

private const val MY_ASSETS_VIEW = "Lcom/tencent/qqmusiclite/ui/MyAssetsView;"
private object VipMembershipInfoFingerprint : Fingerprint(
    definingClass = MY_ASSETS_VIEW,
    name = "<init>",
    returnType = "V",
    filters = listOf(
        methodCall(
            definingClass = MY_ASSETS_VIEW,
            name = "showPopupWindow",
            returnType = "V",
            parameters = listOf("Landroid/view/View;")
        )
    )
)

@Suppress("unused")
val hideVipMembershipInfoPatch = patch(
    name = "Hide Membership Information Text",
    description = "Hides the membership information text on the My page.",
    default = true
) {
    compatibleWith(AppCompatibilities.MI_MUSIC)
    category("My page")

    execute {
        val target = VipMembershipInfoFingerprint.matchAll().single()
        val match = target.instructionMatches.last()

        target.method.addInstructions(
            match.index + 1,
            """
                move-object/from16 t0, p0
                iget-object t0, t0, Lcom/tencent/qqmusiclite/ui/MyAssetsView;->loginLayoutViewHolder:Lcom/tencent/qqmusiclite/ui/LoginLayoutViewHolder;
                invoke-virtual { t0 }, Lcom/tencent/qqmusiclite/ui/LoginLayoutViewHolder;->getRootView()Landroid/view/View;
                move-result-object t0
                sget t1, Lcom/tencent/qqmusiclite/R${'$'}id;->member_info_text:I
                invoke-virtual { t0, t1 }, Landroid/view/View;->findViewById(I)Landroid/view/View;
                move-result-object t0
                if-eqz t0, :skip_vip_membership_info
                const/16 t1, 0x8
                invoke-virtual { t0, t1 }, Landroid/view/View;->setVisibility(I)V
                :skip_vip_membership_info
            """
        )
    }
}
