package app.sjshb57.patches.tieba.forum

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.shared.registerName
import app.sjshb57.patches.tieba.calls
import app.sjshb57.patches.tieba.hasString
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

@Suppress("unused")
val hideRecommendedForumsPatch = patch(
    name = "Hide Recommended Forums",
    description = "Hides recommended forum cards in home and forum feeds.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Forum")

    execute {
        val home = "Lcom/baidu/tieba/homepage/concern/data/RecommendBarCardModel;"
        mutableClassDefBy(home).methods.single {
            it.returnType == "Z" && it.parameterTypes == listOf("Ltbclient/DiscoverHotForum;", "I")
        }.returnEarly(false)

        val parser = "Lcom/baidu/tieba/forum/data/protobuf/BaseForumResParser;"
        mutableClassDefBy(parser).methods.single {
            it.returnType == "V" && it.hasString("recommend_forum") &&
                it.calls("Lcom/baidu/tieba/forum/strategy/RecommendForumShowStrategy;")
        }.returnEarly()

        val factory = "Lcom/baidu/tieba/feed/data/factory/BaseSidewayDataFactory;"
        val scene = "Lcom/baidu/tieba/homepage/service/RecForumService\$RecForumScene;"
        val card = mutableClassDefBy(factory).methods.single {
            it.parameterTypes == listOf("Ltbclient/LayoutFactory;", "Ljava/util/Map;") && it.hasString("recommend_forum")
        }
        val instructions = checkNotNull(card.implementation).instructions
        val frequency = instructions.indices.single {
            instructions[it].getReference<StringReference>()?.string == "show_frequency"
        }
        val result = (0 until frequency).single {
            instructions[it].getReference<MethodReference>()?.returnType == scene
        } + 1
        check(instructions[result].opcode == Opcode.MOVE_RESULT_OBJECT)
        val feedback = (0 until result).single {
            instructions[it].opcode == Opcode.IGET_OBJECT &&
                instructions[it].getReference<FieldReference>()?.toString() ==
                "Ltbclient/SidewayLayout;->feedback:Ltbclient/FeedFeedback;"
        }
        val source = card.registerName((instructions[result] as OneRegisterInstruction).registerA)
        card.addInstructions(result + 1, """
            move-object/from16 t0, $source
            sget-object t1, $scene->DEFAULT_PERSONALIZE:$scene
            if-eq t0, t1, :keep
            const/4 t0, 0x0
            return-object t0
            :keep
        """)
        val info = card.registerName((instructions[feedback] as OneRegisterInstruction).registerA)
        card.addInstructions(feedback + 1, """
            move-object/from16 t0, $info
            if-eqz t0, :keep
            iget-object t0, t0, Ltbclient/FeedFeedback;->type:Ljava/lang/String;
            const-string t1, "recommend_forum"
            invoke-virtual {t1, t0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result t0
            if-eqz t0, :keep
            const/4 t0, 0x0
            return-object t0
            :keep
        """)
    }
}
