package app.sjshb57.patches.tieba.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.sjshb57.patches.tieba.hasString

internal fun hideWebPromotions(page: String, css: String) {
    val marker = "WebViewClient onPageFinished"
    val client = classDefByStrings(marker).single()
    val finished = mutableClassDefBy(client).methods.single {
        it.name == "onPageFinished" && it.returnType == "V" && it.hasString(marker) &&
            it.parameterTypes == listOf("Landroid/webkit/WebView;", "Ljava/lang/String;")
    }
    val script = "(function(){if(document.getElementById('morphe-tieba-style'))return;" +
        "var s=document.createElement('style');s.id='morphe-tieba-style';" +
        "s.textContent='$css';document.head.appendChild(s)})()"
    finished.addInstructions(0, """
        if-eqz p1, :keep
        if-eqz p2, :keep
        const-string t0, "https://tieba.baidu.com/mo/q/$page"
        invoke-virtual {p2, t0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
        move-result t0
        if-eqz t0, :keep
        const-string t0, "$script"
        const/4 t1, 0x0
        invoke-virtual {p1, t0, t1}, Landroid/webkit/WebView;->evaluateJavascript(Ljava/lang/String;Landroid/webkit/ValueCallback;)V
        :keep
    """)
}
