package app.sjshb57.patches.tieba.feed

import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.skipForumThreadsWhen
import app.sjshb57.patches.tieba.skipHomeThreadsWhen

@Suppress("unused")
val hideVideoPostsPatch = patch(
    name = "Hide Video Posts",
    description = "Filters video posts from the home and forum feeds.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Feed")

    execute {
        skipHomeThreadsWhen("isVideoThreadType")
        skipForumThreadsWhen("isVideoThreadType")
    }
}
