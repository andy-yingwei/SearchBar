package com.example.searchbar;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.ColorInt;
import androidx.annotation.ColorRes;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;


/**
 * 自定义搜索栏控件
 * ============================================
 * 使用说明：
 * ============================================
 *
 * 【XML布局中使用】
 * 1. 在布局文件中添加SearchBar：
 *    <com.example.searchbar.SearchBar
 *        android:id="@+id/searchBar"
 *        android:layout_width="match_parent"
 *        android:layout_height="wrap_content"
 *        app:mainLayout_padding="8sp"
 *        app:searchBar_cornerRadius="8sp"
 *        app:searchBar_borderWidth="1sp"
 *        app:searchBar_borderColor="@color/blue"
 *        app:edit_hint="请输入关键词..."
 *        app:search_visibility="visible" />
 *
 * 2. 支持的XML属性：
 *    - 边框样式：searchBar_cornerRadius, searchBar_borderWidth, searchBar_borderColor
 *    - 背景颜色：searchBar_backgroundColor
 *    - Logo设置：logo_width, logo_height, logo_visibility, logo_color
 *    - Logo边距：logo_marginStart/Top/End/Bottom
 *    - 输入框设置：edit_marginLeft/Right, edit_hint, edit_hintColor, edit_textSize
 *    - 输入框文本：edit_textColor, edit_cursorColor, edit_background
 *    - 搜索图标：search_width, search_height, search_visibility, search_color
 *    - 搜索图标边距：search_marginStart/End
 *    - 主布局内边距：mainLayout_padding, mainLayout_paddingLeft/Top/Right/Bottom
 *
 * 【代码中使用】
 * 1. 获取实例并设置搜索监听：
 *    SearchBar searchBar = findViewById(R.id.searchBar);
 *    searchBar.setOnSearchListener(new SearchBar.OnSearchListener() {
 *        @Override
 *        public void onSearch(String keyword) {
 *            // 处理搜索逻辑
 *        }
 *    });
 *
 * 2. 动态修改样式：
 *    // 设置边框
 *    searchBar.setBorderWidth(2f);
 *    searchBar.setBorderColor(Color.BLUE);
 *
 *    // 设置内边距
 *    searchBar.setMainLayoutPadding(8f);
 *
 *    // 设置提示文字
 *    searchBar.setHint("搜索内容...");
 *
 * 3. 获取搜索文本：
 *    String keyword = searchBar.getSearchText();
 *
 * 【主要功能】
 * 1. 可自定义样式的搜索框
 * 2. 支持Logo图标显示
 * 3. 实时搜索建议图标显示/隐藏
 * 4. 键盘搜索键支持
 * 5. 点击搜索图标触发搜索
 * 6. 软键盘自动管理
 * 7. 多种样式属性配置
 *
 * 【注意事项】
 * 1. 尺寸单位：所有公共方法参数使用sp为单位
 * 2. 颜色支持：支持颜色值和资源ID两种方式
 * 3. 资源文件：需要确保res/values/attrs.xml中定义了对应属性
 * 4. 布局文件：需要layout_search_bar.xml布局文件
 * 5. 图标资源：需要ic_search_logo和ic_search图标资源
 */
public class SearchBar extends LinearLayout {

    // ============ 视图组件 ============
    /** 主布局容器 */
    private LinearLayout mainLayout;
    /** Logo图标视图 */
    private ImageView logoImage;
    /** 输入框视图 */
    private EditText editText;
    /** 搜索图标视图 */
    private ImageView searchImage;

    // ============ 默认值常量 ============

    // 搜索框默认样式
    /** 默认圆角半径（单位：sp） */
    private static final int DEFAULT_CORNER_RADIUS = 5;
    /** 默认边框宽度（单位：sp） */
    private static final int DEFAULT_BORDER_WIDTH = 2;
    /** 默认边框颜色 */
    private static final int DEFAULT_BORDER_COLOR = Color.BLUE;
    /** 默认背景颜色 */
    private static final int DEFAULT_BACKGROUND_COLOR = Color.WHITE;
    /** 默认内边距（单位：sp） */
    private static final int DEFAULT_PADDING = 4;

    // Logo默认设置
    /** 默认Logo尺寸（单位：sp） */
    private static final int DEFAULT_LOGO_SIZE = 20;
    /** 默认Logo边距（单位：sp） */
    private static final int DEFAULT_LOGO_MARGIN = 5;
    /** 默认Logo颜色 */
    private static final int DEFAULT_LOGO_COLOR = Color.RED;

    // 输入框默认设置
    /** 默认输入框水平边距（单位：sp） */
    private static final int DEFAULT_EDIT_MARGIN_HORIZONTAL = 10;
    /** 默认提示文字 */
    private static final String DEFAULT_HINT = "请输入需要搜索的关键字";
    /** 默认提示文字颜色 */
    private static final int DEFAULT_HINT_COLOR = Color.GRAY;
    /** 默认文字大小（单位：sp） */
    private static final int DEFAULT_TEXT_SIZE = 14;
    /** 默认文字颜色 */
    private static final int DEFAULT_TEXT_COLOR = Color.BLACK;
    /** 默认光标颜色 */
    private static final int DEFAULT_CURSOR_COLOR = Color.BLACK;

    // 搜索图标默认设置
    /** 默认搜索图标尺寸（单位：sp） */
    private static final int DEFAULT_SEARCH_SIZE = 25;
    /** 默认搜索图标水平边距（单位：sp） */
    private static final int DEFAULT_SEARCH_MARGIN_HORIZONTAL = 5;
    /** 默认搜索图标颜色 */
    private static final int DEFAULT_SEARCH_COLOR = Color.BLUE;

    // ============ 属性变量 ============

    /** 圆角半径（像素） */
    private float cornerRadius;
    /** 边框宽度（像素） */
    private float borderWidth;
    /** 边框颜色 */
    private int borderColor;
    /** 背景颜色 */
    private int backgroundColor;
    /** 主布局左内边距（像素） */
    private float mainLayoutPaddingLeft;
    /** 主布局上内边距（像素） */
    private float mainLayoutPaddingTop;
    /** 主布局右内边距（像素） */
    private float mainLayoutPaddingRight;
    /** 主布局下内边距（像素） */
    private float mainLayoutPaddingBottom;

    // Logo属性
    /** Logo宽度（像素） */
    private float logoWidth;
    /** Logo高度（像素） */
    private float logoHeight;
    /** Logo可见性（0:visible, 1:invisible, 2:gone） */
    private int logoVisibility;
    /** Logo左外边距（像素） */
    private float logoMarginStart;
    /** Logo上外边距（像素） */
    private float logoMarginTop;
    /** Logo右外边距（像素） */
    private float logoMarginEnd;
    /** Logo下外边距（像素） */
    private float logoMarginBottom;
    /** Logo颜色滤镜 */
    private int logoColor;

    // 输入框属性
    /** 输入框左外边距（像素） */
    private float editMarginLeft;
    /** 输入框右外边距（像素） */
    private float editMarginRight;
    /** 提示文字 */
    private String hint;
    /** 提示文字颜色 */
    private int hintColor;
    /** 输入文字大小（像素） */
    private float editTextSize;
    /** 输入文字颜色 */
    private int editTextColor;
    /** 光标颜色 */
    private int editCursorColor;
    /** 输入框背景色 */
    private int editBackgroundColor;

    // 搜索图标属性
    /** 搜索图标宽度（像素） */
    private float searchWidth;
    /** 搜索图标高度（像素） */
    private float searchHeight;
    /** 搜索图标可见性（0:visible, 1:invisible, 2:gone） */
    private int searchVisibility;
    /** 搜索图标左外边距（像素） */
    private float searchMarginStart;
    /** 搜索图标右外边距（像素） */
    private float searchMarginEnd;
    /** 搜索图标颜色滤镜 */
    private int searchColor;

    /** 搜索事件监听器 */
    private OnSearchListener onSearchListener;

    /**
     * 搜索事件监听器接口
     * 当用户触发搜索时调用
     */
    public interface OnSearchListener {
        /**
         * 搜索事件回调
         * @param keyword 搜索关键词
         */
        void onSearch(String keyword);
    }

    // ============ 构造方法 ============

    /**
     * 默认构造方法
     * @param context 上下文
     */
    public SearchBar(Context context) {
        this(context, null);
    }

    /**
     * 带属性集的构造方法
     * @param context 上下文
     * @param attrs 属性集
     */
    public SearchBar(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    /**
     * 完整构造方法
     * @param context 上下文
     * @param attrs 属性集
     * @param defStyleAttr 默认样式属性
     */
    public SearchBar(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context, attrs);
    }

    /**
     * 初始化方法
     * @param context 上下文
     * @param attrs 属性集
     */
    private void init(Context context, AttributeSet attrs) {
        // 加载布局
        LayoutInflater.from(context).inflate(R.layout.layout_search_bar, this, true);

        // 初始化视图
        mainLayout = findViewById(R.id.mainLayout);
        logoImage = findViewById(R.id.logoImage);
        editText = findViewById(R.id.editText);
        searchImage = findViewById(R.id.searchImage);

        // 设置默认值
        setDefaultValues();

        // 解析自定义属性
        if (attrs != null) {
            TypedArray typedArray = context.obtainStyledAttributes(attrs, R.styleable.SearchBar);

            // 搜索框样式
            cornerRadius = typedArray.getDimension(R.styleable.SearchBar_searchBar_cornerRadius,
                    spToPx(DEFAULT_CORNER_RADIUS));
            borderWidth = typedArray.getDimension(R.styleable.SearchBar_searchBar_borderWidth,
                    spToPx(DEFAULT_BORDER_WIDTH));
            borderColor = getColorFromTypedArray(typedArray, R.styleable.SearchBar_searchBar_borderColor,
                    DEFAULT_BORDER_COLOR);
            backgroundColor = getColorFromTypedArray(typedArray, R.styleable.SearchBar_searchBar_backgroundColor,
                    DEFAULT_BACKGROUND_COLOR);

            // 解析mainLayout padding属性
            if (typedArray.hasValue(R.styleable.SearchBar_mainLayout_padding)) {
                // 如果设置了统一的padding
                float padding = typedArray.getDimension(R.styleable.SearchBar_mainLayout_padding,
                        spToPx(DEFAULT_PADDING));
                mainLayoutPaddingLeft = padding;
                mainLayoutPaddingTop = padding;
                mainLayoutPaddingRight = padding;
                mainLayoutPaddingBottom = padding;
            } else {
                // 分别解析各个边的padding
                mainLayoutPaddingLeft = typedArray.getDimension(R.styleable.SearchBar_mainLayout_paddingLeft,
                        spToPx(DEFAULT_PADDING));
                mainLayoutPaddingTop = typedArray.getDimension(R.styleable.SearchBar_mainLayout_paddingTop,
                        spToPx(DEFAULT_PADDING));
                mainLayoutPaddingRight = typedArray.getDimension(R.styleable.SearchBar_mainLayout_paddingRight,
                        spToPx(DEFAULT_PADDING));
                mainLayoutPaddingBottom = typedArray.getDimension(R.styleable.SearchBar_mainLayout_paddingBottom,
                        spToPx(DEFAULT_PADDING));
            }

            // Logo图片设置
            logoWidth = typedArray.getDimension(R.styleable.SearchBar_logo_width,
                    spToPx(DEFAULT_LOGO_SIZE));
            logoHeight = typedArray.getDimension(R.styleable.SearchBar_logo_height,
                    spToPx(DEFAULT_LOGO_SIZE));
            logoVisibility = typedArray.getInt(R.styleable.SearchBar_logo_visibility, 2); // 默认gone
            logoMarginStart = typedArray.getDimension(R.styleable.SearchBar_logo_marginStart,
                    spToPx(DEFAULT_LOGO_MARGIN));
            logoMarginTop = typedArray.getDimension(R.styleable.SearchBar_logo_marginTop,
                    spToPx(DEFAULT_LOGO_MARGIN));
            logoMarginEnd = typedArray.getDimension(R.styleable.SearchBar_logo_marginEnd,
                    spToPx(DEFAULT_LOGO_MARGIN));
            logoMarginBottom = typedArray.getDimension(R.styleable.SearchBar_logo_marginBottom,
                    spToPx(DEFAULT_LOGO_MARGIN));
            logoColor = getColorFromTypedArray(typedArray, R.styleable.SearchBar_logo_color,
                    DEFAULT_LOGO_COLOR);

            // EditText设置
            editMarginLeft = typedArray.getDimension(R.styleable.SearchBar_edit_marginLeft,
                    spToPx(DEFAULT_EDIT_MARGIN_HORIZONTAL));
            editMarginRight = typedArray.getDimension(R.styleable.SearchBar_edit_marginRight,
                    spToPx(DEFAULT_EDIT_MARGIN_HORIZONTAL));
            hint = typedArray.getString(R.styleable.SearchBar_edit_hint);
            if (hint == null) {
                hint = DEFAULT_HINT;
            }
            hintColor = getColorFromTypedArray(typedArray, R.styleable.SearchBar_edit_hintColor,
                    DEFAULT_HINT_COLOR);
            editTextSize = typedArray.getDimension(R.styleable.SearchBar_edit_textSize,
                    spToPx(DEFAULT_TEXT_SIZE));
            editTextColor = getColorFromTypedArray(typedArray, R.styleable.SearchBar_edit_textColor,
                    DEFAULT_TEXT_COLOR);
            editCursorColor = getColorFromTypedArray(typedArray, R.styleable.SearchBar_edit_cursorColor,
                    DEFAULT_CURSOR_COLOR);
            editBackgroundColor = getColorFromTypedArray(typedArray, R.styleable.SearchBar_edit_background,
                    Color.TRANSPARENT);

            // 搜索图片设置
            searchWidth = typedArray.getDimension(R.styleable.SearchBar_search_width,
                    spToPx(DEFAULT_SEARCH_SIZE));
            searchHeight = typedArray.getDimension(R.styleable.SearchBar_search_height,
                    spToPx(DEFAULT_SEARCH_SIZE));
            searchVisibility = typedArray.getInt(R.styleable.SearchBar_search_visibility, 1); // 默认invisible
            searchMarginStart = typedArray.getDimension(R.styleable.SearchBar_search_marginStart,
                    spToPx(DEFAULT_SEARCH_MARGIN_HORIZONTAL));
            searchMarginEnd = typedArray.getDimension(R.styleable.SearchBar_search_marginEnd,
                    spToPx(DEFAULT_SEARCH_MARGIN_HORIZONTAL));
            searchColor = getColorFromTypedArray(typedArray, R.styleable.SearchBar_search_color,
                    DEFAULT_SEARCH_COLOR);

            typedArray.recycle();
        }

        // 应用样式
        applyStyles();

        // 设置监听器
        setupListeners();
    }

    /**
     * 设置默认属性值
     */
    private void setDefaultValues() {
        cornerRadius = spToPx(DEFAULT_CORNER_RADIUS);
        borderWidth = spToPx(DEFAULT_BORDER_WIDTH);
        borderColor = DEFAULT_BORDER_COLOR;
        backgroundColor = DEFAULT_BACKGROUND_COLOR;

        // 设置默认内边距
        float defaultPadding = spToPx(DEFAULT_PADDING);
        mainLayoutPaddingLeft = defaultPadding;
        mainLayoutPaddingTop = defaultPadding;
        mainLayoutPaddingRight = defaultPadding;
        mainLayoutPaddingBottom = defaultPadding;

        logoWidth = spToPx(DEFAULT_LOGO_SIZE);
        logoHeight = spToPx(DEFAULT_LOGO_SIZE);
        logoVisibility = 2; // gone
        logoMarginStart = spToPx(DEFAULT_LOGO_MARGIN);
        logoMarginTop = spToPx(DEFAULT_LOGO_MARGIN);
        logoMarginEnd = spToPx(DEFAULT_LOGO_MARGIN);
        logoMarginBottom = spToPx(DEFAULT_LOGO_MARGIN);
        logoColor = DEFAULT_LOGO_COLOR;

        editMarginLeft = spToPx(DEFAULT_EDIT_MARGIN_HORIZONTAL);
        editMarginRight = spToPx(DEFAULT_EDIT_MARGIN_HORIZONTAL);
        hint = DEFAULT_HINT;
        hintColor = DEFAULT_HINT_COLOR;
        editTextSize = spToPx(DEFAULT_TEXT_SIZE);
        editTextColor = DEFAULT_TEXT_COLOR;
        editCursorColor = DEFAULT_CURSOR_COLOR;
        editBackgroundColor = Color.TRANSPARENT;

        searchWidth = spToPx(DEFAULT_SEARCH_SIZE);
        searchHeight = spToPx(DEFAULT_SEARCH_SIZE);
        searchVisibility = 1; // invisible
        searchMarginStart = spToPx(DEFAULT_SEARCH_MARGIN_HORIZONTAL);
        searchMarginEnd = spToPx(DEFAULT_SEARCH_MARGIN_HORIZONTAL);
        searchColor = DEFAULT_SEARCH_COLOR;
    }

    /**
     * 应用所有样式到视图
     */
    private void applyStyles() {
        // 设置搜索框背景
        GradientDrawable drawable = new GradientDrawable();
        drawable.setCornerRadius(cornerRadius);
        drawable.setStroke((int) borderWidth, borderColor);
        drawable.setColor(backgroundColor);
        mainLayout.setBackground(drawable);

        // 设置mainLayout的内边距
        applyMainLayoutPadding();

        // 设置Logo图片
        LinearLayout.LayoutParams logoParams = (LinearLayout.LayoutParams) logoImage.getLayoutParams();
        logoParams.width = (int) logoWidth;
        logoParams.height = (int) logoHeight;
        logoParams.setMargins((int) logoMarginStart, (int) logoMarginTop,
                (int) logoMarginEnd, (int) logoMarginBottom);
        logoImage.setLayoutParams(logoParams);
        logoImage.setVisibility(logoVisibility);
        logoImage.setColorFilter(logoColor);

        // 设置EditText
        LinearLayout.LayoutParams editParams = (LinearLayout.LayoutParams) editText.getLayoutParams();
        editParams.setMargins((int) editMarginLeft, 0, (int) editMarginRight, 0);
        editText.setLayoutParams(editParams);

        editText.setHint(hint);
        editText.setHintTextColor(hintColor);
        editText.setTextSize(TypedValue.COMPLEX_UNIT_PX, editTextSize);
        editText.setTextColor(editTextColor);
        editText.setCursorVisible(true);

        // 设置光标颜色（通过反射）
        try {
            java.lang.reflect.Field field = TextView.class.getDeclaredField("mCursorDrawableRes");
            field.setAccessible(true);
            int cursorDrawableResId = field.getInt(editText);

            if (cursorDrawableResId != 0) {
                GradientDrawable cursorDrawable = (GradientDrawable)
                        ContextCompat.getDrawable(getContext(), cursorDrawableResId);
                if (cursorDrawable != null) {
                    cursorDrawable.setColor(editCursorColor);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (editBackgroundColor != Color.TRANSPARENT) {
            editText.setBackgroundColor(editBackgroundColor);
        }

        // 设置搜索图片
        LinearLayout.LayoutParams searchParams = (LinearLayout.LayoutParams) searchImage.getLayoutParams();
        searchParams.width = (int) searchWidth;
        searchParams.height = (int) searchHeight;
        searchParams.setMargins((int) searchMarginStart, 0, (int) searchMarginEnd, 0);
        searchImage.setLayoutParams(searchParams);
        searchImage.setVisibility(searchVisibility);
        searchImage.setColorFilter(searchColor);
    }

    /**
     * 设置事件监听器
     */
    private void setupListeners() {
        // EditText文本变化监听
        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                // 输入文本时显示/隐藏搜索图标
                if (s.length() > 0) {
                    searchImage.setVisibility(View.VISIBLE);
                } else {
                    searchImage.setVisibility(View.INVISIBLE);
                }
            }
        });

        // 搜索图片点击监听
        searchImage.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                performSearch();
            }
        });

        // EditText键盘搜索监听
        editText.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH ||
                    actionId == EditorInfo.IME_ACTION_DONE ||
                    (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER &&
                            event.getAction() == KeyEvent.ACTION_DOWN)) {
                performSearch();
                return true;
            }
            return false;
        });
    }

    /**
     * 执行搜索操作
     */
    private void performSearch() {
        String keyword = editText.getText().toString().trim();
        if (!keyword.isEmpty()) {
            // 隐藏软键盘
            InputMethodManager imm = (InputMethodManager) getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(editText.getWindowToken(), 0);

            // 触发搜索回调
            if (onSearchListener != null) {
                onSearchListener.onSearch(keyword);
            }

            // 清空文本
            editText.setText("");
        }
    }

    // ============ 辅助方法 ============

    /**
     * 从TypedArray获取颜色值
     * @param typedArray 属性数组
     * @param index 属性索引
     * @param defaultColor 默认颜色
     * @return 颜色值
     */
    private int getColorFromTypedArray(TypedArray typedArray, int index, int defaultColor) {
        if (typedArray.hasValue(index)) {
            try {
                return typedArray.getColor(index, defaultColor);
            } catch (Exception e) {
                int resourceId = typedArray.getResourceId(index, 0);
                if (resourceId != 0) {
                    try {
                        return ContextCompat.getColor(getContext(), resourceId);
                    } catch (Exception e2) {
                        return defaultColor;
                    }
                }
            }
        }
        return defaultColor;
    }

    /**
     * 将sp值转换为px值
     * @param sp sp值
     * @return px值
     */
    private float spToPx(float sp) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, sp,
                getResources().getDisplayMetrics());
    }

    /**
     * 将px值转换为sp值
     * @param px px值
     * @return sp值
     */
    private float pxToSp(float px) {
        return px / getResources().getDisplayMetrics().scaledDensity;
    }

    /**
     * 应用mainLayout的内边距
     */
    private void applyMainLayoutPadding() {
        mainLayout.setPadding(
                (int) mainLayoutPaddingLeft,
                (int) mainLayoutPaddingTop,
                (int) mainLayoutPaddingRight,
                (int) mainLayoutPaddingBottom
        );
    }

    // ============ 公共方法 ============

    // ============ 1. 搜索框相关方法 ============

    /**
     * 设置搜索框圆角大小
     * @param radiusSp 圆角半径（单位：sp）
     */
    public void setCornerRadius(float radiusSp) {
        this.cornerRadius = spToPx(radiusSp);
        applyBorderStyle();
    }

    /**
     * 获取搜索框圆角大小
     * @return 圆角半径（单位：sp）
     */
    public float getCornerRadius() {
        return pxToSp(cornerRadius);
    }

    /**
     * 设置搜索框边框颜色
     * @param color 颜色值
     */
    public void setBorderColor(@ColorInt int color) {
        this.borderColor = color;
        applyBorderStyle();
    }

    /**
     * 通过资源ID设置搜索框边框颜色
     * @param colorRes 颜色资源ID
     */
    public void setBorderColorResource(@ColorRes int colorRes) {
        this.borderColor = ContextCompat.getColor(getContext(), colorRes);
        applyBorderStyle();
    }

    /**
     * 设置搜索框边框宽度
     * @param widthSp 边框宽度（单位：sp）
     */
    public void setBorderWidth(float widthSp) {
        this.borderWidth = spToPx(widthSp);
        applyBorderStyle();
    }

    /**
     * 获取搜索框边框宽度
     * @return 边框宽度（单位：sp）
     */
    public float getBorderWidth() {
        return pxToSp(borderWidth);
    }

    /**
     * 设置搜索框背景颜色
     * @param color 背景颜色
     */
    public void setSearchBarBackgroundColor(@ColorInt int color) {
        this.backgroundColor = color;
        applyBorderStyle();
    }

    /**
     * 通过资源ID设置搜索框背景颜色
     * @param colorRes 颜色资源ID
     */
    public void setSearchBarBackgroundColorResource(@ColorRes int colorRes) {
        this.backgroundColor = ContextCompat.getColor(getContext(), colorRes);
        applyBorderStyle();
    }

    /**
     * 应用边框样式到搜索框
     */
    private void applyBorderStyle() {
        GradientDrawable drawable = (GradientDrawable) mainLayout.getBackground();
        if (drawable == null) {
            drawable = new GradientDrawable();
        }
        drawable.setCornerRadius(cornerRadius);
        drawable.setStroke((int) borderWidth, borderColor);
        drawable.setColor(backgroundColor);
        mainLayout.setBackground(drawable);
    }

    // ============ 2. mainLayout内边距方法 ============

    /**
     * 设置mainLayout四个边的内边距
     * @param paddingSp 内边距值（单位：sp）
     */
    public void setMainLayoutPadding(float paddingSp) {
        float paddingPx = spToPx(paddingSp);
        mainLayoutPaddingLeft = paddingPx;
        mainLayoutPaddingTop = paddingPx;
        mainLayoutPaddingRight = paddingPx;
        mainLayoutPaddingBottom = paddingPx;
        applyMainLayoutPadding();
    }

    /**
     * 分别设置mainLayout四个边的内边距
     * @param leftSp 左内边距（单位：sp）
     * @param topSp 上内边距（单位：sp）
     * @param rightSp 右内边距（单位：sp）
     * @param bottomSp 下内边距（单位：sp）
     */
    public void setMainLayoutPadding(float leftSp, float topSp, float rightSp, float bottomSp) {
        mainLayoutPaddingLeft = spToPx(leftSp);
        mainLayoutPaddingTop = spToPx(topSp);
        mainLayoutPaddingRight = spToPx(rightSp);
        mainLayoutPaddingBottom = spToPx(bottomSp);
        applyMainLayoutPadding();
    }

    /**
     * 设置mainLayout左内边距
     * @param leftSp 左内边距（单位：sp）
     */
    public void setMainLayoutPaddingLeft(float leftSp) {
        mainLayoutPaddingLeft = spToPx(leftSp);
        applyMainLayoutPadding();
    }

    /**
     * 设置mainLayout上内边距
     * @param topSp 上内边距（单位：sp）
     */
    public void setMainLayoutPaddingTop(float topSp) {
        mainLayoutPaddingTop = spToPx(topSp);
        applyMainLayoutPadding();
    }

    /**
     * 设置mainLayout右内边距
     * @param rightSp 右内边距（单位：sp）
     */
    public void setMainLayoutPaddingRight(float rightSp) {
        mainLayoutPaddingRight = spToPx(rightSp);
        applyMainLayoutPadding();
    }

    /**
     * 设置mainLayout下内边距
     * @param bottomSp 下内边距（单位：sp）
     */
    public void setMainLayoutPaddingBottom(float bottomSp) {
        mainLayoutPaddingBottom = spToPx(bottomSp);
        applyMainLayoutPadding();
    }

    /**
     * 获取mainLayout的内边距
     * @return 如果四个边相等返回统一值，否则返回左内边距（单位：sp）
     */
    public float getMainLayoutPadding() {
        if (mainLayoutPaddingLeft == mainLayoutPaddingTop &&
                mainLayoutPaddingTop == mainLayoutPaddingRight &&
                mainLayoutPaddingRight == mainLayoutPaddingBottom) {
            return pxToSp(mainLayoutPaddingLeft);
        }
        return pxToSp(mainLayoutPaddingLeft);
    }

    /**
     * 获取mainLayout各个边的内边距
     * @return float数组[左, 上, 右, 下]（单位：sp）
     */
    public float[] getMainLayoutPaddings() {
        return new float[] {
                pxToSp(mainLayoutPaddingLeft),
                pxToSp(mainLayoutPaddingTop),
                pxToSp(mainLayoutPaddingRight),
                pxToSp(mainLayoutPaddingBottom)
        };
    }

    // ============ 3. Logo图片相关方法 ============

    /**
     * 设置Logo图片尺寸
     * @param widthSp Logo宽度（单位：sp）
     * @param heightSp Logo高度（单位：sp）
     */
    public void setLogoSize(float widthSp, float heightSp) {
        this.logoWidth = spToPx(widthSp);
        this.logoHeight = spToPx(heightSp);
        applyLogoStyle();
    }

    /**
     * 设置Logo图片可见性
     * @param visibility 可见性（View.VISIBLE, View.INVISIBLE, View.GONE）
     */
    public void setLogoVisibility(int visibility) {
        this.logoVisibility = visibility;
        logoImage.setVisibility(visibility);
    }

    /**
     * 设置Logo图片外边距
     * @param startSp 左边距（单位：sp）
     * @param topSp 上边距（单位：sp）
     * @param endSp 右边距（单位：sp）
     * @param bottomSp 下边距（单位：sp）
     */
    public void setLogoMargin(float startSp, float topSp, float endSp, float bottomSp) {
        this.logoMarginStart = spToPx(startSp);
        this.logoMarginTop = spToPx(topSp);
        this.logoMarginEnd = spToPx(endSp);
        this.logoMarginBottom = spToPx(bottomSp);
        applyLogoStyle();
    }

    /**
     * 设置Logo图片颜色
     * @param color Logo颜色
     */
    public void setLogoColor(@ColorInt int color) {
        this.logoColor = color;
        logoImage.setColorFilter(color);
    }

    /**
     * 通过资源ID设置Logo图片颜色
     * @param colorRes 颜色资源ID
     */
    public void setLogoColorResource(@ColorRes int colorRes) {
        this.logoColor = ContextCompat.getColor(getContext(), colorRes);
        logoImage.setColorFilter(logoColor);
    }

    /**
     * 应用Logo样式
     */
    private void applyLogoStyle() {
        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) logoImage.getLayoutParams();
        params.width = (int) logoWidth;
        params.height = (int) logoHeight;
        params.setMargins((int) logoMarginStart, (int) logoMarginTop,
                (int) logoMarginEnd, (int) logoMarginBottom);
        logoImage.setLayoutParams(params);
    }

    // ============ 4. EditText相关方法 ============

    /**
     * 设置EditText水平外边距
     * @param leftSp 左外边距（单位：sp）
     * @param rightSp 右外边距（单位：sp）
     */
    public void setEditMarginHorizontal(float leftSp, float rightSp) {
        this.editMarginLeft = spToPx(leftSp);
        this.editMarginRight = spToPx(rightSp);
        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) editText.getLayoutParams();
        params.setMargins((int) editMarginLeft, 0, (int) editMarginRight, 0);
        editText.setLayoutParams(params);
    }

    /**
     * 设置提示文字
     * @param hint 提示文字
     */
    public void setHint(String hint) {
        this.hint = hint;
        editText.setHint(hint);
    }

    /**
     * 通过资源ID设置提示文字
     * @param resId 字符串资源ID
     */
    public void setHint(int resId) {
        this.hint = getResources().getString(resId);
        editText.setHint(this.hint);
    }

    /**
     * 设置提示文字颜色
     * @param color 颜色值
     */
    public void setHintColor(@ColorInt int color) {
        this.hintColor = color;
        editText.setHintTextColor(color);
    }

    /**
     * 通过资源ID设置提示文字颜色
     * @param colorRes 颜色资源ID
     */
    public void setHintColorResource(@ColorRes int colorRes) {
        this.hintColor = ContextCompat.getColor(getContext(), colorRes);
        editText.setHintTextColor(hintColor);
    }

    /**
     * 设置输入文字大小
     * @param sizeSp 文字大小（单位：sp）
     */
    public void setEditTextSize(float sizeSp) {
        this.editTextSize = spToPx(sizeSp);
        editText.setTextSize(TypedValue.COMPLEX_UNIT_PX, editTextSize);
    }

    /**
     * 获取输入文字大小
     * @return 文字大小（单位：sp）
     */
    public float getEditTextSize() {
        return pxToSp(editTextSize);
    }

    /**
     * 设置输入文字颜色
     * @param color 颜色值
     */
    public void setEditTextColor(@ColorInt int color) {
        this.editTextColor = color;
        editText.setTextColor(color);
    }

    /**
     * 通过资源ID设置输入文字颜色
     * @param colorRes 颜色资源ID
     */
    public void setEditTextColorResource(@ColorRes int colorRes) {
        this.editTextColor = ContextCompat.getColor(getContext(), colorRes);
        editText.setTextColor(editTextColor);
    }

    /**
     * 设置光标颜色
     * @param color 光标颜色
     * 注意：Android没有直接设置光标颜色的API，此方法保存颜色值但需要特殊处理
     */
    public void setCursorColor(@ColorInt int color) {
        this.editCursorColor = color;
        // 这里需要特殊处理，Android没有直接设置光标颜色的API
    }

    /**
     * 通过资源ID设置光标颜色
     * @param colorRes 颜色资源ID
     */
    public void setCursorColorResource(@ColorRes int colorRes) {
        this.editCursorColor = ContextCompat.getColor(getContext(), colorRes);
    }

    /**
     * 设置EditText背景色
     * @param color 背景颜色
     */
    public void setEditBackgroundColor(@ColorInt int color) {
        this.editBackgroundColor = color;
        editText.setBackgroundColor(color);
    }

    /**
     * 通过资源ID设置EditText背景色
     * @param colorRes 颜色资源ID
     */
    public void setEditBackgroundColorResource(@ColorRes int colorRes) {
        this.editBackgroundColor = ContextCompat.getColor(getContext(), colorRes);
        editText.setBackgroundColor(editBackgroundColor);
    }

    // ============ 5. 搜索图标相关方法 ============

    /**
     * 设置搜索图标尺寸
     * @param widthSp 图标宽度（单位：sp）
     * @param heightSp 图标高度（单位：sp）
     */
    public void setSearchIconSize(float widthSp, float heightSp) {
        this.searchWidth = spToPx(widthSp);
        this.searchHeight = spToPx(heightSp);
        applySearchIconStyle();
    }

    /**
     * 设置搜索图标可见性
     * @param visibility 可见性（View.VISIBLE, View.INVISIBLE, View.GONE）
     */
    public void setSearchIconVisibility(int visibility) {
        this.searchVisibility = visibility;
        searchImage.setVisibility(visibility);
    }

    /**
     * 设置搜索图标水平外边距
     * @param startSp 左外边距（单位：sp）
     * @param endSp 右外边距（单位：sp）
     */
    public void setSearchIconMarginHorizontal(float startSp, float endSp) {
        this.searchMarginStart = spToPx(startSp);
        this.searchMarginEnd = spToPx(endSp);
        applySearchIconStyle();
    }

    /**
     * 设置搜索图标颜色
     * @param color 图标颜色
     */
    public void setSearchIconColor(@ColorInt int color) {
        this.searchColor = color;
        searchImage.setColorFilter(color);
    }

    /**
     * 通过资源ID设置搜索图标颜色
     * @param colorRes 颜色资源ID
     */
    public void setSearchIconColorResource(@ColorRes int colorRes) {
        this.searchColor = ContextCompat.getColor(getContext(), colorRes);
        searchImage.setColorFilter(searchColor);
    }

    /**
     * 应用搜索图标样式
     */
    private void applySearchIconStyle() {
        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) searchImage.getLayoutParams();
        params.width = (int) searchWidth;
        params.height = (int) searchHeight;
        params.setMargins((int) searchMarginStart, 0, (int) searchMarginEnd, 0);
        searchImage.setLayoutParams(params);
    }

    // ============ 6. 功能性方法 ============

    /**
     * 设置搜索监听器
     * @param listener 搜索监听器
     */
    public void setOnSearchListener(OnSearchListener listener) {
        this.onSearchListener = listener;
    }

    /**
     * 获取当前搜索文本
     * @return 搜索框中的文本
     */
    public String getSearchText() {
        return editText.getText().toString();
    }

    /**
     * 设置搜索文本
     * @param text 要设置的文本
     */
    public void setSearchText(String text) {
        editText.setText(text);
    }

    /**
     * 清空搜索文本
     */
    public void clearSearchText() {
        editText.setText("");
    }

    /**
     * 显示搜索图标
     */
    public void showSearchIcon() {
        searchImage.setVisibility(View.VISIBLE);
    }

    /**
     * 隐藏搜索图标
     */
    public void hideSearchIcon() {
        searchImage.setVisibility(View.INVISIBLE);
    }

    /**
     * 显示软键盘
     */
    public void showKeyboard() {
        editText.requestFocus();
        InputMethodManager imm = (InputMethodManager) getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        imm.showSoftInput(editText, InputMethodManager.SHOW_IMPLICIT);
    }

    /**
     * 隐藏软键盘
     */
    public void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        imm.hideSoftInputFromWindow(editText.getWindowToken(), 0);
    }
}
