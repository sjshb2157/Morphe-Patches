package app.sjshb57.extension.tieba;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.view.View;
import android.widget.PopupMenu;
import android.widget.Toast;

import java.util.WeakHashMap;

public final class VideoLinkMenu {
    private static final WeakHashMap<View, String> links = new WeakHashMap<>();

    private VideoLinkMenu() {}

    public static void attach(View view, String url) {
        if (view == null) return;
        boolean valid = url != null && (url.startsWith("https://") || url.startsWith("http://"));
        if (view.isLongClickable()) {
            if (links.containsKey(view)) links.put(view, valid ? url : null);
            return;
        }
        if (!valid) return;

        links.put(view, url);
        view.setOnLongClickListener(anchor -> {
            if (links.get(anchor) == null) return false;
            PopupMenu menu = new PopupMenu(anchor.getContext(), anchor);
            menu.getMenu().add("复制视频直链").setOnMenuItemClickListener(item -> {
                String current = links.get(anchor);
                if (current == null) return false;
                Context context = anchor.getContext();
                ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
                if (clipboard != null) {
                    clipboard.setPrimaryClip(ClipData.newPlainText("视频直链", current));
                    Toast.makeText(context, "已复制视频直链", Toast.LENGTH_SHORT).show();
                }
                return true;
            });
            menu.show();
            return true;
        });
    }
}
