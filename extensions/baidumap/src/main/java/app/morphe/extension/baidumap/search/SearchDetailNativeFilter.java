package app.morphe.extension.baidumap.search;

import java.util.ArrayList;
import java.util.List;

public final class SearchDetailNativeFilter {
    private SearchDetailNativeFilter() {}

    public static List<?> filterAiTabs(List<?> tabs) {
        return filter(tabs, true);
    }

    public static List<?> filterToolbarButtons(List<?> buttons) {
        return filter(buttons, false);
    }

    private static List<?> filter(List<?> items, boolean tabs) {
        if (items == null || items.isEmpty()) return items;
        try {
            List<Object> filtered = new ArrayList<>(items.size());
            boolean hasRetainedItem = false;
            for (Object item : items) {
                if (item != null) {
                    Object value = item.getClass().getMethod("getText").invoke(item);
                    if (value instanceof String) {
                        String text = ((String) value).trim();
                        if (tabs ? "问一问AI".equalsIgnoreCase(text.replaceAll("\\s+", ""))
                                : "写评论".equals(text) || "报错".equals(text)) {
                            continue;
                        }
                    }
                    hasRetainedItem = true;
                }
                filtered.add(item);
            }
            if (filtered.size() == items.size() || (tabs && !hasRetainedItem)) return items;
            return filtered;
        } catch (ReflectiveOperationException | SecurityException | LinkageError ignored) {
            return items;
        }
    }
}
