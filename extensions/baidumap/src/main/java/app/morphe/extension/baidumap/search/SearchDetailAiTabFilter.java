package app.morphe.extension.baidumap.search;

import android.util.Log;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public final class SearchDetailAiTabFilter {
    private static final String TAG = "MorpheSearchDetailAiTab";

    private SearchDetailAiTabFilter() {}

    public static String filter(String json) {
        if (json == null || !json.contains("titleBarList")) return json;
        try {
            JSONObject root = new JSONObject(json);
            JSONArray tabs = root.optJSONArray("titleBarList");
            if (tabs == null) return json;

            JSONArray filtered = new JSONArray();
            JSONObject fallback = null;
            boolean hasActive = false;
            for (int i = 0; i < tabs.length(); i++) {
                JSONObject tab = tabs.optJSONObject(i);
                if (tab != null && isAiTab(tab)) continue;
                filtered.put(tabs.opt(i));
                if (tab != null) {
                    if (fallback == null || "地点详情".equals(tab.optString("text"))) {
                        fallback = tab;
                    }
                    hasActive |= isActive(tab.opt("active"));
                }
            }
            if (filtered.length() == tabs.length() || fallback == null) return json;
            if (!hasActive) fallback.put("active", 1);
            root.put("titleBarList", filtered);
            return root.toString();
        } catch (JSONException e) {
            Log.w(TAG, "Failed to filter detail tab data", e);
            return json;
        }
    }

    private static boolean isAiTab(JSONObject tab) {
        return "问一问AI".equalsIgnoreCase(tab.optString("text").replaceAll("\\s+", ""));
    }

    private static boolean isActive(Object value) {
        if (value instanceof String) {
            String text = ((String) value).trim();
            return !text.isEmpty() && !"0".equals(text) && !"false".equalsIgnoreCase(text);
        }
        return value != null && value != JSONObject.NULL && !Boolean.FALSE.equals(value)
            && (!(value instanceof Number) || ((Number) value).doubleValue() != 0);
    }
}
