package app.sjshb57.patches.baidumap.navigation

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getMutableMethod
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.registersUsed
import app.sjshb57.patches.baidumap.hasBranchTargetIn
import app.sjshb57.patches.baidumap.referenceIndex
import app.sjshb57.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction20t
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val hideBusTaxiAnimationPatch = patch(
    name = "Hide Bus Taxi Animation",
    description = "Hides the animated taxi shortcut icon on bus route detail pages while retaining the taxi button.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_MAP)
    category("Navigation")

    execute {
        val owner = "Lcom/baidu/baidumaps/route/bus/widget/BSDPageBottomFourthView;"
        val image = "Lcom/baidu/mapframework/widget/AsyncImageView;"
        val loader = "Lcom/baidu/mapframework/imageloader/ImageLoader;"
        val builder = "Lcom/baidu/mapframework/imageloader/config/ImageConfig\$ConfigBuilder;"
        val dynamicField = "$owner->mDynamicIconUrl:Ljava/lang/String;"
        val staticField = "$owner->mStaticIconUrl:Ljava/lang/String;"
        val imageField = "$owner->mTaxiImg:$image"
        val method = classDefBy(owner).methods.single {
            it.name == "setTaxiImg" && it.returnType == "V" && it.parameterTypes.isEmpty()
        }.getMutableMethod()
        val gifIndex = method.referenceIndex(
            Opcode.INVOKE_DIRECT,
            "$owner->processGif(Ljava/lang/String;Ljava/lang/String;)V"
        )
        val implementation = checkNotNull(method.implementation)
        val instructions = implementation.instructions

        fun loadIndex(field: String): Int = instructions.indices.single { i ->
            val imageRead = instructions.getOrNull(i - 2)
            val urlRead = instructions.getOrNull(i - 1)
            val call = instructions[i]
            imageRead?.opcode == Opcode.IGET_OBJECT &&
                imageRead.getReference<FieldReference>()?.toString() == imageField &&
                urlRead?.opcode == Opcode.IGET_OBJECT &&
                urlRead.getReference<FieldReference>()?.toString() == field &&
                call.opcode == Opcode.INVOKE_VIRTUAL &&
                call.getReference<MethodReference>()?.toString() == "$image->loadImageUrl(Ljava/lang/String;)V" &&
                imageRead.registersUsed.last() == method.p0Register &&
                urlRead.registersUsed.last() == method.p0Register &&
                call.registersUsed == listOf(imageRead.registersUsed.first(), urlRead.registersUsed.first())
        }

        val dynamic = loadIndex(dynamicField)
        val static = loadIndex(staticField)
        val staticPath = instructions.getOrNull(dynamic - 6) as? BuilderOffsetInstruction
        val emptyPath = instructions.getOrNull(dynamic - 3) as? BuilderOffsetInstruction
        val gifEnd = instructions.getOrNull(gifIndex + 1) as? BuilderOffsetInstruction
        val dynamicEnd = instructions.getOrNull(dynamic + 1) as? BuilderOffsetInstruction
        val gifRegisters = instructions[gifIndex].registersUsed
        check(gifIndex < dynamic && dynamic < static &&
            gifRegisters.size == 3 && gifRegisters.first() == method.p0Register &&
            instructions[gifIndex - 2].opcode == Opcode.IGET_OBJECT &&
            instructions[gifIndex - 2].getReference<FieldReference>()?.toString() == dynamicField &&
            instructions[gifIndex - 2].registersUsed == listOf(gifRegisters[1], gifRegisters[0]) &&
            instructions[gifIndex - 1].opcode == Opcode.IGET_OBJECT &&
            instructions[gifIndex - 1].getReference<FieldReference>()?.toString() == staticField &&
            instructions[gifIndex - 1].registersUsed == listOf(gifRegisters[2], gifRegisters[0]) &&
            staticPath?.opcode == Opcode.IF_EQZ && emptyPath?.opcode == Opcode.IF_NEZ &&
            staticPath.target.location.index == dynamic + 2 &&
            emptyPath.target.location.index == dynamic + 2 &&
            instructions[dynamic + 2].opcode == Opcode.IGET_OBJECT &&
            instructions[dynamic + 2].getReference<FieldReference>()?.toString() == staticField &&
            gifEnd?.opcode == Opcode.GOTO && dynamicEnd?.opcode == Opcode.GOTO &&
            gifEnd.target.location.index == static + 1 &&
            dynamicEnd.target.location.index == static + 1 &&
            instructions[static + 1].opcode == Opcode.RETURN_VOID &&
            implementation.tryBlocks.isEmpty() &&
            !instructions.hasBranchTargetIn(dynamic..dynamic)) {
            "Unexpected bus taxi icon selection flow"
        }

        val (receiver, url) = instructions[dynamic].registersUsed
        check(receiver != url && maxOf(receiver, url) < method.p0Register &&
            method.p0Register <= 15) { "Unexpected bus taxi icon register layout" }
        val scratch = (0 until method.p0Register).first { it != receiver && it != url }

        method.replaceInstruction(gifIndex, BuilderInstruction20t(Opcode.GOTO_16, staticPath.target))
        method.replaceInstruction(dynamic, "invoke-virtual {v$scratch, v$receiver}, $builder->into(Landroid/view/View;)V")
        method.addInstructions(dynamic, """
            invoke-virtual {v$receiver}, Landroid/view/View;->getContext()Landroid/content/Context;
            move-result-object v$scratch
            invoke-virtual {v$scratch}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;
            move-result-object v$scratch
            invoke-static {v$scratch}, $loader->with(Landroid/content/Context;)$builder
            move-result-object v$scratch
            invoke-virtual {v$scratch, v$url}, $builder->load(Ljava/lang/Object;)$builder
            move-result-object v$scratch
            invoke-virtual {v$scratch}, $builder->asBitmap()$builder
            move-result-object v$scratch
            invoke-virtual {v$receiver}, $image->getmImageView()Landroid/widget/ImageView;
            move-result-object v$receiver
        """.trimIndent())
    }
}
