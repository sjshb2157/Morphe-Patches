package app.sjshb57.patches.qqmusic.my

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities

private const val MY_ASSETS_VIEW = "Lcom/tencent/qqmusiclite/ui/MyAssetsView;"
private object VipCenterBottomEntryFingerprint : Fingerprint(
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
val hideVipCenterBottomEntryPatch = patch(
    name = "Hide Membership Center Bottom Entry",
    description = "Hides the bottom membership center entry on the My page.",
    default = true
) {
    compatibleWith(AppCompatibilities.MI_MUSIC)
    category("My page")

    execute {
        val target = VipCenterBottomEntryFingerprint.matchAll().single()
        val match = target.instructionMatches.last()

        target.method.addInstructions(
            match.index + 1,
            """
                move-object/from16 t0, p0
                iget-object t0, t0, Lcom/tencent/qqmusiclite/ui/MyAssetsView;->loginLayoutViewHolder:Lcom/tencent/qqmusiclite/ui/LoginLayoutViewHolder;
                invoke-virtual { t0 }, Lcom/tencent/qqmusiclite/ui/LoginLayoutViewHolder;->getRootView()Landroid/view/View;
                move-result-object t0
                sget t1, Lcom/tencent/qqmusiclite/R${'$'}id;->vip_center_bottom:I
                invoke-virtual { t0, t1 }, Landroid/view/View;->findViewById(I)Landroid/view/View;
                move-result-object t0
                if-eqz t0, :skip_vip_center_bottom
                const/16 t1, 0x8
                invoke-virtual { t0, t1 }, Landroid/view/View;->setVisibility(I)V
                :skip_vip_center_bottom
            """
        )
    }
}
