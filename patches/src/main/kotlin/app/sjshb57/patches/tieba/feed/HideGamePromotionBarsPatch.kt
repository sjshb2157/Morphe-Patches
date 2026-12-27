package app.sjshb57.patches.tieba.feed

import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.forumDataConverter
import app.sjshb57.patches.tieba.readsObject
import app.sjshb57.patches.tieba.skipOptionalField

@Suppress("unused")
val hideGamePromotionBarsPatch = patch(
    name = "Hide Game Promotion Bars",
    description = "Hides game download and reservation bars at the bottom of forums and posts.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Feed")

    execute {
        val field = "bottom_game_bar:Ltbclient/BottomGameBar;"
        forumDataConverter("Ltbclient/FrsPage/DataRes;->$field").returnEarly(null)

        val data = "Ltbclient/PbPage/DataRes;"
        val parser = classDefByStrings("game_ext").flatMap { it.methods }.single {
            it.parameterTypes == listOf(data) && it.returnType == "V" && it.readsObject("$data->$field")
        }
        mutableClassDefBy(parser.definingClass).methods.single { it == parser }.skipOptionalField(data, "bottom_game_bar")
    }
}
