package com.example.searchbar;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.List;

/**
 * 搜索历史存储。

 * 使用 SharedPreferences + JSONArray，最多保留 maxCount 条，
 * 新词插入到最前，重复词移到最前。

 * SharedPreferences 不支持 List，用 JSONArray 序列化成字符串存储是常见做法。
 */
final class SearchHistoryManager {

    private static final String PREF_NAME = "search_bar_history";
    private static final String KEY_HISTORY = "history";

    private final SharedPreferences prefs;
    private final int maxCount;

    SearchHistoryManager(Context context, int maxCount) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        this.maxCount = Math.max(1, maxCount);
    }

    /** 读取全部历史，最新在前 */
    List<String> load() {
        String raw = prefs.getString(KEY_HISTORY, null);
        if (raw == null || raw.isEmpty()) {
            return new ArrayList<>();
        }
        List<String> list = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(raw);
            for (int i = 0; i < array.length(); i++) {
                String item = array.optString(i, null);
                if (item != null && !item.isEmpty()) {
                    list.add(item);
                }
            }
        } catch (JSONException ignored) {
        }
        return list;
    }

    /** 添加一条历史：已存在则移到最前，超出 maxCount 丢弃最旧的 */
    void add(String keyword) {
        if (keyword == null) return;
        String trimmed = keyword.trim();
        if (trimmed.isEmpty()) return;

        List<String> list = load();
        list.remove(trimmed);
        list.add(0, trimmed);
        while (list.size() > maxCount) {
            list.remove(list.size() - 1);
        }
        save(list);
    }

    /** 删除单条 */
    void remove(String keyword) {
        List<String> list = load();
        if (list.remove(keyword)) {
            save(list);
        }
    }

    /** 清空全部 */
    void clear() {
        prefs.edit().remove(KEY_HISTORY).apply();
    }

    private void save(List<String> list) {
        JSONArray array = new JSONArray();
        for (String s : list) {
            array.put(s);
        }
        prefs.edit().putString(KEY_HISTORY, array.toString()).apply();
    }
}
