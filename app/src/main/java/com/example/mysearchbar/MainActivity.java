package com.example.mysearchbar;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.searchbar.*;
public class MainActivity extends AppCompatActivity {

    private SearchBar searchBar1, searchBar2, searchBar3;
    private TextView tvSearchResult;
    private Button btnTestMethods, btnClearAll;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 初始化View
        initViews();

        // 设置搜索监听器
        setupSearchListeners();

        // 设置按钮点击事件
        setupButtonListeners();
    }

    private void initViews() {
        searchBar1 = findViewById(R.id.searchBar1);
        searchBar2 = findViewById(R.id.searchBar2);
        searchBar3 = findViewById(R.id.searchBar3);
        tvSearchResult = findViewById(R.id.tvSearchResult);
        btnTestMethods = findViewById(R.id.btnTestMethods);
        btnClearAll = findViewById(R.id.btnClearAll);
    }

    private void setupSearchListeners() {
        // 为第一个SearchBar设置搜索监听
        searchBar1.setOnSearchListener(new SearchBar.OnSearchListener() {
            @Override
            public void onSearch(String keyword) {
                String result = "SearchBar1 搜索: " + keyword;
                tvSearchResult.setText(result);
                Toast.makeText(MainActivity.this, result, Toast.LENGTH_SHORT).show();
            }
        });

        // 为第二个SearchBar设置搜索监听
        searchBar2.setOnSearchListener(new SearchBar.OnSearchListener() {
            @Override
            public void onSearch(String keyword) {
                String result = "SearchBar2 搜索: " + keyword;
                tvSearchResult.setText(result);
                Toast.makeText(MainActivity.this, result, Toast.LENGTH_SHORT).show();
            }
        });

        // 为第三个SearchBar设置搜索监听
        searchBar3.setOnSearchListener(new SearchBar.OnSearchListener() {
            @Override
            public void onSearch(String keyword) {
                String result = "SearchBar3 搜索: " + keyword;
                tvSearchResult.setText(result);
                Toast.makeText(MainActivity.this, result, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupButtonListeners() {
        // 测试公共方法的按钮
        btnTestMethods.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                testPublicMethods();
            }
        });

        // 清空所有SearchBar的按钮
        btnClearAll.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                searchBar1.clearSearchText();
                searchBar2.clearSearchText();
                searchBar3.clearSearchText();
                tvSearchResult.setText("已清空所有搜索框");
                Toast.makeText(MainActivity.this, "已清空所有搜索框", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void testPublicMethods() {
        // 1. 测试边框和背景相关方法
        searchBar1.setBorderColor(0xFFFF5722); // 设置橙色边框
        searchBar1.setBorderWidth(3f); // 设置边框宽度为3sp
        searchBar1.setSearchBarBackgroundColor(0xFFF0F0F0);

        // 2. 测试圆角
        searchBar1.setCornerRadius(12f); // 设置为12sp圆角

        // 3. 测试Logo相关方法
        searchBar1.setLogoColor(0xFF2196F3); // 设置Logo颜色为蓝色
        searchBar1.setLogoSize(28f, 28f); // 设置Logo尺寸
        searchBar1.setLogoVisibility(View.VISIBLE);
        searchBar1.setLogoMargin(8f, 8f, 8f, 8f);

        // 4. 测试EditText相关方法
        searchBar1.setHint("动态设置的提示文字...");
        searchBar1.setHintColor(0xFF757575);
        searchBar1.setEditTextColor(0xFF212121);
        searchBar1.setEditTextSize(18f);
        searchBar1.setEditMarginHorizontal(12f, 12f);

        // 5. 测试搜索图标相关方法
        searchBar1.setSearchIconColor(0xFF4CAF50); // 设置搜索图标为绿色
        searchBar1.setSearchIconSize(32f, 32f);
        searchBar1.setSearchIconMarginHorizontal(8f, 8f);

        // 6. 测试文本操作方法
        searchBar1.setSearchText("测试文本");
        String currentText = searchBar1.getSearchText();
        Toast.makeText(this, "当前文本: " + currentText, Toast.LENGTH_SHORT).show();

        // 7. 测试显示/隐藏搜索图标
        searchBar1.showSearchIcon();

        // 8. 测试键盘控制
        searchBar1.showKeyboard(); // 显示键盘

        // 动态修改第二个SearchBar
        searchBar2.setBorderColorResource(android.R.color.holo_red_dark);
        searchBar2.setCornerRadius(20f);

        // 动态修改第三个SearchBar
        searchBar3.setSearchBarBackgroundColorResource(android.R.color.holo_blue_light);

        Toast.makeText(this, "已测试所有公共方法", Toast.LENGTH_LONG).show();
    }

    @Override
    protected void onPause() {
        super.onPause();
        // 在Activity暂停时隐藏键盘
        searchBar1.hideKeyboard();
        searchBar2.hideKeyboard();
        searchBar3.hideKeyboard();
    }
}
