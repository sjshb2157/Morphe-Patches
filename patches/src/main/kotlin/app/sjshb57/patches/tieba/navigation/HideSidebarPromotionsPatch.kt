package app.sjshb57.patches.tieba.navigation

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.hasString
import com.android.tools.smali.dexlib2.AccessFlags

@Suppress("unused")
val hideSidebarPromotionsPatch = patch(
    name = "Hide Sidebar Promotions",
    description = "Hides sign-in rewards, campaign tasks, mini apps, games, store and wallet entries in the sidebar.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Navigation")

    execute {
        val sidebar = "Lcom/baidu/tieba/sidebar/SideBarWebView;"
        val loaded = mutableClassDefBy(sidebar).methods.single {
            AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "V" && it.hasString("loadingView") &&
                it.parameterTypes == listOf(sidebar, "Landroid/webkit/WebView;", "Ljava/lang/String;")
        }
        loaded.addInstructions(0, """
            if-eqz p1, :done
            const-string t0, "$sidebarFilter"
            const/4 t1, 0x0
            invoke-virtual {p1, t0, t1}, Landroid/webkit/WebView;->evaluateJavascript(Ljava/lang/String;Landroid/webkit/ValueCallback;)V
            :done
        """)
    }
}

private val sidebarFilter = """
    (() => {
        if (!location.pathname.endsWith('/mainSidebar') || document.getElementById('morphe-sidebar')) return;
        const style = document.createElement('style');
        style.id = 'morphe-sidebar';
        style.textContent = '[data-morphe-promo]{display:none!important}';
        document.head.appendChild(style);
        const sections = [
            ['连续签到有额外奖励', '更多任务'],
            ['限时活动任务', '去完成'],
            ['小应用', '小应用广场'],
            ['游戏中心', '游戏大厅']
        ];
        const filter = () => {
            let inTools = false;
            for (const el of document.body.querySelectorAll('div,section,article,li,a,span,p,h2,h3')) {
                const text = el.textContent.replace(/\\s+/g, '');
                if (text.startsWith('社区工具')) inTools = true;
                if (text === '隐私设置' || text.startsWith('社区资产') || text.startsWith('休闲娱乐')) inTools = false;
                const tool = inTools && (text === '小卖部步行街' || text === '度小满钱包');
                const card = !/成为贴吧会员|关注的吧|社区工具|我的关注|隐私设置|社区资产|休闲娱乐/.test(text) &&
                    sections.some(([title, action]) => text.startsWith(title) && text.indexOf(action, title.length) >= 0);
                el.toggleAttribute('data-morphe-promo', tool || card);
            }
        };
        filter();
        new MutationObserver(filter).observe(document.body, {childList:true, subtree:true, characterData:true});
    })();
""".trimIndent().replace('\n', ' ')
