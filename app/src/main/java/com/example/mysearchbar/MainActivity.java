package com.example.mysearchbar;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import com.example.searchbar.*;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

/**
 * SearchBar 测试 Activity。
 *
 * <p>覆盖以下功能：</p>
 * <ul>
 *     <li>搜索回调（键盘搜索、搜索图标点击、历史条目点击）</li>
 *     <li>程序化设置 / 清空文本</li>
 *     <li>显示 / 清空搜索历史</li>
 *     <li>显示 / 隐藏软键盘</li>
 *     <li>切换“搜索后清空输入框”开关</li>
 *     <li>动态切换主题色（边框、光标、搜索图标、Logo、历史条目）</li>
 *     <li>动态修改历史最大条数</li>
 * </ul>
 */
public class MainActivity extends AppCompatActivity {

    private SearchBar searchBar;
    private TextView tvLog;

    /** “搜索后清空输入框”开关的当前状态 */
    private boolean clearAfterSearch = false;

    /** 主题切换循环计数 */
    private int themeIndex = 0;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        searchBar = findViewById(R.id.searchBar);
        tvLog = findViewById(R.id.tvLog);

        // 1. 搜索回调
        searchBar.setOnSearchListener(keyword -> {
            log("搜索回调：keyword=\"" + keyword + "\"");
            // 真实业务在这里发起搜索请求
        });

        // 2. 程序化设置文本
        Button btnSetText = findViewById(R.id.btnSetText);
        btnSetText.setOnClickListener(v -> {
            searchBar.setSearchText("蓝牙耳机");
            log("已设置文本：蓝牙耳机");
        });

        // 3. 清空输入框
        Button btnClearText = findViewById(R.id.btnClearText);
        btnClearText.setOnClickListener(v -> {
            searchBar.clearSearchText();
            log("已清空输入框，当前 getSearchText()=\"" + searchBar.getSearchText() + "\"");
        });

        // 4. 显示历史弹窗
        Button btnShowHistory = findViewById(R.id.btnShowHistory);
        btnShowHistory.setOnClickListener(v -> {
            searchBar.showHistory();
            log("调用 showHistory()；若历史为空或输入框非空，不会弹出");
        });

        // 5. 清空搜索历史
        Button btnClearHistory = findViewById(R.id.btnClearHistory);
        btnClearHistory.setOnClickListener(v -> {
            searchBar.clearHistory();
            log("已清空搜索历史");
        });

        // 6. 显示键盘
        Button btnShowKeyboard = findViewById(R.id.btnShowKeyboard);
        btnShowKeyboard.setOnClickListener(v -> {
            searchBar.showKeyboard();
            log("调用 showKeyboard()");
        });

        // 7. 隐藏键盘
        Button btnHideKeyboard = findViewById(R.id.btnHideKeyboard);
        btnHideKeyboard.setOnClickListener(v -> {
            searchBar.hideKeyboard();
            log("调用 hideKeyboard()");
        });

        // 8. 切换“搜索后清空输入框”
        Button btnToggleClear = findViewById(R.id.btnToggleClearAfterSearch);
        btnToggleClear.setOnClickListener(v -> {
            clearAfterSearch = !clearAfterSearch;
            searchBar.setClearTextAfterSearch(clearAfterSearch);
            btnToggleClear.setText("切换：搜索后清空输入框（当前："
                    + (clearAfterSearch ? "开" : "关") + "）");
            log("clearTextAfterSearch=" + clearAfterSearch);
        });

        // 9. 主题切换：蓝 / 绿 / 红
        Button btnBlue = findViewById(R.id.btnThemeBlue);
        Button btnGreen = findViewById(R.id.btnThemeGreen);
        Button btnRed = findViewById(R.id.btnThemeRed);

        btnBlue.setOnClickListener(v -> applyTheme("蓝色", "#1976D2"));
        btnGreen.setOnClickListener(v -> applyTheme("绿色", "#388E3C"));
        btnRed.setOnClickListener(v -> applyTheme("红色", "#D32F2F"));

        // 10. 动态修改历史最大条数
        Button btnMaxCount = findViewById(R.id.btnToggleHistory);
        btnMaxCount.setOnClickListener(v -> {
            searchBar.setHistoryMaxCount(5);
            log("已设置 historyMaxCount=5（下次 add 时按新上限裁剪）");
        });
    }

    /**
     * 应用一套主题色：边框、光标、搜索图标、Logo、历史条目文字同步换色。
     *
     * @param name 主题名称，仅用于日志
     * @param hex  颜色十六进制字符串
     */
    private void applyTheme(String name, String hex) {
        int color = Color.parseColor(hex);

        searchBar.setBorderColor(color);
        searchBar.setCursorColor(color);
        searchBar.setSearchIconColor(color);
        searchBar.setLogoColor(color);
        searchBar.setHistoryItemTextColor(color);

        log("已切换主题：" + name + " " + hex);
    }

    /** 更新日志并同步打印到 Logcat，方便观察回调顺序 */
    private void log(String message) {
        tvLog.setText(message);
        android.util.Log.d("SearchBarTest", message);
    }
}
