package com.exteraplugins.plugin_exporter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.text.TextUtils;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.Utilities;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.BottomSheet;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.BulletinFactory;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Main {

    private static final String TAG = "MaxCactusExport";
    private static final int MP = ViewGroup.LayoutParams.MATCH_PARENT;
    private static final int WC = ViewGroup.LayoutParams.WRAP_CONTENT;

    public static void load() {
        Log.d(TAG, "MaxCactusExport DEX loaded");
    }

    public static class ItemInfo {
        public final String id;
        public final String name;
        public final String subtext;

        public ItemInfo(String id, String name, String subtext) {
            this.id = id;
            this.name = name;
            this.subtext = subtext;
        }
    }

    // ─── Material Design 3 (M3 / Material You) Semantic Color Tokens ─────────
    // Supports Android 12+ Dynamic Color with tonal Light/Dark fallback

    public static class M3Palette {
        public final boolean dark;
        public final int surface;
        public final int surfaceContainerLow;
        public final int surfaceContainer;
        public final int surfaceContainerHigh;
        public final int surfaceContainerHighest;

        public final int primary;
        public final int onPrimary;
        public final int primaryContainer;
        public final int onPrimaryContainer;

        public final int secondaryContainer;
        public final int onSecondaryContainer;

        public final int onSurface;
        public final int onSurfaceVariant;
        public final int outline;
        public final int outlineVariant;

        public final int warningFg;
        public final int warningBg;

        private static int getSysColor(Context ctx, String name, int fallback) {
            if (ctx != null && Build.VERSION.SDK_INT >= 31) {
                try {
                    int id = ctx.getResources().getIdentifier(name, "color", "android");
                    if (id != 0) {
                        return ctx.getColor(id);
                    }
                } catch (Throwable ignored) {}
            }
            return fallback;
        }

        private static int blend(int color1, int color2, float ratio) {
            float inv = 1.0f - ratio;
            int r = (int) (Color.red(color1) * inv + Color.red(color2) * ratio);
            int g = (int) (Color.green(color1) * inv + Color.green(color2) * ratio);
            int b = (int) (Color.blue(color1) * inv + Color.blue(color2) * ratio);
            return Color.rgb(
                    Math.min(255, Math.max(0, r)),
                    Math.min(255, Math.max(0, g)),
                    Math.min(255, Math.max(0, b))
            );
        }

        public static M3Palette resolve(Context ctx) {
            boolean isDark = Theme.isCurrentThemeDark();
            return new M3Palette(ctx, isDark);
        }

        private M3Palette(Context ctx, boolean isDark) {
            this.dark = isDark;
            if (isDark) {
                int n900 = getSysColor(ctx, "system_neutral1_900", 0xFF191C20);
                int n800 = getSysColor(ctx, "system_neutral1_800", 0xFF2E3135);
                int n1000 = getSysColor(ctx, "system_neutral1_1000", 0xFF0C0E12);
                int n100 = getSysColor(ctx, "system_neutral1_100", 0xFFE2E2E9);
                int nv200 = getSysColor(ctx, "system_neutral2_200", 0xFFC4C6D0);
                int nv400 = getSysColor(ctx, "system_neutral2_400", 0xFF8E9099);
                int nv700 = getSysColor(ctx, "system_neutral2_700", 0xFF44474F);

                this.surface = blend(n900, n1000, 0.55f);
                this.surfaceContainerLow = blend(n900, n1000, 0.25f);
                this.surfaceContainer = n900;
                this.surfaceContainerHigh = blend(n900, n800, 0.45f);
                this.surfaceContainerHighest = blend(n900, n800, 0.85f);

                this.primary = getSysColor(ctx, "system_accent1_200", 0xFFB0C6FF);
                this.onPrimary = getSysColor(ctx, "system_accent1_800", 0xFF002D6E);
                this.primaryContainer = getSysColor(ctx, "system_accent1_700", 0xFF28437F);
                this.onPrimaryContainer = getSysColor(ctx, "system_accent1_100", 0xFFD9E2FF);

                this.secondaryContainer = getSysColor(ctx, "system_accent2_700", 0xFF3E4759);
                this.onSecondaryContainer = getSysColor(ctx, "system_accent2_100", 0xFFDAE2F9);

                this.onSurface = n100;
                this.onSurfaceVariant = nv200;
                this.outline = nv400;
                this.outlineVariant = nv700;

                this.warningFg = 0xFFFFB25E;
                this.warningBg = 0x2EFF9500;
            } else {
                int n10 = getSysColor(ctx, "system_neutral1_10", 0xFFFBFBFF);
                int n50 = getSysColor(ctx, "system_neutral1_50", 0xFFF0F1F8);
                int n100 = getSysColor(ctx, "system_neutral1_100", 0xFFE3E5EE);
                int n900 = getSysColor(ctx, "system_neutral1_900", 0xFF1A1B20);
                int nv700 = getSysColor(ctx, "system_neutral2_700", 0xFF45464F);
                int nv500 = getSysColor(ctx, "system_neutral2_500", 0xFF757780);
                int nv200 = getSysColor(ctx, "system_neutral2_200", 0xFFC5C6D0);

                this.surface = blend(n10, n50, 0.25f);
                this.surfaceContainerLow = blend(n10, n50, 0.55f);
                this.surfaceContainer = n50;
                this.surfaceContainerHigh = blend(n50, n100, 0.50f);
                this.surfaceContainerHighest = n100;

                this.primary = getSysColor(ctx, "system_accent1_600", 0xFF3E5AA9);
                this.onPrimary = 0xFFFAF9FF;
                this.primaryContainer = getSysColor(ctx, "system_accent1_100", 0xFFD9E2FF);
                this.onPrimaryContainer = getSysColor(ctx, "system_accent1_900", 0xFF001945);

                this.secondaryContainer = getSysColor(ctx, "system_accent2_100", 0xFFDAE2F9);
                this.onSecondaryContainer = getSysColor(ctx, "system_accent2_900", 0xFF131C2B);

                this.onSurface = n900;
                this.onSurfaceVariant = nv700;
                this.outline = nv500;
                this.outlineVariant = nv200;

                this.warningFg = 0xFFC25E00;
                this.warningBg = 0x1FED6C02;
            }
        }
    }

    public static Drawable createM3Ripple(int bgColor, int rippleColor, float topRadiusDp, float bottomRadiusDp, int strokeColor) {
        float tR = AndroidUtilities.dp(topRadiusDp);
        float bR = AndroidUtilities.dp(bottomRadiusDp);
        float[] radii = new float[] { tR, tR, tR, tR, bR, bR, bR, bR };

        GradientDrawable content = new GradientDrawable();
        content.setColor(bgColor);
        content.setCornerRadii(radii);
        if (strokeColor != 0) {
            content.setStroke(AndroidUtilities.dp(1), strokeColor);
        }

        GradientDrawable mask = new GradientDrawable();
        mask.setColor(0xFFFFFFFF);
        mask.setCornerRadii(radii);

        return new RippleDrawable(ColorStateList.valueOf(rippleColor), content, mask);
    }

    public static GradientDrawable createM3Shape(int bgColor, float topRadiusDp, float bottomRadiusDp, int strokeColor) {
        float tR = AndroidUtilities.dp(topRadiusDp);
        float bR = AndroidUtilities.dp(bottomRadiusDp);
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(bgColor);
        gd.setCornerRadii(new float[] { tR, tR, tR, tR, bR, bR, bR, bR });
        if (strokeColor != 0) {
            gd.setStroke(AndroidUtilities.dp(1), strokeColor);
        }
        return gd;
    }

    public static void pyShowSheet(
            BaseFragment fragment,
            boolean isExport,
            String itemsJson,
            String stringsJson,
            Utilities.Callback<String> callback
    ) {
        if (fragment == null || fragment.getParentActivity() == null) return;
        try {
            List<ItemInfo> items = new ArrayList<ItemInfo>();
            if (itemsJson != null && itemsJson.length() > 0) {
                JSONArray arr = new JSONArray(itemsJson);
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject obj = arr.getJSONObject(i);
                    items.add(new ItemInfo(
                            obj.getString("id"),
                            obj.optString("name", obj.getString("id")),
                            obj.optString("subtext", "")
                    ));
                }
            }

            JSONObject stringsObj = null;
            if (stringsJson != null && stringsJson.length() > 0) {
                stringsObj = new JSONObject(stringsJson);
            }

            ImportExportSheet sheet = new ImportExportSheet(
                    fragment, isExport, items, stringsObj, callback
            );
            sheet.show();
        } catch (Throwable t) {
            Log.e(TAG, "Error in pyShowSheet", t);
        }
    }

    // ─── Material Design 3 Bottom Sheet ──────────────────────────────────────

    public static class ImportExportSheet extends BottomSheet {

        private final BaseFragment fragment;
        private final boolean isExport;
        private final List<ItemInfo> items;
        private final JSONObject strings;
        private final Set<String> selected = new HashSet<String>();
        private final Utilities.Callback<String> callback;
        private final M3Palette pal;

        private TextView actionBtn;
        private TextView selectAllBtn;
        private TextView countBadge;
        private TextView warningBanner;
        private Adapter adapter;
        private boolean includeSettings = false;
        private boolean includeData = false;
        private boolean includePinned = false;

        public ImportExportSheet(
                BaseFragment fragment,
                boolean isExport,
                List<ItemInfo> items,
                JSONObject strings,
                Utilities.Callback<String> callback
        ) {
            super(fragment.getParentActivity(), false, fragment.getResourceProvider());
            this.fragment = fragment;
            this.isExport = isExport;
            this.items = items != null ? items : new ArrayList<ItemInfo>();
            this.strings = strings != null ? strings : new JSONObject();
            this.callback = callback;
            this.pal = M3Palette.resolve(fragment.getParentActivity());

            for (ItemInfo item : this.items) {
                selected.add(item.id);
            }

            buildUI(fragment.getParentActivity(), fragment);
        }

        @Override
        public boolean canDismissWithSwipe() {
            return false;
        }

        private String s(String key) {
            if (strings != null && strings.has(key)) {
                return strings.optString(key, key);
            }
            return key;
        }

        private static LinearLayout.LayoutParams lp(int w, int h) {
            return new LinearLayout.LayoutParams(w, h);
        }

        private void buildUI(final Context ctx, final BaseFragment fragment) {
            setApplyTopPadding(false);
            setApplyBottomPadding(false);
            setCanDismissWithSwipe(false);
            setCanDismissWithTouchOutside(true);
            try {
                setBackgroundColor(pal.surface);
                fixNavigationBar(pal.surface);
            } catch (Throwable ignored) {}

            final LinearLayout root = new LinearLayout(ctx);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setBackground(createM3Shape(pal.surface, 28, 0, 0));
            if (Build.VERSION.SDK_INT >= 21) {
                root.setElevation(0f);
            }

            // 1. M3 Drag Handle (32dp x 4dp capsule)
            View handle = new View(ctx);
            handle.setBackground(createM3Shape(pal.outlineVariant, 999, 999, 0));
            LinearLayout.LayoutParams handleLp = new LinearLayout.LayoutParams(AndroidUtilities.dp(32), AndroidUtilities.dp(4));
            handleLp.gravity = Gravity.CENTER_HORIZONTAL;
            handleLp.topMargin = AndroidUtilities.dp(12);
            handleLp.bottomMargin = AndroidUtilities.dp(12);
            root.addView(handle, handleLp);

            // 2. Header (Title + Selection Counter Pill + Select All Tonal Pill)
            LinearLayout header = new LinearLayout(ctx);
            header.setOrientation(LinearLayout.HORIZONTAL);
            header.setGravity(Gravity.CENTER_VERTICAL);
            header.setPadding(AndroidUtilities.dp(20), 0, AndroidUtilities.dp(16), AndroidUtilities.dp(10));

            LinearLayout titleWrap = new LinearLayout(ctx);
            titleWrap.setOrientation(LinearLayout.HORIZONTAL);
            titleWrap.setGravity(Gravity.CENTER_VERTICAL);

            TextView title = new TextView(ctx);
            title.setText(isExport ? s("export_alert_title") : s("import_alert_title"));
            title.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 21);
            title.setTypeface(Typeface.DEFAULT_BOLD);
            title.setTextColor(pal.onSurface);
            title.setSingleLine(true);
            title.setEllipsize(TextUtils.TruncateAt.END);
            titleWrap.addView(title, lp(WC, WC));

            countBadge = new TextView(ctx);
            countBadge.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
            countBadge.setTypeface(Typeface.DEFAULT_BOLD);
            countBadge.setTextColor(pal.onPrimaryContainer);
            countBadge.setBackground(createM3Shape(pal.primaryContainer, 999, 999, 0));
            countBadge.setPadding(AndroidUtilities.dp(10), AndroidUtilities.dp(3), AndroidUtilities.dp(10), AndroidUtilities.dp(3));
            LinearLayout.LayoutParams badgeLp = lp(WC, WC);
            badgeLp.leftMargin = AndroidUtilities.dp(8);
            titleWrap.addView(countBadge, badgeLp);

            LinearLayout.LayoutParams titleWrapLp = new LinearLayout.LayoutParams(0, WC, 1f);
            titleWrapLp.rightMargin = AndroidUtilities.dp(8);
            header.addView(titleWrap, titleWrapLp);

            selectAllBtn = new TextView(ctx);
            selectAllBtn.setAllCaps(false);
            selectAllBtn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
            selectAllBtn.setTypeface(Typeface.DEFAULT_BOLD);
            selectAllBtn.setTextColor(pal.onSecondaryContainer);
            selectAllBtn.setGravity(Gravity.CENTER);
            int secRipple = (pal.onSecondaryContainer & 0x00FFFFFF) | 0x22000000;
            selectAllBtn.setBackground(createM3Ripple(pal.secondaryContainer, secRipple, 999, 999, 0));
            selectAllBtn.setPadding(AndroidUtilities.dp(14), AndroidUtilities.dp(7), AndroidUtilities.dp(14), AndroidUtilities.dp(7));
            selectAllBtn.setClickable(true);
            selectAllBtn.setFocusable(true);
            selectAllBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    if (selected.size() == items.size()) {
                        selected.clear();
                    } else {
                        for (ItemInfo it : items) {
                            selected.add(it.id);
                        }
                    }
                    if (adapter != null) {
                        adapter.notifyDataSetChanged();
                    }
                    updateActionButton();
                    updateSelectAllBtn();
                }
            });
            header.addView(selectAllBtn, lp(WC, WC));
            root.addView(header, lp(MP, WC));

            // 3. M3 Tonal Info Card
            TextView infoTv = new TextView(ctx);
            infoTv.setText(isExport ? s("export_info") : s("import_info"));
            infoTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
            infoTv.setTextColor(pal.onSurfaceVariant);
            infoTv.setLineSpacing(AndroidUtilities.dp(2), 1.0f);
            infoTv.setBackground(createM3Shape(pal.surfaceContainerLow, 16, 16, 0));
            infoTv.setPadding(AndroidUtilities.dp(14), AndroidUtilities.dp(10), AndroidUtilities.dp(14), AndroidUtilities.dp(10));
            LinearLayout.LayoutParams infoLp = lp(MP, WC);
            infoLp.leftMargin = AndroidUtilities.dp(16);
            infoLp.rightMargin = AndroidUtilities.dp(16);
            infoLp.bottomMargin = AndroidUtilities.dp(12);
            root.addView(infoTv, infoLp);

            // 4. Plugin Selection List (Segmented M3 Cards inside RecyclerView)
            RecyclerView listView = new RecyclerView(ctx);
            listView.setLayoutManager(new LinearLayoutManager(ctx));
            listView.setVerticalScrollBarEnabled(true);
            listView.setItemAnimator(null);
            listView.setClipToPadding(false);
            listView.setPadding(AndroidUtilities.dp(16), 0, AndroidUtilities.dp(16), 0);
            adapter = new Adapter(ctx);
            listView.setAdapter(adapter);

            int rowEstH = AndroidUtilities.dp(56);
            int listH = Math.min(rowEstH * Math.max(items.size(), 1),
                    (int) (AndroidUtilities.displaySize.y * 0.34f));
            LinearLayout.LayoutParams listLp = lp(MP, Math.max(listH, AndroidUtilities.dp(88)));
            listLp.bottomMargin = AndroidUtilities.dp(12);
            root.addView(listView, listLp);

            // 5. Options Group (Segmented M3 Cards with M3 Switches)
            LinearLayout optionsGroup = new LinearLayout(ctx);
            optionsGroup.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams optGroupLp = lp(MP, WC);
            optGroupLp.leftMargin = AndroidUtilities.dp(16);
            optGroupLp.rightMargin = AndroidUtilities.dp(16);
            optGroupLp.bottomMargin = AndroidUtilities.dp(10);

            String settingsSub = isExport ? s("export_settings_sub") : s("import_settings_sub");
            String dataSub = isExport ? s("include_plugin_data_sub") : s("import_data_sub");
            String pinnedSub = isExport ? s("export_pinned_sub") : s("import_pinned_sub");

            optionsGroup.addView(createOptionRow(
                    ctx,
                    s("include_settings"),
                    settingsSub,
                    includeSettings,
                    20f,
                    6f,
                    true,
                    new OptionToggleCallback() {
                        @Override
                        public boolean onToggle() {
                            includeSettings = !includeSettings;
                            updateWarningBanner();
                            if (includeSettings) {
                                showWarningNotice(isExport ? s("export_warning") : s("import_warning"));
                            }
                            return includeSettings;
                        }
                    }
            ));

            optionsGroup.addView(createOptionRow(
                    ctx,
                    s("include_plugin_data"),
                    dataSub,
                    includeData,
                    6f,
                    6f,
                    true,
                    new OptionToggleCallback() {
                        @Override
                        public boolean onToggle() {
                            includeData = !includeData;
                            updateWarningBanner();
                            if (includeData) {
                                showWarningNotice(isExport ? s("export_warning") : s("import_warning"));
                            }
                            return includeData;
                        }
                    }
            ));

            optionsGroup.addView(createOptionRow(
                    ctx,
                    s("include_pinned"),
                    pinnedSub,
                    includePinned,
                    6f,
                    20f,
                    false,
                    new OptionToggleCallback() {
                        @Override
                        public boolean onToggle() {
                            includePinned = !includePinned;
                            return includePinned;
                        }
                    }
            ));

            root.addView(optionsGroup, optGroupLp);

            // Inline tonal warning card (visible when settings or data option is active)
            warningBanner = new TextView(ctx);
            warningBanner.setText(isExport ? s("export_warning") : s("import_warning"));
            warningBanner.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
            warningBanner.setTypeface(Typeface.DEFAULT_BOLD);
            warningBanner.setTextColor(pal.warningFg);
            warningBanner.setLineSpacing(AndroidUtilities.dp(2), 1.0f);
            warningBanner.setBackground(createM3Shape(pal.warningBg, 16, 16, 0));
            warningBanner.setPadding(AndroidUtilities.dp(14), AndroidUtilities.dp(9), AndroidUtilities.dp(14), AndroidUtilities.dp(9));
            warningBanner.setVisibility(View.GONE);
            LinearLayout.LayoutParams warnLp = lp(MP, WC);
            warnLp.leftMargin = AndroidUtilities.dp(16);
            warnLp.rightMargin = AndroidUtilities.dp(16);
            warnLp.bottomMargin = AndroidUtilities.dp(8);
            root.addView(warningBanner, warnLp);

            // 6. Bottom Action Bar (M3 Filled Pill CTA + edge-to-edge nav bar inset)
            final LinearLayout bottomBar = new LinearLayout(ctx);
            bottomBar.setOrientation(LinearLayout.VERTICAL);
            final int baseBottomPad = AndroidUtilities.dp(14);
            bottomBar.setPadding(
                    AndroidUtilities.dp(16),
                    AndroidUtilities.dp(6),
                    AndroidUtilities.dp(16),
                    baseBottomPad + AndroidUtilities.navigationBarHeight
            );

            actionBtn = new TextView(ctx);
            actionBtn.setGravity(Gravity.CENTER);
            actionBtn.setAllCaps(false);
            actionBtn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
            actionBtn.setTypeface(Typeface.DEFAULT_BOLD);
            actionBtn.setClickable(true);
            actionBtn.setFocusable(true);
            if (Build.VERSION.SDK_INT >= 21) {
                actionBtn.setElevation(0f);
            }
            actionBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (selected.isEmpty()) return;
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    try {
                        JSONObject res = new JSONObject();
                        JSONArray selArr = new JSONArray();
                        for (ItemInfo it : items) {
                            if (selected.contains(it.id)) {
                                selArr.put(it.id);
                            }
                        }
                        res.put("selected", selArr);
                        res.put("includeSettings", includeSettings);
                        res.put("includeData", includeData);
                        res.put("includePinned", includePinned);

                        dismiss();
                        if (callback != null) {
                            callback.run(res.toString());
                        }
                    } catch (Throwable t) {
                        Log.e(TAG, "Error in actionBtn onClick", t);
                    }
                }
            });
            bottomBar.addView(actionBtn, lp(MP, AndroidUtilities.dp(50)));

            root.addView(bottomBar, lp(MP, WC));

            if (Build.VERSION.SDK_INT >= 20) {
                root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
                    @Override
                    public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                        if (insets != null) {
                            int bottomInset = insets.getSystemWindowInsetBottom();
                            bottomBar.setPadding(
                                    AndroidUtilities.dp(16),
                                    AndroidUtilities.dp(6),
                                    AndroidUtilities.dp(16),
                                    baseBottomPad + bottomInset
                            );
                        }
                        return insets;
                    }
                });
            }

            setCustomView(root);
            updateActionButton();
            updateSelectAllBtn();
            updateWarningBanner();
        }

        private interface OptionToggleCallback {
            boolean onToggle();
        }

        private View createOptionRow(
                final Context ctx,
                String titleText,
                String subText,
                boolean initialChecked,
                float topR,
                float botR,
                boolean hasBottomGap,
                final OptionToggleCallback toggleCallback
        ) {
            LinearLayout row = new LinearLayout(ctx);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(AndroidUtilities.dp(56));
            int rowRipple = (pal.onSurface & 0x00FFFFFF) | 0x1A000000;
            row.setBackground(createM3Ripple(pal.surfaceContainer, rowRipple, topR, botR, 0));
            row.setPadding(AndroidUtilities.dp(16), AndroidUtilities.dp(10), AndroidUtilities.dp(14), AndroidUtilities.dp(10));
            row.setClickable(true);
            row.setFocusable(true);
            if (Build.VERSION.SDK_INT >= 21) {
                row.setElevation(0f);
            }

            LinearLayout textCol = new LinearLayout(ctx);
            textCol.setOrientation(LinearLayout.VERTICAL);

            TextView tvTitle = new TextView(ctx);
            tvTitle.setText(titleText);
            tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
            tvTitle.setTypeface(Typeface.DEFAULT_BOLD);
            tvTitle.setTextColor(pal.onSurface);
            tvTitle.setSingleLine(true);
            tvTitle.setEllipsize(TextUtils.TruncateAt.END);
            textCol.addView(tvTitle, lp(MP, WC));

            if (subText != null && subText.length() > 0) {
                TextView tvSub = new TextView(ctx);
                tvSub.setText(subText);
                tvSub.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
                tvSub.setTextColor(pal.onSurfaceVariant);
                tvSub.setMaxLines(2);
                tvSub.setEllipsize(TextUtils.TruncateAt.END);
                LinearLayout.LayoutParams subLp = lp(MP, WC);
                subLp.topMargin = AndroidUtilities.dp(2);
                textCol.addView(tvSub, subLp);
            }

            LinearLayout.LayoutParams textLp = new LinearLayout.LayoutParams(0, WC, 1f);
            textLp.rightMargin = AndroidUtilities.dp(12);
            row.addView(textCol, textLp);

            final FrameLayout switchHolder = new FrameLayout(ctx);
            switchHolder.addView(createM3SwitchView(ctx, pal, initialChecked));
            row.addView(switchHolder, lp(WC, WC));

            row.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    boolean nowChecked = toggleCallback.onToggle();
                    switchHolder.removeAllViews();
                    switchHolder.addView(createM3SwitchView(ctx, pal, nowChecked));
                }
            });

            LinearLayout.LayoutParams rowLp = lp(MP, WC);
            if (hasBottomGap) {
                rowLp.bottomMargin = AndroidUtilities.dp(2);
            }
            row.setLayoutParams(rowLp);
            return row;
        }

        // Authentic M3 Switch visual (wide capsule track + thumb scaling when active)
        private static View createM3SwitchView(Context ctx, M3Palette pal, boolean checked) {
            FrameLayout track = new FrameLayout(ctx);
            int trackW = AndroidUtilities.dp(48);
            int trackH = AndroidUtilities.dp(28);
            track.setLayoutParams(new FrameLayout.LayoutParams(trackW, trackH));

            int trackBg = checked ? pal.primary : pal.surfaceContainerHighest;
            int trackStroke = checked ? 0 : pal.outline;
            track.setBackground(createM3Shape(trackBg, 999, 999, trackStroke));

            View thumb = new View(ctx);
            int thumbSize = AndroidUtilities.dp(checked ? 20 : 14);
            FrameLayout.LayoutParams thumbLp = new FrameLayout.LayoutParams(thumbSize, thumbSize);
            thumbLp.gravity = Gravity.CENTER_VERTICAL | (checked ? Gravity.RIGHT : Gravity.LEFT);
            if (checked) {
                thumbLp.rightMargin = AndroidUtilities.dp(4);
            } else {
                thumbLp.leftMargin = AndroidUtilities.dp(7);
            }
            thumb.setBackground(createM3Shape(checked ? pal.onPrimary : pal.outline, 999, 999, 0));
            track.addView(thumb, thumbLp);

            return track;
        }

        // Authentic M3 Checkbox visual (rounded square with crisp check glyph)
        private static void applyM3CheckboxStyle(TextView box, M3Palette pal, boolean checked) {
            if (checked) {
                box.setBackground(createM3Shape(pal.primary, 6, 6, 0));
                box.setText("\u2713");
                box.setTextColor(pal.onPrimary);
            } else {
                GradientDrawable gd = new GradientDrawable();
                gd.setColor(0x00000000);
                gd.setCornerRadius(AndroidUtilities.dp(6));
                gd.setStroke(AndroidUtilities.dp(2), pal.outline);
                box.setBackground(gd);
                box.setText("");
            }
        }

        private void updateWarningBanner() {
            if (warningBanner != null) {
                warningBanner.setVisibility((includeSettings || includeData) ? View.VISIBLE : View.GONE);
            }
        }

        private void showWarningNotice(final String message) {
            if (message == null || message.length() == 0) return;
            AndroidUtilities.runOnUIThread(new Runnable() {
                @Override
                public void run() {
                    try {
                        if (container != null) {
                            BulletinFactory.of(container, fragment != null ? fragment.getResourceProvider() : null)
                                    .createSimpleBulletin(message, "")
                                    .show();
                        } else if (fragment != null) {
                            BulletinFactory.of(fragment).createSimpleBulletin(message, "").show();
                        }
                    } catch (Throwable t) {
                        Log.e(TAG, "Error showing bulletin notice", t);
                    }
                }
            });
        }

        private void updateActionButton() {
            if (countBadge != null) {
                countBadge.setText(selected.size() + "/" + items.size());
            }
            if (actionBtn != null) {
                String base = isExport ? s("export2") : s("import");
                actionBtn.setText(base + " (" + selected.size() + ")");
                boolean enabled = !selected.isEmpty();
                actionBtn.setEnabled(enabled);
                if (enabled) {
                    int btnRipple = (pal.onPrimary & 0x00FFFFFF) | 0x33000000;
                    actionBtn.setBackground(createM3Ripple(pal.primary, btnRipple, 999, 999, 0));
                    actionBtn.setTextColor(pal.onPrimary);
                    actionBtn.setAlpha(1.0f);
                } else {
                    actionBtn.setBackground(createM3Shape(pal.surfaceContainerHighest, 999, 999, 0));
                    actionBtn.setTextColor(pal.onSurfaceVariant);
                    actionBtn.setAlpha(0.7f);
                }
            }
        }

        private void updateSelectAllBtn() {
            if (selectAllBtn != null) {
                if (selected.size() == items.size() && !items.isEmpty()) {
                    selectAllBtn.setText(s("deselect_all"));
                } else {
                    selectAllBtn.setText(s("select_all"));
                }
            }
        }

        // ─── Segmented M3 List Adapter ───────────────────────────────────────

        private class Adapter extends RecyclerView.Adapter<Adapter.VH> {
            private final Context ctx;

            Adapter(Context ctx) {
                this.ctx = ctx;
            }

            @Override
            public VH onCreateViewHolder(ViewGroup parent, int viewType) {
                LinearLayout row = new LinearLayout(ctx);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setMinimumHeight(AndroidUtilities.dp(54));
                row.setPadding(AndroidUtilities.dp(16), AndroidUtilities.dp(10), AndroidUtilities.dp(14), AndroidUtilities.dp(10));
                row.setClickable(true);
                row.setFocusable(true);
                if (Build.VERSION.SDK_INT >= 21) {
                    row.setElevation(0f);
                }

                RecyclerView.LayoutParams rlp = new RecyclerView.LayoutParams(MP, WC);
                row.setLayoutParams(rlp);

                TextView nameTv = new TextView(ctx);
                nameTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
                nameTv.setTypeface(Typeface.DEFAULT_BOLD);
                nameTv.setTextColor(pal.onSurface);
                nameTv.setSingleLine(true);
                nameTv.setEllipsize(TextUtils.TruncateAt.END);
                LinearLayout.LayoutParams nameLp = new LinearLayout.LayoutParams(0, WC, 1f);
                nameLp.rightMargin = AndroidUtilities.dp(8);
                row.addView(nameTv, nameLp);

                TextView verPill = new TextView(ctx);
                verPill.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11);
                verPill.setTypeface(Typeface.DEFAULT_BOLD);
                verPill.setSingleLine(true);
                verPill.setPadding(AndroidUtilities.dp(9), AndroidUtilities.dp(3), AndroidUtilities.dp(9), AndroidUtilities.dp(3));
                LinearLayout.LayoutParams verLp = lp(WC, WC);
                verLp.rightMargin = AndroidUtilities.dp(12);
                row.addView(verPill, verLp);

                TextView checkBox = new TextView(ctx);
                checkBox.setGravity(Gravity.CENTER);
                checkBox.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
                checkBox.setTypeface(Typeface.DEFAULT_BOLD);
                checkBox.setIncludeFontPadding(false);
                row.addView(checkBox, lp(AndroidUtilities.dp(22), AndroidUtilities.dp(22)));

                return new VH(row, nameTv, verPill, checkBox);
            }

            @Override
            public void onBindViewHolder(final VH holder, int pos) {
                ItemInfo item = items.get(pos);
                int count = items.size();
                boolean isFirst = (pos == 0);
                boolean isLast = (pos == count - 1);
                boolean checked = selected.contains(item.id);

                float topR = isFirst ? 20f : 6f;
                float botR = isLast ? 20f : 6f;

                int bg = checked ? pal.surfaceContainerHigh : pal.surfaceContainer;
                int ripple = (pal.onSurface & 0x00FFFFFF) | 0x1A000000;
                holder.row.setBackground(createM3Ripple(bg, ripple, topR, botR, 0));

                RecyclerView.LayoutParams rlp = (RecyclerView.LayoutParams) holder.row.getLayoutParams();
                if (rlp != null) {
                    rlp.bottomMargin = isLast ? 0 : AndroidUtilities.dp(2);
                    holder.row.setLayoutParams(rlp);
                }

                holder.nameTv.setText(item.name);
                if (item.subtext != null && item.subtext.length() > 0) {
                    holder.verPill.setVisibility(View.VISIBLE);
                    holder.verPill.setText(item.subtext);
                    if (checked) {
                        holder.verPill.setTextColor(pal.onPrimaryContainer);
                        holder.verPill.setBackground(createM3Shape(pal.primaryContainer, 999, 999, 0));
                    } else {
                        holder.verPill.setTextColor(pal.onSurfaceVariant);
                        holder.verPill.setBackground(createM3Shape(pal.surfaceContainerHighest, 999, 999, 0));
                    }
                } else {
                    holder.verPill.setVisibility(View.GONE);
                }

                applyM3CheckboxStyle(holder.checkBox, pal, checked);
            }

            @Override
            public int getItemCount() {
                return items.size();
            }

            class VH extends RecyclerView.ViewHolder {
                final LinearLayout row;
                final TextView nameTv;
                final TextView verPill;
                final TextView checkBox;

                VH(LinearLayout row, TextView nameTv, TextView verPill, TextView checkBox) {
                    super(row);
                    this.row = row;
                    this.nameTv = nameTv;
                    this.verPill = verPill;
                    this.checkBox = checkBox;

                    row.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            int pos = getAdapterPosition();
                            if (pos == RecyclerView.NO_POSITION || pos < 0 || pos >= items.size()) return;
                            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                            ItemInfo item = items.get(pos);
                            if (selected.contains(item.id)) {
                                selected.remove(item.id);
                            } else {
                                selected.add(item.id);
                            }
                            notifyItemChanged(pos);
                            updateActionButton();
                            updateSelectAllBtn();
                        }
                    });
                }
            }
        }
    }
}
