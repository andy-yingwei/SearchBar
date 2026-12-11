package com.example.searchbar;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.PopupWindow;
import android.widget.TextView;

import androidx.annotation.ColorInt;
import androidx.annotation.ColorRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * 可配置搜索栏，带搜索历史弹窗。
 *
 * <p>搜索图标可见性支持四种模式（{@code sb_search_visibility}）：</p>
 * <ul>
 *     <li>{@code visible}：始终显示；</li>
 *     <li>{@code invisible}：始终占位隐藏；</li>
 *     <li>{@code gone}：始终不占位隐藏；</li>
 *     <li>{@code auto}（默认）：输入为空隐藏，输入非空显示，占位不跳动。</li>
 * </ul>
 *
 * <p>其余要点：</p>
 * <ul>
 *     <li>尺寸单位统一为 dp，只有文字大小用 sp；</li>
 *     <li>光标颜色 API 29+ 使用官方 setTextCursorDrawable，低于 29 反射 mCursorDrawableRes；</li>
 *     <li>历史弹窗使用 PopupWindow，锚定在搜索框下方，宽度与搜索框一致；</li>
 *     <li>搜索历史默认不自动清空输入框，提供 {@link #setClearTextAfterSearch(boolean)} 开关。</li>
 * </ul>
 *
 * ============================================================
 * 外观配置对照表（XML 属性 → 作用）
 * ============================================================
 *
 * 一、搜索框整体
 *   sb_cornerRadius                圆角半径（dp）
 *   sb_borderWidth                 边框宽度（dp）
 *   sb_borderColor                 边框颜色
 *   sb_backgroundColor             背景色
 *   sb_elevation                   阴影高度（dp）
 *
 * 二、Logo 图标
 *   sb_logo_width                  Logo 宽度（dp）
 *   sb_logo_height                 Logo 高度（dp）
 *   sb_logo_visibility             Logo 可见性（visible / invisible / gone）
 *   sb_logo_marginStart            Logo 左外边距（dp）
 *   sb_logo_marginTop              Logo 上外边距（dp）
 *   sb_logo_marginEnd              Logo 右外边距（dp）
 *   sb_logo_marginBottom           Logo 下外边距（dp）
 *   sb_logo_color                  Logo 着色（SRC_IN）
 *
 * 三、输入框
 *   sb_edit_marginStart            输入框左外边距（dp）
 *   sb_edit_marginEnd              输入框右外边距（dp）
 *   sb_edit_hint                   提示文字
 *   sb_edit_hintColor              提示文字颜色
 *   sb_edit_textSize               输入文字大小（sp）
 *   sb_edit_textColor              输入文字颜色
 *   sb_edit_cursorColor            光标颜色（API 29+ 动态生效；<29 固定在 sb_cursor 中）
 *
 * 四、搜索图标（确认按钮）
 *   sb_search_width                图标宽度（dp）
 *   sb_search_height               图标高度（dp）
 *   sb_search_visibility           图标可见性（visible / invisible / gone / auto）
 *   sb_search_autoHide             兼容属性，推荐直接用 auto
 *   sb_search_marginStart          图标左外边距（dp）
 *   sb_search_marginEnd            图标右外边距（dp）
 *   sb_search_color                图标着色（SRC_IN）
 *
 * 五、搜索框内边距
 *   sb_padding                     统一内边距（dp），设置后覆盖四边单独值
 *   sb_paddingLeft                 左内边距（dp）
 *   sb_paddingTop                  上内边距（dp）
 *   sb_paddingRight                右内边距（dp）
 *   sb_paddingBottom               下内边距（dp）
 *
 * 六、搜索历史弹窗
 *   sb_history_enabled             是否启用搜索历史（boolean）
 *   sb_history_maxCount            最多保留历史条数（integer）
 *   sb_history_popupBackgroundColor 弹窗背景色
 *   sb_history_popupCornerRadius   弹窗圆角（dp）
 *   sb_history_popupElevation      弹窗阴影（dp）
 *   sb_history_popupPadding        弹窗内边距（dp）
 *   sb_history_itemTextSize        历史条目文字大小（sp）
 *   sb_history_itemTextColor       历史条目文字颜色
 *   sb_history_dividerColor        分割线颜色
 *   sb_history_dividerHeight       分割线高度（dp）
 *   sb_history_clearTextColor      “清除搜索历史”文字颜色
 *   sb_history_clearTextSize       “清除搜索历史”文字大小（sp）
 *
 * ============================================================
 */
public class SearchBar extends LinearLayout {

    /**
     * 搜索图标“自动”可见性：输入为空隐藏，输入非空显示。
     * 注意：不能直接传给 View.setVisibility()，必须经 updateSearchIconVisibility() 转换。
     */
    public static final int VISIBILITY_AUTO = 3;

    // ============================================================
    // 回调接口
    // ============================================================

    /** 搜索触发回调 */
    public interface OnSearchListener {
        /**
         * 用户触发搜索时回调
         *
         * @param keyword 已 trim 的关键词，非空
         */
        void onSearch(String keyword);
    }

    // ============================================================
    // 视图组件
    // ============================================================

    /** 搜索框容器（圆角背景、边框、阴影都加在这一层） */
    private LinearLayout container;
    /** 左侧 Logo 图标 */
    private ImageView logoImage;
    /** 输入框 */
    private EditText editText;
    /** 右侧搜索图标（确认按钮） */
    private ImageView searchIcon;

    // ============================================================
    // 搜索框整体外观（内部统一存 px）
    // ============================================================

    private float cornerRadius;
    private float borderWidth;
    private int borderColor;
    private int backgroundColor;
    private float elevation;

    // ============================================================
    // Logo 图标属性（px）
    // ============================================================

    private float logoWidth;
    private float logoHeight;
    private int logoVisibility;
    private float logoMarginStart;
    private float logoMarginTop;
    private float logoMarginEnd;
    private float logoMarginBottom;
    private int logoColor;

    // ============================================================
    // 输入框属性
    // ============================================================

    private float editMarginStart;
    private float editMarginEnd;
    private String hint;
    private int hintColor;
    private float editTextSize;
    private int editTextColor;
    private int editCursorColor;

    // ============================================================
    // 搜索图标属性
    // ============================================================

    private float searchWidth;
    private float searchHeight;
    /**
     * 搜索图标可见性配置。
     * 取值：View.VISIBLE / View.INVISIBLE / View.GONE / {@link #VISIBILITY_AUTO}。
     * 这是“配置值”，不是“当前运行时可见性”。
     */
    private int searchVisibility;
    /** 兼容字段：true 时等效于 VISIBILITY_AUTO（GONE 除外） */
    private boolean searchAutoHide;
    private float searchMarginStart;
    private float searchMarginEnd;
    private int searchColor;

    // ============================================================
    // 搜索框内边距（px）
    // ============================================================

    private float paddingLeft;
    private float paddingTop;
    private float paddingRight;
    private float paddingBottom;

    // ============================================================
    // 搜索历史弹窗配置
    // ============================================================

    private boolean historyEnabled;
    private int historyMaxCount;
    private int historyPopupBgColor;
    private float historyPopupCornerRadius;
    private float historyPopupElevation;
    private float historyPopupPadding;
    private float historyItemTextSize;
    private int historyItemTextColor;
    private int historyDividerColor;
    private float historyDividerHeight;
    private int historyClearTextColor;
    private float historyClearTextSize;

    // ============================================================
    // 运行时状态
    // ============================================================

    private boolean clearTextAfterSearch = false;
    private OnSearchListener onSearchListener;
    private SearchHistoryManager historyManager;
    private PopupWindow historyPopup;
    private ListView historyList;
    private View historyRoot;
    private View historyDivider;
    private TextView historyClear;
    private final List<String> historyItems = new ArrayList<>();
    private ArrayAdapter<String> historyAdapter;

    /** 代码回填文本时置 true，避免触发 TextWatcher 的弹窗逻辑 */
    private boolean isSettingText = false;

    // ============================================================
    // 构造
    // ============================================================

    public SearchBar(Context context) {
        this(context, null);
    }

    public SearchBar(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public SearchBar(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context, attrs);
    }

    // ============================================================
    // 初始化
    // ============================================================

    private void init(Context context, AttributeSet attrs) {
        setOrientation(VERTICAL);
        LayoutInflater.from(context).inflate(R.layout.layout_search_bar, this, true);

        container = findViewById(R.id.sb_container);
        logoImage = findViewById(R.id.sb_logo);
        editText = findViewById(R.id.sb_edit);
        searchIcon = findViewById(R.id.sb_search_icon);

        loadDefaults();
        if (attrs != null) {
            parseAttrs(context, attrs);
        }

        applySearchBarStyle();
        applyEditTextStyle();
        applyIconStyle();
        setupListeners();
        initHistory();
    }

    private void loadDefaults() {
        // 搜索框整体
        cornerRadius = dp(8);
        borderWidth = dp(1);
        borderColor = Color.parseColor("#E0E0E0");
        backgroundColor = Color.WHITE;
        elevation = dp(2);

        // Logo
        logoWidth = dp(20);
        logoHeight = dp(20);
        logoVisibility = View.GONE;
        logoMarginStart = dp(12);
        logoMarginTop = 0;
        logoMarginEnd = dp(4);
        logoMarginBottom = 0;
        logoColor = Color.parseColor("#666666");

        // 输入框
        editMarginStart = dp(4);
        editMarginEnd = dp(4);
        hint = "请输入搜索内容";
        hintColor = Color.parseColor("#999999");
        editTextSize = sp(14);
        editTextColor = Color.parseColor("#333333");
        editCursorColor = Color.parseColor("#1976D2");

        // 搜索图标：默认 auto（输入为空隐藏，输入非空显示）
        searchWidth = dp(22);
        searchHeight = dp(22);
        searchVisibility = VISIBILITY_AUTO;
        searchAutoHide = false;
        searchMarginStart = dp(4);
        searchMarginEnd = dp(12);
        searchColor = Color.parseColor("#1976D2");

        // 内边距
        paddingLeft = dp(4);
        paddingTop = dp(10);
        paddingRight = dp(4);
        paddingBottom = dp(10);

        // 搜索历史弹窗
        historyEnabled = true;
        historyMaxCount = 10;
        historyPopupBgColor = Color.WHITE;
        historyPopupCornerRadius = dp(8);
        historyPopupElevation = dp(6);
        historyPopupPadding = 0;
        historyItemTextSize = sp(14);
        historyItemTextColor = Color.parseColor("#333333");
        historyDividerColor = Color.parseColor("#EEEEEE");
        historyDividerHeight = dp(0.5f);
        historyClearTextColor = Color.parseColor("#999999");
        historyClearTextSize = sp(13);
    }

    private void parseAttrs(Context context, AttributeSet attrs) {
        TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.SearchBar);

        // 搜索框整体
        cornerRadius = a.getDimension(R.styleable.SearchBar_sb_cornerRadius, cornerRadius);
        borderWidth = a.getDimension(R.styleable.SearchBar_sb_borderWidth, borderWidth);
        borderColor = a.getColor(R.styleable.SearchBar_sb_borderColor, borderColor);
        backgroundColor = a.getColor(R.styleable.SearchBar_sb_backgroundColor, backgroundColor);
        elevation = a.getDimension(R.styleable.SearchBar_sb_elevation, elevation);

        // Logo
        logoWidth = a.getDimension(R.styleable.SearchBar_sb_logo_width, logoWidth);
        logoHeight = a.getDimension(R.styleable.SearchBar_sb_logo_height, logoHeight);
        logoVisibility = a.getInt(R.styleable.SearchBar_sb_logo_visibility, logoVisibility);
        logoMarginStart = a.getDimension(R.styleable.SearchBar_sb_logo_marginStart, logoMarginStart);
        logoMarginTop = a.getDimension(R.styleable.SearchBar_sb_logo_marginTop, logoMarginTop);
        logoMarginEnd = a.getDimension(R.styleable.SearchBar_sb_logo_marginEnd, logoMarginEnd);
        logoMarginBottom = a.getDimension(R.styleable.SearchBar_sb_logo_marginBottom, logoMarginBottom);
        logoColor = a.getColor(R.styleable.SearchBar_sb_logo_color, logoColor);

        // 输入框
        editMarginStart = a.getDimension(R.styleable.SearchBar_sb_edit_marginStart, editMarginStart);
        editMarginEnd = a.getDimension(R.styleable.SearchBar_sb_edit_marginEnd, editMarginEnd);
        hint = a.getString(R.styleable.SearchBar_sb_edit_hint);
        if (hint == null) hint = "请输入搜索内容";
        hintColor = a.getColor(R.styleable.SearchBar_sb_edit_hintColor, hintColor);
        editTextSize = a.getDimension(R.styleable.SearchBar_sb_edit_textSize, editTextSize);
        editTextColor = a.getColor(R.styleable.SearchBar_sb_edit_textColor, editTextColor);
        editCursorColor = a.getColor(R.styleable.SearchBar_sb_edit_cursorColor, editCursorColor);

        // 搜索图标
        searchWidth = a.getDimension(R.styleable.SearchBar_sb_search_width, searchWidth);
        searchHeight = a.getDimension(R.styleable.SearchBar_sb_search_height, searchHeight);
        searchVisibility = a.getInt(R.styleable.SearchBar_sb_search_visibility, searchVisibility);
        // 防御：XML 非法值时回落 auto
        if (searchVisibility < 0 || searchVisibility > VISIBILITY_AUTO) {
            searchVisibility = VISIBILITY_AUTO;
        }
        searchAutoHide = a.getBoolean(R.styleable.SearchBar_sb_search_autoHide, searchAutoHide);
        searchMarginStart = a.getDimension(R.styleable.SearchBar_sb_search_marginStart, searchMarginStart);
        searchMarginEnd = a.getDimension(R.styleable.SearchBar_sb_search_marginEnd, searchMarginEnd);
        searchColor = a.getColor(R.styleable.SearchBar_sb_search_color, searchColor);

        // 内边距（统一值优先）
        if (a.hasValue(R.styleable.SearchBar_sb_padding)) {
            float p = a.getDimension(R.styleable.SearchBar_sb_padding, dp(4));
            paddingLeft = paddingTop = paddingRight = paddingBottom = p;
        } else {
            paddingLeft = a.getDimension(R.styleable.SearchBar_sb_paddingLeft, paddingLeft);
            paddingTop = a.getDimension(R.styleable.SearchBar_sb_paddingTop, paddingTop);
            paddingRight = a.getDimension(R.styleable.SearchBar_sb_paddingRight, paddingRight);
            paddingBottom = a.getDimension(R.styleable.SearchBar_sb_paddingBottom, paddingBottom);
        }

        // 搜索历史弹窗
        historyEnabled = a.getBoolean(R.styleable.SearchBar_sb_history_enabled, historyEnabled);
        historyMaxCount = a.getInt(R.styleable.SearchBar_sb_history_maxCount, historyMaxCount);
        historyPopupBgColor = a.getColor(R.styleable.SearchBar_sb_history_popupBackgroundColor, historyPopupBgColor);
        historyPopupCornerRadius = a.getDimension(R.styleable.SearchBar_sb_history_popupCornerRadius, historyPopupCornerRadius);
        historyPopupElevation = a.getDimension(R.styleable.SearchBar_sb_history_popupElevation, historyPopupElevation);
        historyPopupPadding = a.getDimension(R.styleable.SearchBar_sb_history_popupPadding, historyPopupPadding);
        historyItemTextSize = a.getDimension(R.styleable.SearchBar_sb_history_itemTextSize, historyItemTextSize);
        historyItemTextColor = a.getColor(R.styleable.SearchBar_sb_history_itemTextColor, historyItemTextColor);
        historyDividerColor = a.getColor(R.styleable.SearchBar_sb_history_dividerColor, historyDividerColor);
        historyDividerHeight = a.getDimension(R.styleable.SearchBar_sb_history_dividerHeight, historyDividerHeight);
        historyClearTextColor = a.getColor(R.styleable.SearchBar_sb_history_clearTextColor, historyClearTextColor);
        historyClearTextSize = a.getDimension(R.styleable.SearchBar_sb_history_clearTextSize, historyClearTextSize);

        a.recycle();
    }

    // ============================================================
    // 样式应用
    // ============================================================

    private void applySearchBarStyle() {
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(cornerRadius);
        bg.setStroke((int) borderWidth, borderColor);
        bg.setColor(backgroundColor);
        container.setBackground(bg);
        container.setElevation(elevation);
        container.setPadding(
                (int) paddingLeft, (int) paddingTop,
                (int) paddingRight, (int) paddingBottom);

        LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) logoImage.getLayoutParams();
        lp.width = (int) logoWidth;
        lp.height = (int) logoHeight;
        lp.setMargins(
                (int) logoMarginStart, (int) logoMarginTop,
                (int) logoMarginEnd, (int) logoMarginBottom);
        logoImage.setLayoutParams(lp);
        logoImage.setVisibility(logoVisibility);
        logoImage.setColorFilter(logoColor, PorterDuff.Mode.SRC_IN);

        LinearLayout.LayoutParams editLp = (LinearLayout.LayoutParams) editText.getLayoutParams();
        editLp.setMargins((int) editMarginStart, 0, (int) editMarginEnd, 0);
        editText.setLayoutParams(editLp);
    }

    private void applyEditTextStyle() {
        editText.setHint(hint);
        editText.setHintTextColor(hintColor);
        editText.setTextSize(TypedValue.COMPLEX_UNIT_PX, editTextSize);
        editText.setTextColor(editTextColor);
        setCursorColorInternal(editCursorColor);
    }

    private void applyIconStyle() {
        LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) searchIcon.getLayoutParams();
        lp.width = (int) searchWidth;
        lp.height = (int) searchHeight;
        lp.setMargins((int) searchMarginStart, 0, (int) searchMarginEnd, 0);
        searchIcon.setLayoutParams(lp);
        searchIcon.setColorFilter(searchColor, PorterDuff.Mode.SRC_IN);
        // 不再直接 setVisibility(searchVisibility)，统一走状态计算
        updateSearchIconVisibility();
    }

    /**
     * 根据当前配置和输入内容，计算并应用搜索图标的实际可见性。
     *
     * <p>规则：</p>
     * <ul>
     *     <li>配置为 {@link View#GONE}：始终 GONE；</li>
     *     <li>配置为 {@link #VISIBILITY_AUTO} 或 {@code searchAutoHide=true}：
     *         输入非空 → VISIBLE，输入为空 → INVISIBLE；</li>
     *     <li>配置为 {@link View#VISIBLE} / {@link View#INVISIBLE} 且未开启 autoHide：
     *         始终按配置显示。</li>
     * </ul>
     */
    private void updateSearchIconVisibility() {
        if (searchIcon == null || editText == null) return;

        if (searchVisibility == View.GONE) {
            searchIcon.setVisibility(View.GONE);
            return;
        }

        boolean autoMode = (searchVisibility == VISIBILITY_AUTO) || searchAutoHide;
        if (autoMode) {
            boolean hasText = editText.getText() != null
                    && editText.getText().length() > 0;
            searchIcon.setVisibility(hasText ? View.VISIBLE : View.INVISIBLE);
        } else {
            searchIcon.setVisibility(searchVisibility);
        }
    }

    /**
     * 设置光标颜色。
     *
     * <p>API 29+：使用官方 {@code setTextCursorDrawable(Drawable)}，传入自定义
     * {@code R.drawable.sb_cursor}，先 {@code mutate()} 再 {@code setColorFilter}。</p>
     *
     * <p>低于 29：反射 {@code mCursorDrawableRes} 指向同一个 sb_cursor，
     * 颜色固定为 drawable 中定义的颜色。</p>
     */
    private void setCursorColorInternal(@ColorInt int color) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            try {
                Drawable cursor = ContextCompat.getDrawable(getContext(), R.drawable.sb_cursor);
                if (cursor == null) return;
                Drawable mutated = cursor.mutate();
                mutated.setColorFilter(color, PorterDuff.Mode.SRC_IN);
                editText.setTextCursorDrawable(mutated);
            } catch (Exception ignored) {
            }
        } else {
            try {
                Field f = TextView.class.getDeclaredField("mCursorDrawableRes");
                f.setAccessible(true);
                f.set(editText, R.drawable.sb_cursor);
            } catch (Exception ignored) {
            }
        }
    }

    // ============================================================
    // 监听
    // ============================================================

    private void setupListeners() {
        editText.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {}

            @Override
            public void afterTextChanged(Editable s) {
                if (isSettingText) return;

                // 统一计算图标可见性：不再判断 searchVisibility == VISIBLE，
                // auto 模式下无论配置是 VISIBLE 还是 INVISIBLE，都按输入内容切换。
                updateSearchIconVisibility();

                if (s.length() > 0) {
                    dismissHistory();
                } else if (editText.hasFocus()) {
                    showHistory();
                }
            }
        });

        searchIcon.setOnClickListener(v -> performSearch());

        editText.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH
                    || actionId == EditorInfo.IME_ACTION_DONE
                    || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                    && event.getAction() == KeyEvent.ACTION_DOWN)) {
                performSearch();
                return true;
            }
            return false;
        });

        container.setOnClickListener(v -> {
            editText.requestFocus();
            showKeyboard();
            showHistory();
        });

        editText.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                if (editText.getText().length() == 0) {
                    showHistory();
                }
            } else {
                postDelayed(() -> {
                    if (!editText.hasFocus() && !isPopupShowing()) {
                        dismissHistory();
                    }
                }, 150);
            }
        });
    }

    private void performSearch() {
        String keyword = editText.getText().toString().trim();
        if (keyword.isEmpty()) return;

        if (onSearchListener != null) {
            onSearchListener.onSearch(keyword);
        }

        if (historyEnabled && historyManager != null) {
            historyManager.add(keyword);
        }

        hideKeyboard();
        dismissHistory();

        if (clearTextAfterSearch) {
            setTextSilently("");
        }
    }

    // ============================================================
    // 搜索历史
    // ============================================================

    private void initHistory() {
        if (!historyEnabled) return;
        historyManager = new SearchHistoryManager(getContext(), historyMaxCount);
    }

    private void ensureHistoryPopup() {
        if (historyPopup != null) return;

        historyRoot = LayoutInflater.from(getContext())
                .inflate(R.layout.layout_search_history_popup, null, false);
        historyList = historyRoot.findViewById(R.id.sb_history_list);
        historyDivider = historyRoot.findViewById(R.id.sb_history_divider);
        historyClear = historyRoot.findViewById(R.id.sb_history_clear);

        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(historyPopupCornerRadius);
        bg.setColor(historyPopupBgColor);
        historyRoot.setBackground(bg);

        int popupPadding = (int) historyPopupPadding;
        historyRoot.setPadding(popupPadding, popupPadding, popupPadding, popupPadding);

        historyDivider.setBackgroundColor(historyDividerColor);
        ViewGroup.LayoutParams dividerLp = historyDivider.getLayoutParams();
        dividerLp.height = Math.max(1, (int) historyDividerHeight);
        historyDivider.setLayoutParams(dividerLp);

        historyClear.setTextColor(historyClearTextColor);
        historyClear.setTextSize(TypedValue.COMPLEX_UNIT_PX, historyClearTextSize);
        historyClear.setOnClickListener(v -> {
            if (historyManager != null) {
                historyManager.clear();
            }
            historyItems.clear();
            notifyHistoryChanged();
            dismissHistory();
        });

        historyAdapter = new ArrayAdapter<String>(getContext(),
                android.R.layout.simple_list_item_1, historyItems) {
            @NonNull
            @Override
            public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                TextView tv = (TextView) super.getView(position, convertView, parent);
                tv.setTextColor(historyItemTextColor);
                tv.setTextSize(TypedValue.COMPLEX_UNIT_PX, historyItemTextSize);
                tv.setPadding((int) dp(16), (int) dp(12), (int) dp(16), (int) dp(12));
                return tv;
            }
        };
        historyList.setAdapter(historyAdapter);

        historyList.setOnItemClickListener((parent, view, position, id) -> {
            String keyword = historyItems.get(position);
            setTextSilently(keyword);
            editText.setSelection(keyword.length());
            dismissHistory();
            performSearch();
        });

        historyPopup = new PopupWindow(historyRoot,
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                true);
        historyPopup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        historyPopup.setOutsideTouchable(true);
        historyPopup.setElevation(historyPopupElevation);
        historyPopup.setFocusable(true);
    }

    public void showHistory() {
        if (!historyEnabled || historyManager == null) return;
        if (editText.getText().length() > 0) return;

        List<String> history = historyManager.load();
        if (history.isEmpty()) {
            dismissHistory();
            return;
        }

        historyItems.clear();
        historyItems.addAll(history);
        notifyHistoryChanged();

        ensureHistoryPopup();
        if (historyPopup.isShowing()) return;

        historyPopup.setWidth(container.getWidth());
        historyPopup.showAsDropDown(container, 0, (int) dp(4), Gravity.START);
    }

    public void dismissHistory() {
        if (historyPopup != null && historyPopup.isShowing()) {
            historyPopup.dismiss();
        }
    }

    private boolean isPopupShowing() {
        return historyPopup != null && historyPopup.isShowing();
    }

    private void notifyHistoryChanged() {
        if (historyAdapter != null) {
            historyAdapter.notifyDataSetChanged();
        }
        if (historyClear != null) {
            historyClear.setVisibility(historyItems.isEmpty() ? GONE : VISIBLE);
        }
    }

    /**
     * 代码回填文本，不触发 TextWatcher 的弹窗逻辑。
     * 结束后手动刷新搜索图标可见性，保证 auto 模式下状态正确。
     */
    private void setTextSilently(String text) {
        isSettingText = true;
        editText.setText(text);
        editText.setSelection(text.length());
        isSettingText = false;
        updateSearchIconVisibility();
    }

    // ============================================================
    // 公开 API
    // ============================================================

    public void setOnSearchListener(OnSearchListener listener) {
        this.onSearchListener = listener;
    }

    public void setClearTextAfterSearch(boolean clear) {
        this.clearTextAfterSearch = clear;
    }

    public String getSearchText() {
        return editText.getText().toString();
    }

    public void setSearchText(String text) {
        setTextSilently(text);
    }

    public void clearSearchText() {
        setTextSilently("");
    }

    public void showKeyboard() {
        editText.requestFocus();
        InputMethodManager imm = (InputMethodManager)
                getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.showSoftInput(editText, InputMethodManager.SHOW_IMPLICIT);
        }
    }

    public void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager)
                getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(editText.getWindowToken(), 0);
        }
    }

    public void clearHistory() {
        if (historyManager != null) {
            historyManager.clear();
        }
        historyItems.clear();
        notifyHistoryChanged();
        dismissHistory();
    }

    // ============================================================
    // 样式 Setter
    // ============================================================

    public void setCornerRadius(float radiusDp) {
        cornerRadius = dp(radiusDp);
        applySearchBarStyle();
    }

    public void setBorderWidth(float widthDp) {
        borderWidth = dp(widthDp);
        applySearchBarStyle();
    }

    public void setBorderColor(@ColorInt int color) {
        borderColor = color;
        applySearchBarStyle();
    }

    public void setBorderColorResource(@ColorRes int res) {
        setBorderColor(ContextCompat.getColor(getContext(), res));
    }

    public void setSearchBarBackgroundColor(@ColorInt int color) {
        backgroundColor = color;
        applySearchBarStyle();
    }

    public void setHint(String hint) {
        this.hint = hint;
        editText.setHint(hint);
    }

    public void setHintColor(@ColorInt int color) {
        hintColor = color;
        editText.setHintTextColor(color);
    }

    public void setCursorColor(@ColorInt int color) {
        editCursorColor = color;
        setCursorColorInternal(color);
    }

    public void setSearchIconColor(@ColorInt int color) {
        searchColor = color;
        searchIcon.setColorFilter(color, PorterDuff.Mode.SRC_IN);
    }

    public void setLogoColor(@ColorInt int color) {
        logoColor = color;
        logoImage.setColorFilter(color, PorterDuff.Mode.SRC_IN);
    }

    /**
     * 设置搜索图标可见性模式。
     *
     * @param visibility {@link View#VISIBLE}、{@link View#INVISIBLE}、{@link View#GONE}
     *                   或 {@link #VISIBILITY_AUTO}
     */
    public void setSearchIconVisibility(int visibility) {
        searchVisibility = visibility;
        updateSearchIconVisibility();
    }

    /**
     * 兼容旧 API：在 visible/invisible 基础上开启“输入为空时隐藏”。
     * 推荐直接使用 {@link #setSearchIconVisibility(int)} + {@link #VISIBILITY_AUTO}。
     */
    public void setSearchAutoHide(boolean autoHide) {
        searchAutoHide = autoHide;
        updateSearchIconVisibility();
    }

    public void setHistoryMaxCount(int count) {
        historyMaxCount = Math.max(1, count);
        if (historyManager != null) {
            historyManager = new SearchHistoryManager(getContext(), historyMaxCount);
        }
    }

    public void setHistoryPopupBackgroundColor(@ColorInt int color) {
        historyPopupBgColor = color;
        if (historyRoot != null) {
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(historyPopupCornerRadius);
            bg.setColor(color);
            historyRoot.setBackground(bg);
        }
    }

    public void setHistoryItemTextColor(@ColorInt int color) {
        historyItemTextColor = color;
        if (historyAdapter != null) {
            historyAdapter.notifyDataSetChanged();
        }
    }

    public void setHistoryItemTextSize(float sizeSp) {
        historyItemTextSize = sp(sizeSp);
        if (historyAdapter != null) {
            historyAdapter.notifyDataSetChanged();
        }
    }

    // ============================================================
    // 单位转换
    // ============================================================

    private float dp(float value) {
        return TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics());
    }

    private float sp(float value) {
        return TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP, value, getResources().getDisplayMetrics());
    }
}
