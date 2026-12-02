/*
 * SPDX-FileCopyrightText: 2026 LightningOS
 * SPDX-License-Identifier: Apache-2.0
 */

package com.lightning.thunderbolt;

import static com.android.internal.util.lightning.ThemeUtils.ICON_SHAPE_KEY;

import android.app.NotificationManager;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothManager;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.wifi.WifiManager;
import android.provider.Settings;
import android.text.TextUtils;
import android.text.format.DateFormat;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceScreen;
import androidx.preference.TwoStatePreference;

import com.android.internal.util.lightning.ThemeUtils;
import com.android.settings.R;
import com.android.settings.core.SubSettingLauncher;
import com.android.settings.widget.LightningPages;
import com.android.settings.widget.LightningPalette;
import com.android.settingslib.PrimarySwitchPreference;
import com.android.settingslib.core.instrumentation.Instrumentable;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

final class ThunderboltBlocks implements LightningPages.Extension {

    private static final String TAG = "ThunderboltBlocks";

    @Override
    public void prepare(PreferenceScreen screen, LightningPages.Page page) {
        hideReplaced(screen, page);
        if (ThunderboltPages.HOME.equals(page.id)) {
            setIcon(screen, "power_menu", R.drawable.ic_tb_power_settings_new);
            setIcon(screen, "miscellaneous", R.drawable.ic_lt_widgets);
            setIcon(screen, "spoofing", R.drawable.ic_tb_masks);
        }
    }

    @Override
    public void maintain(PreferenceScreen screen, LightningPages.Page page) {
        hideReplaced(screen, page);
    }

    @Override
    public void build(Context context, LightningPages.Page page, PreferenceScreen screen,
            ViewGroup container) {
        new Builder(context, page, screen, container).build();
    }

    private static void hideReplaced(PreferenceScreen screen, LightningPages.Page page) {
        switch (page.id) {
            case ThunderboltPages.HOME:
                hide(screen, "tv_active_look");
                hide(screen, "tv_cat_style");
                hide(screen, "tv_cat_interface");
                break;
            case ThunderboltPages.COLOURS:
                hide(screen, "use_wallpaper_colors");
                hide(screen, "theme_style");
                break;
            case ThunderboltPages.STATUS_BAR:
                hide(screen, "status_bar_clock");
                hide(screen, "status_bar_battery_style");
                break;
            case ThunderboltPages.QUICK_SETTINGS:
                hide(screen, "qs_header_clock_style");
                break;
            default:
                break;
        }
    }

    private static void hide(PreferenceScreen screen, String key) {
        final Preference preference = screen.findPreference(key);
        if (preference != null && preference.isVisible()) {
            preference.setVisible(false);
        }
    }

    private static void setIcon(PreferenceScreen screen, String key, int icon) {
        final Preference preference = screen.findPreference(key);
        if (preference != null) {
            preference.setIcon(icon);
        }
    }

    private static final class Builder {

        private static final String THEME_KEY =
                Settings.Secure.THEME_CUSTOMIZATION_OVERLAY_PACKAGES;
        private static final String STYLE_KEY = "android.theme.customization.theme_style";
        private static final String SOURCE_KEY = "android.theme.customization.color_source";
        private static final String SEED_KEY = "_base_seed_color";
        private static final String[] SEEDS = {"6A4FBE", "2F5FA8", "AE4429", "0E6B69", "4D6400"};
        private static final int[] SEED_NAMES = {R.string.tb_seed_violet, R.string.tb_seed_ocean,
                R.string.tb_seed_coral, R.string.tb_seed_teal, R.string.tb_seed_olive};
        private static final int[] SEED_SHAPES = {R.drawable.lt_shape_cookie,
                R.drawable.lt_shape_clover, R.drawable.lt_shape_sunny,
                R.drawable.lt_shape_squircle, R.drawable.lt_shape_gem};

        private final Context mContext;
        private final LightningPages.Page mPage;
        private final PreferenceScreen mScreen;
        private final ViewGroup mContainer;
        private final float mDensity;
        private final boolean mDark;
        private final int mContainerColor;
        private final int mOnContainer;
        private final int mAccent;
        private final int mOnAccent;
        private final int mSurface;
        private final int mContainerHigh;
        private final int mOnSurface;
        private final int mOnVariant;
        private final int mOutline;
        private final Typeface mFont;

        Builder(Context context, LightningPages.Page page, PreferenceScreen screen,
                ViewGroup container) {
            mContext = context;
            mPage = page;
            mScreen = screen;
            mContainer = container;
            mDensity = context.getResources().getDisplayMetrics().density;
            mDark = (context.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
            mContainerColor = context.getColor(page.tone.container);
            mOnContainer = context.getColor(page.tone.onContainer);
            mAccent = context.getColor(page.tone.accent);
            mOnAccent = context.getColor(page.tone.onAccent);
            mSurface = context.getColor(R.color.lt_surface);
            mContainerHigh = context.getColor(R.color.lt_container_high);
            mOnSurface = context.getColor(R.color.lt_on_surface);
            mOnVariant = context.getColor(R.color.lt_on_surface_variant);
            mOutline = context.getColor(R.color.lt_outline);
            mFont = Typeface.create("roboto-flex", Typeface.NORMAL);
        }

        void build() {
            switch (mPage.id) {
                case ThunderboltPages.HOME:
                    buildHome();
                    break;
                case ThunderboltPages.COLOURS:
                    buildColours();
                    break;
                case ThunderboltPages.THEMES:
                    buildThemes();
                    break;
                case ThunderboltPages.LOCK:
                    buildLock();
                    break;
                case ThunderboltPages.STATUS_BAR:
                    buildStatusBar();
                    break;
                case ThunderboltPages.QUICK_SETTINGS:
                    buildQuickSettings();
                    break;
                case ThunderboltPages.SPOOFING:
                    buildSpoofing();
                    break;
                default:
                    break;
            }
        }

        private void rebuild() {
            mContainer.removeAllViews();
            new Builder(mContext, mPage, mScreen, mContainer).build();
            mContainer.setVisibility(mContainer.getChildCount() > 0 ? View.VISIBLE : View.GONE);
        }

        private int dp(float value) {
            return Math.round(value * mDensity);
        }

        private String str(int res) {
            return mContext.getString(res);
        }

        private TextView text(CharSequence value, float sp, int weight, int color) {
            final TextView view = new TextView(mContext);
            view.setText(value);
            view.setTextSize(sp);
            view.setTypeface(mFont);
            view.setFontVariationSettings("'wght' " + weight);
            view.setTextColor(color);
            view.setIncludeFontPadding(false);
            return view;
        }

        private GradientDrawable shape(int color, float tl, float tr, float br, float bl) {
            final GradientDrawable drawable = new GradientDrawable();
            drawable.setColor(color);
            drawable.setCornerRadii(LightningPalette.radii(dp(tl), dp(tr), dp(br), dp(bl)));
            return drawable;
        }

        private GradientDrawable round(int color, float radius) {
            return shape(color, radius, radius, radius, radius);
        }

        private Drawable pressable(Drawable shape) {
            return new RippleDrawable(
                    ColorStateList.valueOf(mContext.getColor(R.color.lt_ripple)), shape, shape);
        }

        private ImageView icon(int res, int sizeDp, int color) {
            final ImageView view = new ImageView(mContext);
            view.setImageResource(res);
            view.setImageTintList(ColorStateList.valueOf(color));
            view.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            view.setLayoutParams(new LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp)));
            return view;
        }

        private ImageView shapeView(int shapeRes, int sizeDp, int color) {
            final ImageView view = new ImageView(mContext);
            view.setImageResource(shapeRes);
            view.setImageTintList(ColorStateList.valueOf(color));
            view.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            view.setLayoutParams(new FrameLayout.LayoutParams(dp(sizeDp), dp(sizeDp)));
            return view;
        }

        private LinearLayout.LayoutParams blockParams() {
            final LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (mContainer.getChildCount() > 0) {
                params.topMargin = dp(12);
            }
            return params;
        }

        private LinearLayout card(int padH, int padV, boolean vertical) {
            final LinearLayout card = new LinearLayout(mContext);
            card.setOrientation(vertical ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
            card.setBaselineAligned(false);
            card.setBackground(round(mSurface, 32));
            card.setPadding(dp(padH), dp(padV), dp(padH), dp(padV));
            return card;
        }

        private void label(int res) {
            final LinearLayout row = new LinearLayout(mContext);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setBaselineAligned(false);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(8), dp(6), dp(8), dp(3));
            final View diamond = new View(mContext);
            diamond.setBackground(round(mAccent, 3));
            diamond.setRotation(45);
            row.addView(diamond, new LinearLayout.LayoutParams(dp(9), dp(9)));
            final TextView title = text(str(res), 12, 800, mOnVariant);
            title.setAllCaps(true);
            title.setLetterSpacing(0.15f);
            final LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            params.setMarginStart(dp(10));
            row.addView(title, params);
            mContainer.addView(row, blockParams());
        }

        private void add(View view) {
            final LinearLayout.LayoutParams params = blockParams();
            if (mContainer.getChildCount() > 0 && isLabel(
                    mContainer.getChildAt(mContainer.getChildCount() - 1))) {
                params.topMargin = dp(6);
            }
            mContainer.addView(view, params);
        }

        private boolean isLabel(View view) {
            return view instanceof LinearLayout && ((LinearLayout) view).getChildCount() == 2
                    && ((LinearLayout) view).getChildAt(0).getRotation() == 45;
        }

        private void launch(String fragment) {
            new SubSettingLauncher(mContext)
                    .setDestination(fragment)
                    .setSourceMetricsCategory(Instrumentable.METRICS_CATEGORY_UNKNOWN)
                    .setTitleRes(-1)
                    .launch();
        }

        private void click(String key) {
            final Preference preference = mScreen.findPreference(key);
            if (preference != null) {
                preference.performClick();
            }
        }

        private boolean system(String key) {
            return Settings.System.getInt(mContext.getContentResolver(), key, 0) != 0;
        }

        private boolean secure(String key) {
            return Settings.Secure.getInt(mContext.getContentResolver(), key, 0) != 0;
        }

        private void setSetting(String key, boolean secure, boolean value) {
            if (secure) {
                Settings.Secure.putInt(mContext.getContentResolver(), key, value ? 1 : 0);
            } else {
                Settings.System.putInt(mContext.getContentResolver(), key, value ? 1 : 0);
            }
            final Preference preference = mScreen.findPreference(key);
            if (preference instanceof TwoStatePreference) {
                ((TwoStatePreference) preference).setChecked(value);
            } else if (preference instanceof PrimarySwitchPreference) {
                ((PrimarySwitchPreference) preference).setChecked(value);
            }
        }

        private static final class Card {
            final int icon;
            final CharSequence title;
            final CharSequence value;
            final boolean on;
            final Runnable action;

            Card(int icon, CharSequence title, CharSequence value, boolean on, Runnable action) {
                this.icon = icon;
                this.title = title;
                this.value = value;
                this.on = on;
                this.action = action;
            }
        }

        private Card toggleCard(int icon, int title, String key, boolean secure) {
            final boolean on = secure ? secure(key) : system(key);
            return new Card(icon, str(title), str(on ? R.string.tb_on : R.string.tb_off), on,
                    () -> {
                        setSetting(key, secure, !on);
                        rebuild();
                    });
        }

        private void cards(List<Card> cards) {
            final HorizontalScrollView scroll = new HorizontalScrollView(mContext);
            scroll.setHorizontalScrollBarEnabled(false);
            scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
            scroll.setClipToPadding(false);
            scroll.setPadding(dp(16), 0, dp(16), 0);
            final LinearLayout row = new LinearLayout(mContext);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setBaselineAligned(false);
            for (int i = 0; i < cards.size(); i++) {
                final Card card = cards.get(i);
                final boolean first = i == 0;
                final boolean last = i == cards.size() - 1;
                final int fg = card.on ? mOnAccent : mOnSurface;
                final LinearLayout view = new LinearLayout(mContext);
                view.setOrientation(LinearLayout.VERTICAL);
                view.setPadding(dp(16), dp(16), dp(16), dp(16));
                view.setBackground(pressable(shape(card.on ? mAccent : mContainerHigh,
                        first ? 32 : 12, last ? 32 : 12, last ? 32 : 12, first ? 32 : 12)));
                view.addView(icon(card.icon, 28, fg));
                view.addView(new View(mContext), new LinearLayout.LayoutParams(1, 0, 1f));
                final TextView title = text(card.title, 16, 700, fg);
                title.setMaxLines(1);
                title.setEllipsize(TextUtils.TruncateAt.END);
                view.addView(title);
                final TextView value = text(card.value, 13, 600, fg);
                value.setAlpha(0.8f);
                value.setMaxLines(1);
                value.setEllipsize(TextUtils.TruncateAt.END);
                final LinearLayout.LayoutParams valueParams = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                valueParams.topMargin = dp(3);
                view.addView(value, valueParams);
                view.setContentDescription(TextUtils.concat(card.title, ", ", card.value));
                view.setClickable(true);
                view.setFocusable(true);
                view.setOnClickListener(v -> card.action.run());
                final LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(150),
                        dp(132));
                if (!last) {
                    params.setMarginEnd(dp(8));
                }
                row.addView(view, params);
            }
            scroll.addView(row);
            final LinearLayout.LayoutParams params = blockParams();
            params.setMarginStart(-dp(16));
            params.setMarginEnd(-dp(16));
            if (mContainer.getChildCount() > 0 && isLabel(
                    mContainer.getChildAt(mContainer.getChildCount() - 1))) {
                params.topMargin = dp(6);
            }
            mContainer.addView(scroll, params);
        }

        private void tiles(Object[][] items) {
            final LinearLayout grid = new LinearLayout(mContext);
            grid.setOrientation(LinearLayout.VERTICAL);
            final float[][] pairRadii = {{32, 12, 12, 32}, {12, 32, 32, 12}};
            final float[][] quadRadii = {{32, 32, 12, 32}, {32, 32, 32, 12}, {12, 32, 32, 32},
                    {32, 12, 32, 32}};
            LinearLayout row = null;
            for (int i = 0; i < items.length; i++) {
                if (i % 2 == 0) {
                    row = new LinearLayout(mContext);
                    row.setOrientation(LinearLayout.HORIZONTAL);
                    row.setBaselineAligned(false);
                    final LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, dp(132));
                    if (i > 0) {
                        rowParams.topMargin = dp(8);
                    }
                    grid.addView(row, rowParams);
                }
                final LightningPalette.Tone tone = (LightningPalette.Tone) items[i][0];
                final int bg = mContext.getColor(tone.container);
                final int fg = mContext.getColor(tone.onContainer);
                final float[] r = items.length == 2 ? pairRadii[i] : quadRadii[i % 4];
                final LinearLayout tile = new LinearLayout(mContext);
                tile.setOrientation(LinearLayout.VERTICAL);
                tile.setPadding(dp(16), dp(14), dp(16), dp(16));
                tile.setBackground(pressable(shape(bg, r[0], r[1], r[2], r[3])));
                final FrameLayout badge = new FrameLayout(mContext);
                badge.addView(shapeView((Integer) items[i][3], 48,
                        mContext.getColor(tone.accent)));
                final ImageView glyph = icon((Integer) items[i][4], 24,
                        mContext.getColor(tone.onAccent));
                badge.addView(glyph, new FrameLayout.LayoutParams(dp(24), dp(24),
                        Gravity.CENTER));
                tile.addView(badge, new LinearLayout.LayoutParams(dp(48), dp(48)));
                tile.addView(new View(mContext), new LinearLayout.LayoutParams(1, 0, 1f));
                final TextView title = text((CharSequence) items[i][1], 17, 700, fg);
                title.setMaxLines(2);
                tile.addView(title);
                final TextView sub = text((CharSequence) items[i][2], 13, 600, fg);
                sub.setAlpha(0.78f);
                sub.setMaxLines(1);
                sub.setEllipsize(TextUtils.TruncateAt.END);
                final LinearLayout.LayoutParams subParams = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                subParams.topMargin = dp(2);
                tile.addView(sub, subParams);
                final String fragment = (String) items[i][5];
                tile.setClickable(true);
                tile.setFocusable(true);
                tile.setOnClickListener(v -> launch(fragment));
                final LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.MATCH_PARENT, 1f);
                if (i % 2 == 0) {
                    params.setMarginEnd(dp(4));
                } else {
                    params.setMarginStart(dp(4));
                }
                row.addView(tile, params);
            }
            add(grid);
        }

        private interface Pick {
            void onPick(int index);
        }

        private void chips(CharSequence[] labels, int selected, Pick pick) {
            final FlowLayout flow = new FlowLayout(mContext, dp(6));
            flow.setBackground(round(mSurface, 32));
            flow.setPadding(dp(14), dp(14), dp(14), dp(14));
            for (int i = 0; i < labels.length; i++) {
                final boolean on = i == selected;
                final LinearLayout chip = new LinearLayout(mContext);
                chip.setOrientation(LinearLayout.HORIZONTAL);
                chip.setBaselineAligned(false);
                chip.setGravity(Gravity.CENTER_VERTICAL);
                chip.setPadding(dp(16), 0, dp(16), 0);
                chip.setBackground(pressable(round(on ? mAccent : mContainerHigh,
                        on ? 14 : 22)));
                final int fg = on ? mOnAccent : mOnSurface;
                if (on) {
                    final ImageView check = icon(R.drawable.ic_lt_check, 18, fg);
                    final LinearLayout.LayoutParams checkParams = new LinearLayout.LayoutParams(
                            dp(18), dp(18));
                    checkParams.setMarginEnd(dp(6));
                    chip.addView(check, checkParams);
                }
                chip.addView(text(labels[i], 14, 700, fg));
                chip.setClickable(true);
                chip.setFocusable(true);
                chip.setSelected(on);
                chip.setContentDescription(labels[i]);
                final int index = i;
                chip.setOnClickListener(v -> pick.onPick(index));
                flow.addView(chip, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                        dp(44)));
            }
            add(flow);
        }

        private void segmented(CharSequence[] labels, int[] icons, int selected, Pick pick) {
            final LinearLayout card = card(14, 14, false);
            for (int i = 0; i < labels.length; i++) {
                final boolean on = i == selected;
                final boolean first = i == 0;
                final boolean last = i == labels.length - 1;
                final float start = on || first ? 26 : 10;
                final float end = on || last ? 26 : 10;
                final LinearLayout button = new LinearLayout(mContext);
                button.setOrientation(LinearLayout.VERTICAL);
                button.setGravity(Gravity.CENTER);
                button.setBackground(pressable(shape(on ? mAccent : mContainerHigh, start, end,
                        end, start)));
                final int fg = on ? mOnAccent : mOnSurface;
                button.addView(icon(icons[i], 26, fg));
                final TextView label = text(labels[i], 13, 700, fg);
                label.setMaxLines(1);
                final LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                labelParams.topMargin = dp(4);
                button.addView(label, labelParams);
                button.setClickable(true);
                button.setFocusable(true);
                button.setSelected(on);
                button.setContentDescription(labels[i]);
                final int index = i;
                button.setOnClickListener(v -> pick.onPick(index));
                final LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, dp(76),
                        1f);
                if (!last) {
                    params.setMarginEnd(dp(4));
                }
                card.addView(button, params);
            }
            add(card);
        }

        private void mainSwitch(int titleRes, boolean on, Runnable toggle) {
            final LinearLayout pill = new LinearLayout(mContext);
            pill.setOrientation(LinearLayout.HORIZONTAL);
            pill.setBaselineAligned(false);
            pill.setGravity(Gravity.CENTER_VERTICAL);
            pill.setPadding(dp(26), 0, dp(14), 0);
            pill.setBackground(pressable(round(on ? mAccent : mContainerHigh, 38)));
            final TextView title = text(str(titleRes), 18, 700, on ? mOnAccent : mOnSurface);
            pill.addView(title, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            final LinearLayout track = new LinearLayout(mContext);
            track.setGravity((on ? Gravity.END : Gravity.START) | Gravity.CENTER_VERTICAL);
            track.setPadding(dp(4), 0, dp(4), 0);
            track.setBackground(round(on ? mContainerColor : mSurface, 17));
            final FrameLayout thumb = new FrameLayout(mContext);
            thumb.setBackground(round(on ? mAccent : mOutline, 13));
            thumb.addView(icon(on ? R.drawable.ic_lt_check : R.drawable.ic_lt_close, 18,
                    on ? mOnAccent : mSurface),
                    new FrameLayout.LayoutParams(dp(18), dp(18), Gravity.CENTER));
            track.addView(thumb, new LinearLayout.LayoutParams(dp(26), dp(26)));
            pill.addView(track, new LinearLayout.LayoutParams(dp(56), dp(34)));
            pill.setClickable(true);
            pill.setFocusable(true);
            pill.setAccessibilityDelegate(new View.AccessibilityDelegate() {
                @Override
                public void onInitializeAccessibilityNodeInfo(View host,
                        android.view.accessibility.AccessibilityNodeInfo info) {
                    super.onInitializeAccessibilityNodeInfo(host, info);
                    info.setClassName("android.widget.Switch");
                    info.setCheckable(true);
                    info.setChecked(on);
                }
            });
            pill.setOnClickListener(v -> toggle.run());
            final LinearLayout.LayoutParams params = blockParams();
            params.height = dp(76);
            mContainer.addView(pill, params);
        }

        private JSONObject theme() {
            try {
                final String raw = Settings.Secure.getString(mContext.getContentResolver(),
                        THEME_KEY);
                return new JSONObject(TextUtils.isEmpty(raw) ? "{}" : raw);
            } catch (JSONException e) {
                return new JSONObject();
            }
        }

        private void applyTheme(JSONObject json) {
            try {
                json.put("_applied_timestamp", System.currentTimeMillis());
            } catch (JSONException e) {
                Log.w(TAG, "Unable to stamp the theme", e);
            }
            Settings.Secure.putString(mContext.getContentResolver(), THEME_KEY, json.toString());
        }

        private boolean usesWallpaper(JSONObject json) {
            return !"preset".equals(json.optString(SOURCE_KEY));
        }

        private void setWallpaperColours(boolean useWallpaper) {
            final JSONObject json = theme();
            try {
                if (useWallpaper) {
                    json.remove("android.theme.customization.system_palette");
                    json.remove("android.theme.customization.accent_color");
                    json.remove(SEED_KEY);
                    final String current = json.optString(SOURCE_KEY);
                    json.put(SOURCE_KEY, "lock_wallpaper".equals(current) || "lock".equals(current)
                            ? "lock_wallpaper" : "home_wallpaper");
                } else {
                    json.put(SOURCE_KEY, "preset");
                    if (!json.has(SEED_KEY)) {
                        putSeed(json, SEEDS[0]);
                    }
                }
            } catch (JSONException e) {
                Log.w(TAG, "Unable to change the colour source", e);
                return;
            }
            applyTheme(json);
            final Preference preference = mScreen.findPreference("use_wallpaper_colors");
            if (preference instanceof TwoStatePreference) {
                ((TwoStatePreference) preference).setChecked(useWallpaper);
            }
        }

        private static void putSeed(JSONObject json, String hex) throws JSONException {
            json.put(SEED_KEY, hex);
            json.put("android.theme.customization.system_palette", hex);
            json.put("android.theme.customization.accent_color", hex);
            json.put(SOURCE_KEY, "preset");
        }

        private void setSeed(String hex) {
            final JSONObject json = theme();
            try {
                putSeed(json, hex);
            } catch (JSONException e) {
                Log.w(TAG, "Unable to set the seed colour", e);
                return;
            }
            applyTheme(json);
            final Preference preference = mScreen.findPreference("use_wallpaper_colors");
            if (preference instanceof TwoStatePreference) {
                ((TwoStatePreference) preference).setChecked(false);
            }
        }

        private void setStyle(String value) {
            final JSONObject json = theme();
            try {
                json.put(STYLE_KEY, value);
            } catch (JSONException e) {
                Log.w(TAG, "Unable to set the theme style", e);
                return;
            }
            applyTheme(json);
            final Preference preference = mScreen.findPreference("theme_style");
            if (preference instanceof ListPreference) {
                ((ListPreference) preference).setValue(value);
            }
        }

        private int styleIndex(JSONObject json, String[] values) {
            final String style = json.optString(STYLE_KEY, values.length > 0 ? values[0] : "");
            for (int i = 0; i < values.length; i++) {
                if (values[i].equalsIgnoreCase(style)) {
                    return i;
                }
            }
            return 0;
        }

        private String styleName() {
            final String[] values = mContext.getResources()
                    .getStringArray(R.array.monet_engine_style_values);
            final String[] entries = mContext.getResources()
                    .getStringArray(R.array.monet_engine_style_entries);
            final int index = styleIndex(theme(), values);
            return index < entries.length ? entries[index] : str(R.string.tv_hero_fallback);
        }

        private int system(int res) {
            return mContext.getColor(res);
        }

        private String hex(int color) {
            return String.format(Locale.ROOT, "%06X", 0xFFFFFF & color);
        }

        private void buildHome() {
            final JSONObject json = theme();
            final boolean wallpaper = usesWallpaper(json);
            final LinearLayout look = card(16, 16, false);
            final FrameLayout phone = new FrameLayout(mContext);
            final GradientDrawable frame = round(system(mDark
                    ? android.R.color.system_accent1_800 : android.R.color.system_accent1_100), 24);
            frame.setStroke(dp(3), mOnSurface);
            phone.setBackground(frame);
            final int onScreen = system(mDark ? android.R.color.system_accent1_100
                    : android.R.color.system_accent1_900);
            final LinearLayout screen = new LinearLayout(mContext);
            screen.setOrientation(LinearLayout.VERTICAL);
            screen.setPadding(dp(12), dp(14), dp(12), dp(12));
            final Date now = new Date();
            final String time = DateFormat.format(DateFormat.is24HourFormat(mContext)
                    ? "HH\nmm" : "hh\nmm", now).toString();
            final TextView clock = text(time, 32, 300, onScreen);
            clock.setFontVariationSettings("'wdth' 125, 'wght' 300");
            clock.setLineSpacing(0, 0.92f);
            screen.addView(clock);
            final TextView date = text(DateFormat.format(str(R.string.tb_look_date_pattern), now),
                    9, 700, onScreen);
            date.setAlpha(0.8f);
            final LinearLayout.LayoutParams dateParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dateParams.topMargin = dp(6);
            screen.addView(date, dateParams);
            screen.addView(new View(mContext), new LinearLayout.LayoutParams(1, 0, 1f));
            final int[] tiles = {system(android.R.color.system_accent1_600), mSurface,
                    system(android.R.color.system_accent3_200),
                    system(android.R.color.system_accent1_600)};
            for (int r = 0; r < 2; r++) {
                final LinearLayout row = new LinearLayout(mContext);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setBaselineAligned(false);
                for (int c = 0; c < 2; c++) {
                    final View tile = new View(mContext);
                    tile.setBackground(round(tiles[r * 2 + c], (r + c) % 2 == 0 ? 12 : 8));
                    final LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0, dp(24),
                            1f);
                    if (c == 0) {
                        tp.setMarginEnd(dp(5));
                    }
                    row.addView(tile, tp);
                }
                final LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                if (r == 1) {
                    rp.topMargin = dp(5);
                }
                screen.addView(row, rp);
            }
            phone.addView(screen, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            phone.setClipToOutline(true);
            look.addView(phone, new LinearLayout.LayoutParams(dp(118), dp(218)));

            final LinearLayout side = new LinearLayout(mContext);
            side.setOrientation(LinearLayout.VERTICAL);
            final TextView label = text(str(R.string.tb_look_label), 11, 800, mOnVariant);
            label.setAllCaps(true);
            label.setLetterSpacing(0.15f);
            side.addView(label);
            final TextView name = text(styleName(), 26, 720, mOnSurface);
            name.setFontVariationSettings("'wdth' 110, 'wght' 720");
            final LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            nameParams.topMargin = dp(4);
            side.addView(name, nameParams);
            final String source = wallpaper ? str(R.string.tb_look_wallpaper)
                    : mContext.getString(R.string.tb_look_custom, json.optString(SEED_KEY,
                            hex(system(android.R.color.system_accent1_600))));
            final TextView sub = text(source, 13, 400, mOnVariant);
            final LinearLayout.LayoutParams subParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            subParams.topMargin = dp(4);
            side.addView(sub, subParams);
            final LinearLayout dots = new LinearLayout(mContext);
            dots.setOrientation(LinearLayout.HORIZONTAL);
            dots.setBaselineAligned(false);
            final int[] swatches = {android.R.color.system_accent1_600,
                    android.R.color.system_accent2_500, android.R.color.system_accent3_600,
                    android.R.color.system_neutral1_500, android.R.color.system_neutral2_500};
            for (int i = 0; i < swatches.length; i++) {
                final View dot = new View(mContext);
                final GradientDrawable circle = new GradientDrawable();
                circle.setShape(GradientDrawable.OVAL);
                circle.setColor(system(swatches[i]));
                circle.setStroke(dp(2), mSurface);
                dot.setBackground(circle);
                final LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(28),
                        dp(28));
                if (i > 0) {
                    params.setMarginStart(dp(4));
                }
                dots.addView(dot, params);
            }
            final LinearLayout.LayoutParams dotsParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dotsParams.topMargin = dp(12);
            side.addView(dots, dotsParams);
            side.addView(new View(mContext), new LinearLayout.LayoutParams(1, 0, 1f));
            final LinearLayout buttons = new LinearLayout(mContext);
            buttons.setOrientation(LinearLayout.HORIZONTAL);
            buttons.setBaselineAligned(false);
            final LinearLayout edit = new LinearLayout(mContext);
            edit.setOrientation(LinearLayout.HORIZONTAL);
            edit.setBaselineAligned(false);
            edit.setGravity(Gravity.CENTER);
            edit.setBackground(pressable(round(mAccent, 22)));
            edit.addView(icon(R.drawable.ic_lt_palette, 18, mOnAccent));
            final TextView editLabel = text(str(R.string.tb_look_edit), 14, 700, mOnAccent);
            final LinearLayout.LayoutParams editLabelParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            editLabelParams.setMarginStart(dp(6));
            edit.addView(editLabel, editLabelParams);
            edit.setClickable(true);
            edit.setFocusable(true);
            edit.setOnClickListener(v -> launch(ThunderboltPages.FRAGMENT_COLOURS));
            buttons.addView(edit, new LinearLayout.LayoutParams(0, dp(44), 1f));
            final FrameLayout shuffle = new FrameLayout(mContext);
            shuffle.setBackground(pressable(round(mContainerHigh, 22)));
            shuffle.addView(icon(R.drawable.ic_tb_shuffle, 20, mOnSurface),
                    new FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER));
            shuffle.setClickable(true);
            shuffle.setFocusable(true);
            shuffle.setContentDescription(str(R.string.tb_look_shuffle));
            shuffle.setOnClickListener(v -> {
                final String current = theme().optString(SEED_KEY, "");
                int next = 0;
                for (int i = 0; i < SEEDS.length; i++) {
                    if (SEEDS[i].equalsIgnoreCase(current)) {
                        next = (i + 1) % SEEDS.length;
                    }
                }
                setSeed(SEEDS[next]);
                rebuild();
            });
            final LinearLayout.LayoutParams shuffleParams = new LinearLayout.LayoutParams(dp(44),
                    dp(44));
            shuffleParams.setMarginStart(dp(6));
            buttons.addView(shuffle, shuffleParams);
            side.addView(buttons);
            final LinearLayout.LayoutParams sideParams = new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.MATCH_PARENT, 1f);
            sideParams.setMarginStart(dp(16));
            look.addView(side, sideParams);
            look.setOnClickListener(v -> launch(ThunderboltPages.FRAGMENT_COLOURS));
            add(look);

            label(R.string.tb_label_quick);
            final List<Card> cards = new ArrayList<>();
            cards.add(new Card(R.drawable.ic_tb_format_color_fill,
                    str(R.string.tb_card_wallpaper_colours),
                    wallpaper ? styleName() : str(R.string.tb_off), wallpaper, () -> {
                        setWallpaperColours(!wallpaper);
                        rebuild();
                    }));
            cards.add(toggleCard(R.drawable.ic_tb_data_usage, R.string.tb_card_dynamic_bar,
                    "ax_dynamic_bar_enabled", true));
            cards.add(toggleCard(R.drawable.ic_lt_music_note, R.string.tb_card_now_playing,
                    "nowplaying_enabled", false));
            cards.add(toggleCard(R.drawable.ic_tb_swap_vert, R.string.tb_card_network_traffic,
                    "network_traffic_enabled", false));
            cards.add(toggleCard(R.drawable.ic_tb_layers, R.string.tb_card_depth_wallpaper,
                    "depth_wallpaper_enabled", false));
            cards(cards);

            label(R.string.tb_label_style);
            tiles(new Object[][] {
                    {LightningPalette.WALLPAPER, str(R.string.tb_colours_title),
                            mContext.getString(R.string.tb_tile_colours_sub, styleName()),
                            R.drawable.lt_shape_cookie, R.drawable.ic_lt_palette,
                            ThunderboltPages.FRAGMENT_COLOURS},
                    {LightningPalette.APPS, str(R.string.tb_themes_title),
                            str(R.string.tb_tile_themes_sub), R.drawable.lt_shape_clover,
                            R.drawable.ic_tb_format_paint, ThunderboltPages.FRAGMENT_THEMES}});
            label(R.string.tb_label_interface);
            tiles(new Object[][] {
                    {LightningPalette.MODES, str(R.string.tb_lock_title),
                            str(R.string.tb_tile_lock_sub), R.drawable.lt_shape_sunny,
                            R.drawable.ic_lt_lock, ThunderboltPages.FRAGMENT_LOCK},
                    {LightningPalette.NETWORK, str(R.string.tb_statusbar_title),
                            str(R.string.tb_tile_statusbar_sub), R.drawable.lt_shape_pill,
                            R.drawable.ic_tb_top_panel_open, ThunderboltPages.FRAGMENT_STATUS_BAR},
                    {LightningPalette.NOTIFICATIONS, str(R.string.tb_notifications_title),
                            str(R.string.tb_tile_notifications_sub), R.drawable.lt_shape_squircle,
                            R.drawable.ic_lt_notifications,
                            ThunderboltPages.FRAGMENT_NOTIFICATIONS},
                    {LightningPalette.DEVICES, str(R.string.tb_qs_title),
                            str(R.string.tb_tile_qs_sub), R.drawable.lt_shape_cookie,
                            R.drawable.ic_tb_toggle_on, ThunderboltPages.FRAGMENT_QUICK_SETTINGS}});
        }

        private void buildColours() {
            final JSONObject json = theme();
            final boolean wallpaper = usesWallpaper(json);
            final LinearLayout palette = card(18, 18, true);
            final LinearLayout top = new LinearLayout(mContext);
            top.setOrientation(LinearLayout.HORIZONTAL);
            top.setBaselineAligned(false);
            top.setGravity(Gravity.CENTER_VERTICAL);
            final int seed = system(android.R.color.system_accent1_600);
            final FrameLayout badge = new FrameLayout(mContext);
            badge.addView(shapeView(R.drawable.lt_shape_sunny, 64, seed));
            top.addView(badge, new LinearLayout.LayoutParams(dp(64), dp(64)));
            final LinearLayout info = new LinearLayout(mContext);
            info.setOrientation(LinearLayout.VERTICAL);
            final TextView label = text(str(R.string.tb_palette_label), 11, 800, mOnVariant);
            label.setAllCaps(true);
            label.setLetterSpacing(0.15f);
            info.addView(label);
            final TextView value = text("#" + json.optString(SEED_KEY, hex(seed)), 22, 720,
                    mOnSurface);
            value.setTypeface(Typeface.MONOSPACE);
            info.addView(value);
            info.addView(text(str(wallpaper ? R.string.tb_look_wallpaper
                    : R.string.tb_seed_custom), 13, 400, mOnVariant));
            final LinearLayout.LayoutParams infoParams = new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            infoParams.setMarginStart(dp(14));
            top.addView(info, infoParams);
            palette.addView(top);
            final int[] names = {R.string.tb_palette_primary, R.string.tb_palette_secondary,
                    R.string.tb_palette_tertiary, R.string.tb_palette_neutral,
                    R.string.tb_palette_variant};
            final int[][] tones = {
                    {android.R.color.system_accent1_900, android.R.color.system_accent1_800,
                            android.R.color.system_accent1_700, android.R.color.system_accent1_600,
                            android.R.color.system_accent1_500, android.R.color.system_accent1_400,
                            android.R.color.system_accent1_200, android.R.color.system_accent1_100},
                    {android.R.color.system_accent2_900, android.R.color.system_accent2_800,
                            android.R.color.system_accent2_700, android.R.color.system_accent2_600,
                            android.R.color.system_accent2_500, android.R.color.system_accent2_400,
                            android.R.color.system_accent2_200, android.R.color.system_accent2_100},
                    {android.R.color.system_accent3_900, android.R.color.system_accent3_800,
                            android.R.color.system_accent3_700, android.R.color.system_accent3_600,
                            android.R.color.system_accent3_500, android.R.color.system_accent3_400,
                            android.R.color.system_accent3_200, android.R.color.system_accent3_100},
                    {android.R.color.system_neutral1_900, android.R.color.system_neutral1_800,
                            android.R.color.system_neutral1_700,
                            android.R.color.system_neutral1_600,
                            android.R.color.system_neutral1_500,
                            android.R.color.system_neutral1_400,
                            android.R.color.system_neutral1_200,
                            android.R.color.system_neutral1_100},
                    {android.R.color.system_neutral2_900, android.R.color.system_neutral2_800,
                            android.R.color.system_neutral2_700,
                            android.R.color.system_neutral2_600,
                            android.R.color.system_neutral2_500,
                            android.R.color.system_neutral2_400,
                            android.R.color.system_neutral2_200,
                            android.R.color.system_neutral2_100}};
            for (int r = 0; r < names.length; r++) {
                final LinearLayout row = new LinearLayout(mContext);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setBaselineAligned(false);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.addView(text(str(names[r]), 12, 700, mOnVariant),
                        new LinearLayout.LayoutParams(dp(86), ViewGroup.LayoutParams.WRAP_CONTENT));
                final LinearLayout stripes = new LinearLayout(mContext);
                stripes.setOrientation(LinearLayout.HORIZONTAL);
                stripes.setBaselineAligned(false);
                stripes.setBackground(round(0, 11));
                stripes.setClipToOutline(true);
                for (int t = 0; t < tones[r].length; t++) {
                    final View stripe = new View(mContext);
                    stripe.setBackgroundColor(system(tones[r][t]));
                    stripes.addView(stripe, new LinearLayout.LayoutParams(0,
                            ViewGroup.LayoutParams.MATCH_PARENT, 1f));
                }
                row.addView(stripes, new LinearLayout.LayoutParams(0, dp(22), 1f));
                final LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                rowParams.topMargin = dp(10);
                palette.addView(row, rowParams);
            }
            add(palette);

            mainSwitch(R.string.tb_use_wallpaper_colours, wallpaper, () -> {
                setWallpaperColours(!wallpaper);
                rebuild();
            });

            label(R.string.tb_label_seed);
            final LinearLayout swatches = card(16, 16, false);
            final String current = wallpaper ? "" : json.optString(SEED_KEY, "");
            for (int i = 0; i < SEEDS.length; i++) {
                final boolean on = SEEDS[i].equalsIgnoreCase(current);
                final FrameLayout swatch = new FrameLayout(mContext);
                swatch.addView(shapeView(SEED_SHAPES[i], 52,
                        0xFF000000 | Integer.parseInt(SEEDS[i], 16)));
                if (on) {
                    swatch.addView(icon(R.drawable.ic_lt_check, 22, 0xFFFFFFFF),
                            new FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER));
                }
                swatch.setClickable(true);
                swatch.setFocusable(true);
                swatch.setSelected(on);
                swatch.setContentDescription(str(SEED_NAMES[i]));
                swatch.setBackground(pressable(round(0, 26)));
                final String seedHex = SEEDS[i];
                swatch.setOnClickListener(v -> {
                    setSeed(seedHex);
                    rebuild();
                });
                swatches.addView(swatch, new LinearLayout.LayoutParams(0, dp(52), 1f));
            }
            add(swatches);

            label(R.string.tb_label_theme_style);
            final String[] values = mContext.getResources()
                    .getStringArray(R.array.monet_engine_style_values);
            final CharSequence[] entries = mContext.getResources()
                    .getStringArray(R.array.monet_engine_style_entries);
            chips(entries, styleIndex(json, values), index -> {
                if (index < values.length) {
                    setStyle(values[index]);
                    rebuild();
                }
            });
        }

        private void buildThemes() {
            final ThemeUtils themes = ThemeUtils.getInstance(mContext);
            final List<String> packages = themes.getOverlayPackagesForCategory(ICON_SHAPE_KEY,
                    "android");
            final String applied = themes.getOverlayInfos(ICON_SHAPE_KEY).stream()
                    .filter(info -> info.isEnabled())
                    .map(info -> info.getPackageName())
                    .findFirst()
                    .orElse("android");
            label(R.string.tb_label_icon_shape);
            final LinearLayout card = card(16, 16, true);
            final HorizontalScrollView scroll = new HorizontalScrollView(mContext);
            scroll.setHorizontalScrollBarEnabled(false);
            scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
            final LinearLayout row = new LinearLayout(mContext);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setBaselineAligned(false);
            final PackageLabel labels = new PackageLabel(mContext);
            for (String pkg : packages) {
                final boolean on = pkg.equals(applied);
                final LinearLayout option = new LinearLayout(mContext);
                option.setOrientation(LinearLayout.VERTICAL);
                option.setGravity(Gravity.CENTER_HORIZONTAL);
                final FrameLayout holder = new FrameLayout(mContext);
                final GradientDrawable ring = round(0, 20);
                if (on) {
                    ring.setStroke(dp(3), mAccent);
                }
                holder.setBackground(ring);
                final View preview = new View(mContext);
                final Drawable shape = themes.createShapeDrawable(pkg);
                if (shape != null) {
                    preview.setBackground(shape);
                    preview.setBackgroundTintList(ColorStateList.valueOf(
                            on ? mAccent : mContainerHigh));
                }
                holder.addView(preview, new FrameLayout.LayoutParams(dp(44), dp(44),
                        Gravity.CENTER));
                option.addView(holder, new LinearLayout.LayoutParams(dp(56), dp(56)));
                final TextView name = text(labels.get(pkg), 12, 700, mOnSurface);
                name.setMaxLines(1);
                name.setEllipsize(TextUtils.TruncateAt.END);
                name.setGravity(Gravity.CENTER);
                final LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(
                        dp(64), ViewGroup.LayoutParams.WRAP_CONTENT);
                nameParams.topMargin = dp(6);
                option.addView(name, nameParams);
                option.setClickable(true);
                option.setFocusable(true);
                option.setSelected(on);
                option.setContentDescription(name.getText());
                option.setOnClickListener(v -> {
                    if (!on) {
                        themes.setOverlayEnabled(ICON_SHAPE_KEY, pkg, "android");
                        rebuild();
                    }
                });
                final LinearLayout.LayoutParams optionParams = new LinearLayout.LayoutParams(
                        dp(64), ViewGroup.LayoutParams.WRAP_CONTENT);
                optionParams.setMarginEnd(dp(8));
                row.addView(option, optionParams);
            }
            scroll.addView(row);
            card.addView(scroll);

            final Drawable selected = themes.createShapeDrawable(applied);
            final LinearLayout grid = new LinearLayout(mContext);
            grid.setOrientation(LinearLayout.VERTICAL);
            grid.setBackground(round(mContainerColor, 24));
            grid.setPadding(dp(16), dp(16), dp(16), dp(16));
            final Object[][] apps = {
                    {R.drawable.ic_lt_call, LightningPalette.NETWORK},
                    {R.drawable.ic_lt_photo_camera, LightningPalette.NOTIFICATIONS},
                    {R.drawable.ic_lt_music_note, LightningPalette.WALLPAPER},
                    {R.drawable.ic_lt_alarm, LightningPalette.SECURITY},
                    {R.drawable.ic_lt_wifi, LightningPalette.DEVICES},
                    {R.drawable.ic_lt_palette, LightningPalette.DISPLAY},
                    {R.drawable.ic_lt_notifications, LightningPalette.APPS},
                    {R.drawable.ic_lt_settings, LightningPalette.SYSTEM}};
            for (int r = 0; r < 2; r++) {
                final LinearLayout appRow = new LinearLayout(mContext);
                appRow.setOrientation(LinearLayout.HORIZONTAL);
                appRow.setBaselineAligned(false);
                for (int c = 0; c < 4; c++) {
                    final Object[] app = apps[r * 4 + c];
                    final LightningPalette.Tone tone = (LightningPalette.Tone) app[1];
                    final FrameLayout appIcon = new FrameLayout(mContext);
                    if (selected != null) {
                        final Drawable bg = selected.getConstantState() != null
                                ? selected.getConstantState().newDrawable().mutate() : selected;
                        bg.setTintList(ColorStateList.valueOf(mContext.getColor(tone.accent)));
                        appIcon.setBackground(bg);
                    }
                    appIcon.addView(icon((Integer) app[0], 22,
                            mContext.getColor(tone.onAccent)),
                            new FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER));
                    final FrameLayout cell = new FrameLayout(mContext);
                    cell.addView(appIcon, new FrameLayout.LayoutParams(dp(48), dp(48),
                            Gravity.CENTER));
                    appRow.addView(cell, new LinearLayout.LayoutParams(0, dp(56), 1f));
                }
                grid.addView(appRow);
            }
            final LinearLayout.LayoutParams gridParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            gridParams.topMargin = dp(14);
            card.addView(grid, gridParams);
            add(card);
        }

        private void buildLock() {
            label(R.string.tb_label_clock_style);
            final LinearLayout card = card(16, 16, true);
            final FrameLayout phone = new FrameLayout(mContext);
            phone.setBackground(round(mContainerColor, 30));
            final GradientDrawable frame = round(Color.TRANSPARENT, 30);
            frame.setStroke(dp(4), mOnSurface);
            phone.setForeground(frame);
            phone.setClipToOutline(true);
            final ImageView blob = shapeView(R.drawable.lt_shape_sunny, 260, mAccent);
            final FrameLayout.LayoutParams blobParams = new FrameLayout.LayoutParams(dp(260),
                    dp(260), Gravity.BOTTOM | Gravity.START);
            blobParams.setMarginStart(-dp(50));
            blobParams.bottomMargin = -dp(110);
            phone.addView(blob, blobParams);
            final LinearLayout content = new LinearLayout(mContext);
            content.setOrientation(LinearLayout.VERTICAL);
            content.setGravity(Gravity.CENTER_HORIZONTAL);
            content.setPadding(dp(12), dp(30), dp(12), dp(18));
            final Date now = new Date();
            final TextView date = text(DateFormat.format(str(R.string.tb_look_date_pattern), now)
                    + " · " + str(R.string.tb_preview_weather), 12, 700, mOnContainer);
            date.setGravity(Gravity.CENTER);
            date.setMaxLines(1);
            date.setEllipsize(TextUtils.TruncateAt.END);
            content.addView(date, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            final TextView clock = text(DateFormat.format(DateFormat.is24HourFormat(mContext)
                    ? "HH\nmm" : "hh\nmm", now), 64, 200, mOnContainer);
            clock.setFontVariationSettings("'wdth' 125, 'wght' 200");
            clock.setGravity(Gravity.CENTER);
            clock.setLineSpacing(0, 0.9f);
            final LinearLayout.LayoutParams clockParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clockParams.topMargin = dp(8);
            content.addView(clock, clockParams);
            content.addView(new View(mContext), new LinearLayout.LayoutParams(1, 0, 1f));
            if (system("nowplaying_enabled")) {
                final LinearLayout playing = new LinearLayout(mContext);
                playing.setOrientation(LinearLayout.HORIZONTAL);
                playing.setBaselineAligned(false);
                playing.setGravity(Gravity.CENTER_VERTICAL);
                playing.setPadding(dp(10), 0, dp(12), 0);
                playing.setBackground(round(mSurface, 22));
                playing.addView(icon(R.drawable.ic_lt_music_note, 20, mAccent));
                final TextView playingLabel = text(str(R.string.tb_preview_now_playing), 11, 700,
                        mOnSurface);
                final LinearLayout.LayoutParams pl = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                pl.setMarginStart(dp(8));
                playing.addView(playingLabel, pl);
                content.addView(playing, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, dp(40)));
            }
            phone.addView(content, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            phone.setClickable(true);
            phone.setFocusable(true);
            phone.setContentDescription(str(R.string.tb_label_clock_style));
            phone.setOnClickListener(v -> click("clock_styles_settings"));
            final LinearLayout.LayoutParams phoneParams = new LinearLayout.LayoutParams(dp(190),
                    dp(330));
            phoneParams.gravity = Gravity.CENTER_HORIZONTAL;
            card.addView(phone, phoneParams);

            final LinearLayout styles = new LinearLayout(mContext);
            styles.setOrientation(LinearLayout.HORIZONTAL);
            styles.setBaselineAligned(false);
            styles.setGravity(Gravity.CENTER_HORIZONTAL);
            final Object[][] faces = {{"15\n45", 20, 200, 125}, {"15:45", 16, 800, 100},
                    {"15\n45", 20, 300, 50}, {"15:45", 16, 600, 151}};
            for (int i = 0; i < faces.length; i++) {
                final TextView face = text((String) faces[i][0], (Integer) faces[i][1],
                        (Integer) faces[i][2], i == 0 ? mOnAccent : mOnSurface);
                face.setFontVariationSettings("'wdth' " + faces[i][3] + ", 'wght' "
                        + faces[i][2]);
                face.setGravity(Gravity.CENTER);
                face.setBackground(pressable(round(i == 0 ? mAccent : mContainerHigh, 18)));
                face.setClickable(true);
                face.setFocusable(true);
                face.setContentDescription(str(R.string.tb_label_clock_style));
                face.setOnClickListener(v -> click("clock_styles_settings"));
                final LinearLayout.LayoutParams fp = new LinearLayout.LayoutParams(dp(72),
                        dp(88));
                if (i > 0) {
                    fp.setMarginStart(dp(8));
                }
                styles.addView(face, fp);
            }
            final LinearLayout.LayoutParams stylesParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            stylesParams.topMargin = dp(14);
            card.addView(styles, stylesParams);
            add(card);

            label(R.string.tb_label_features);
            final List<Card> cards = new ArrayList<>();
            cards.add(toggleCard(R.drawable.ic_tb_layers, R.string.tb_card_depth_wallpaper,
                    "depth_wallpaper_enabled", false));
            cards.add(toggleCard(R.drawable.ic_lt_music_note, R.string.tb_card_now_playing,
                    "nowplaying_enabled", false));
            cards.add(toggleCard(R.drawable.ic_tb_wallpaper, R.string.tb_card_ambient_wallpaper,
                    "doze_always_on_wallpaper_enabled", true));
            cards.add(toggleCard(R.drawable.ic_lt_battery_charging_full,
                    R.string.tb_card_charging_time, "lockscreen_charging_time", false));
            cards(cards);
        }

        private void buildStatusBar() {
            final ListPreference clockPref = findList("status_bar_clock");
            final String clockLabel = clockPref != null && clockPref.getEntry() != null
                    ? clockPref.getEntry().toString().toLowerCase(Locale.ROOT) : "";
            final LinearLayout card = card(16, 16, true);
            final FrameLayout bar = new FrameLayout(mContext);
            bar.setBackground(round(0xFF0E1014, 26));
            final View cutout = new View(mContext);
            final GradientDrawable hole = new GradientDrawable();
            hole.setShape(GradientDrawable.OVAL);
            hole.setColor(0xFF000000);
            hole.setStroke(dp(2), 0xFF23262E);
            cutout.setBackground(hole);
            bar.addView(cutout, new FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER));
            final TextView clock = text(DateFormat.format(DateFormat.is24HourFormat(mContext)
                    ? "HH:mm" : "h:mm", new Date()), 14, 700, 0xFFF1F2F7);
            final boolean hidden = clockLabel.contains("hid");
            final int clockGravity = clockLabel.contains("left") ? Gravity.START
                    : clockLabel.contains("cent") ? Gravity.CENTER_HORIZONTAL : Gravity.END;
            final LinearLayout icons = new LinearLayout(mContext);
            icons.setOrientation(LinearLayout.HORIZONTAL);
            icons.setBaselineAligned(false);
            icons.setGravity(Gravity.CENTER_VERTICAL);
            if (system("network_traffic_enabled")) {
                final TextView traffic = text(str(R.string.tb_bar_traffic), 9, 700, mAccent);
                traffic.setGravity(Gravity.END);
                icons.addView(traffic);
            }
            final ImageView signal = icon(R.drawable.ic_lt_signal_cellular_alt, 16, 0xFFF1F2F7);
            final ImageView wifi = icon(R.drawable.ic_lt_wifi, 16, 0xFFF1F2F7);
            final LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(dp(16),
                    dp(16));
            iconParams.setMarginStart(dp(6));
            icons.addView(signal, iconParams);
            icons.addView(wifi, new LinearLayout.LayoutParams(iconParams));
            if (!hidden && clockGravity == Gravity.END) {
                final LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                cp.setMarginStart(dp(6));
                icons.addView(clock, cp);
            }
            final TextView battery = text("57", 10, 800, 0xFF0E1014);
            battery.setGravity(Gravity.CENTER);
            battery.setPadding(dp(5), 0, dp(5), 0);
            battery.setBackground(round(0xFFF1F2F7, 5));
            final LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, dp(14));
            bp.setMarginStart(dp(6));
            icons.addView(battery, bp);
            final FrameLayout.LayoutParams iconsParams = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.END | Gravity.CENTER_VERTICAL);
            iconsParams.setMarginEnd(dp(18));
            bar.addView(icons, iconsParams);
            if (!hidden && clockGravity != Gravity.END) {
                final FrameLayout.LayoutParams cp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                        clockGravity | Gravity.CENTER_VERTICAL);
                if (clockGravity == Gravity.START) {
                    cp.setMarginStart(dp(18));
                } else {
                    clock.setBackgroundColor(0xFF0E1014);
                    clock.setPadding(dp(8), 0, dp(8), 0);
                    cp.setMarginStart(dp(48));
                }
                bar.addView(clock, cp);
            }
            card.addView(bar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    dp(52)));
            final TextView hint = text(str(R.string.tb_bar_hint), 12, 400, mOnVariant);
            hint.setPadding(dp(6), 0, dp(6), 0);
            final LinearLayout.LayoutParams hintParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            hintParams.topMargin = dp(12);
            card.addView(hint, hintParams);
            add(card);

            if (clockPref != null && clockPref.getEntries() != null) {
                label(R.string.tb_label_clock_position);
                final CharSequence[] entries = clockPref.getEntries();
                final CharSequence[] values = clockPref.getEntryValues();
                final int[] icons2 = new int[entries.length];
                for (int i = 0; i < entries.length; i++) {
                    final String name = entries[i].toString().toLowerCase(Locale.ROOT);
                    icons2[i] = name.contains("left") ? R.drawable.ic_tb_align_horizontal_left
                            : name.contains("cent") ? R.drawable.ic_tb_align_horizontal_center
                                    : name.contains("hid") ? R.drawable.ic_lt_visibility_off
                                            : R.drawable.ic_tb_align_horizontal_right;
                }
                segmented(entries, icons2, clockPref.findIndexOfValue(clockPref.getValue()),
                        index -> setList(clockPref, values[index].toString()));
            }

            final ListPreference batteryPref = findList("status_bar_battery_style");
            if (batteryPref != null && batteryPref.getEntries() != null) {
                label(R.string.tb_label_battery_style);
                batteryStyles(batteryPref);
            }

            label(R.string.tb_label_features);
            final List<Card> cards = new ArrayList<>();
            cards.add(new Card(R.drawable.ic_tb_view_compact, str(R.string.tb_card_dynamic_island),
                    str(R.string.tb_open), false, () -> click("status_bar_dynamic_island")));
            cards.add(toggleCard(R.drawable.ic_tb_data_usage, R.string.tb_card_dynamic_bar,
                    "ax_dynamic_bar_enabled", true));
            cards.add(toggleCard(R.drawable.ic_tb_radio_button_checked,
                    R.string.tb_card_cutout_ring, "cutout_progress_enabled", true));
            cards.add(toggleCard(R.drawable.ic_tb_swap_vert, R.string.tb_card_network_traffic,
                    "network_traffic_enabled", false));
            cards(cards);
        }

        private ListPreference findList(String key) {
            final Preference preference = mScreen.findPreference(key);
            return preference instanceof ListPreference ? (ListPreference) preference : null;
        }

        private void setList(ListPreference preference, String value) {
            if (preference.callChangeListener(value)) {
                preference.setValue(value);
            }
            rebuild();
        }

        private void batteryStyles(ListPreference preference) {
            final CharSequence[] entries = preference.getEntries();
            final CharSequence[] values = preference.getEntryValues();
            final int selected = preference.findIndexOfValue(preference.getValue());
            final LinearLayout grid = new LinearLayout(mContext);
            grid.setOrientation(LinearLayout.VERTICAL);
            grid.setBackground(round(mSurface, 32));
            grid.setPadding(dp(14), dp(14), dp(14), dp(14));
            LinearLayout row = null;
            for (int i = 0; i < entries.length; i++) {
                if (i % 4 == 0) {
                    row = new LinearLayout(mContext);
                    row.setOrientation(LinearLayout.HORIZONTAL);
                    row.setBaselineAligned(false);
                    final LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, dp(92));
                    if (i > 0) {
                        rp.topMargin = dp(6);
                    }
                    grid.addView(row, rp);
                }
                final boolean on = i == selected;
                final int fg = on ? mOnAccent : mOnSurface;
                final LinearLayout option = new LinearLayout(mContext);
                option.setOrientation(LinearLayout.VERTICAL);
                option.setGravity(Gravity.CENTER);
                option.setPadding(dp(4), 0, dp(4), 0);
                option.setBackground(pressable(round(on ? mAccent : mContainerHigh,
                        on ? 24 : 12)));
                final String name = entries[i].toString().toLowerCase(Locale.ROOT);
                final TextView glyph = new TextView(mContext);
                final GradientDrawable outline = new GradientDrawable();
                int width = 16;
                int height = 26;
                if (name.contains("circle")) {
                    outline.setShape(GradientDrawable.OVAL);
                    width = 26;
                    if (name.contains("dot")) {
                        outline.setStroke(dp(3), fg, dp(3), dp(2));
                    } else {
                        outline.setStroke(dp(3), fg);
                    }
                } else if (name.contains("text")) {
                    width = 34;
                    glyph.setText("57%");
                    glyph.setTextSize(10);
                    glyph.setTextColor(fg);
                    glyph.setTypeface(mFont);
                    glyph.setGravity(Gravity.CENTER);
                } else if (name.contains("hid")) {
                    outline.setStroke(dp(2), fg, dp(3), dp(3));
                    outline.setCornerRadius(dp(4));
                } else {
                    outline.setStroke(dp(2), fg);
                    outline.setCornerRadius(dp(4));
                }
                glyph.setBackground(outline);
                option.addView(glyph, new LinearLayout.LayoutParams(dp(width), dp(height)));
                final TextView label = text(entries[i], 11, 700, fg);
                label.setGravity(Gravity.CENTER);
                label.setMaxLines(2);
                label.setEllipsize(TextUtils.TruncateAt.END);
                final LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.topMargin = dp(8);
                option.addView(label, lp);
                option.setClickable(true);
                option.setFocusable(true);
                option.setSelected(on);
                option.setContentDescription(entries[i]);
                final String value = values[i].toString();
                option.setOnClickListener(v -> setList(preference, value));
                final LinearLayout.LayoutParams op = new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.MATCH_PARENT, 1f);
                if (i % 4 != 0) {
                    op.setMarginStart(dp(6));
                }
                row.addView(option, op);
            }
            if (row != null) {
                for (int i = entries.length % 4; i != 0 && i < 4; i++) {
                    final LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(0, 1, 1f);
                    sp.setMarginStart(dp(6));
                    row.addView(new View(mContext), sp);
                }
            }
            add(grid);
        }

        private void buildQuickSettings() {
            final LinearLayout card = card(16, 16, true);
            final FrameLayout brightness = new FrameLayout(mContext);
            brightness.setBackground(round(mContainerHigh, 24));
            brightness.setClipToOutline(true);
            final FrameLayout fill = new FrameLayout(mContext);
            fill.setBackground(round(mAccent, 24));
            fill.addView(icon(R.drawable.ic_lt_brightness_6, 22, mOnAccent),
                    new FrameLayout.LayoutParams(dp(22), dp(22),
                            Gravity.START | Gravity.CENTER_VERTICAL));
            fill.setPadding(dp(14), 0, 0, 0);
            brightness.addView(fill, new FrameLayout.LayoutParams(dp(200),
                    ViewGroup.LayoutParams.MATCH_PARENT));
            card.addView(brightness, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(48)));

            final WifiManager wifi = mContext.getSystemService(WifiManager.class);
            final BluetoothManager bluetooth = mContext.getSystemService(BluetoothManager.class);
            final BluetoothAdapter adapter = bluetooth != null ? bluetooth.getAdapter() : null;
            final NotificationManager notifications =
                    mContext.getSystemService(NotificationManager.class);
            final boolean dnd = notifications != null
                    && notifications.getCurrentInterruptionFilter()
                            > NotificationManager.INTERRUPTION_FILTER_ALL;
            final Object[][] tiles = {
                    {R.drawable.ic_lt_wifi, R.string.tb_qs_wifi,
                            wifi != null && wifi.isWifiEnabled()},
                    {R.drawable.ic_lt_bluetooth, R.string.tb_qs_bluetooth,
                            adapter != null && adapter.isEnabled()},
                    {R.drawable.ic_tb_flashlight_on, R.string.tb_qs_torch, false},
                    {R.drawable.ic_lt_dark_mode, R.string.tb_qs_dark, mDark},
                    {R.drawable.ic_lt_do_not_disturb_on, R.string.tb_qs_dnd, dnd},
                    {R.drawable.ic_lt_screen_rotation, R.string.tb_qs_rotate,
                            Settings.System.getInt(mContext.getContentResolver(),
                                    Settings.System.ACCELEROMETER_ROTATION, 0) != 0}};
            for (int r = 0; r < 3; r++) {
                final LinearLayout row = new LinearLayout(mContext);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setBaselineAligned(false);
                for (int c = 0; c < 2; c++) {
                    final Object[] tile = tiles[r * 2 + c];
                    final boolean on = (Boolean) tile[2];
                    final int fg = on ? mOnAccent : mOnSurface;
                    final LinearLayout pill = new LinearLayout(mContext);
                    pill.setOrientation(LinearLayout.HORIZONTAL);
                    pill.setBaselineAligned(false);
                    pill.setGravity(Gravity.CENTER_VERTICAL);
                    pill.setPadding(dp(12), 0, dp(12), 0);
                    pill.setBackground(round(on ? mAccent : mContainerHigh, 30));
                    final FrameLayout bubble = new FrameLayout(mContext);
                    bubble.setBackground(round(on ? (mDark ? 0x33000000 : 0x38FFFFFF)
                            : mSurface, 18));
                    bubble.addView(icon((Integer) tile[0], 20, fg),
                            new FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER));
                    pill.addView(bubble, new LinearLayout.LayoutParams(dp(36), dp(36)));
                    final TextView title = text(str((Integer) tile[1]), 13, 700, fg);
                    title.setMaxLines(1);
                    title.setEllipsize(TextUtils.TruncateAt.END);
                    final LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT);
                    tp.setMarginStart(dp(10));
                    pill.addView(title, tp);
                    final LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(0, dp(60),
                            1f);
                    if (c == 0) {
                        pp.setMarginEnd(dp(8));
                    }
                    row.addView(pill, pp);
                }
                final LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                rp.topMargin = dp(8);
                card.addView(row, rp);
            }

            final LinearLayout media = new LinearLayout(mContext);
            media.setOrientation(LinearLayout.VERTICAL);
            media.setBackground(round(mContainerColor, 24));
            media.setPadding(dp(14), dp(12), dp(14), dp(12));
            final LinearLayout head = new LinearLayout(mContext);
            head.setOrientation(LinearLayout.HORIZONTAL);
            head.setBaselineAligned(false);
            head.setGravity(Gravity.CENTER_VERTICAL);
            final View art = new View(mContext);
            art.setBackground(round(mAccent, 12));
            head.addView(art, new LinearLayout.LayoutParams(dp(40), dp(40)));
            final LinearLayout titles = new LinearLayout(mContext);
            titles.setOrientation(LinearLayout.VERTICAL);
            titles.addView(text(str(R.string.tb_qs_media_title), 13, 700, mOnContainer));
            final TextView mediaSub = text(str(R.string.tb_qs_media_sub), 13, 500, mOnContainer);
            mediaSub.setAlpha(0.8f);
            titles.addView(mediaSub);
            final LinearLayout.LayoutParams titlesParams = new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            titlesParams.setMarginStart(dp(10));
            head.addView(titles, titlesParams);
            final FrameLayout pause = new FrameLayout(mContext);
            pause.setBackground(round(mAccent, 20));
            pause.addView(icon(R.drawable.ic_tb_pause, 22, mOnAccent),
                    new FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER));
            head.addView(pause, new LinearLayout.LayoutParams(dp(40), dp(40)));
            media.addView(head);
            final ImageView wave = new ImageView(mContext);
            final com.android.settings.widget.LightningWaveDrawable drawable =
                    new com.android.settings.widget.LightningWaveDrawable(dp(4), dp(8),
                            mContainerHigh, mAccent);
            drawable.setFraction(0.6f);
            wave.setImageDrawable(drawable);
            wave.setScaleType(ImageView.ScaleType.FIT_XY);
            final LinearLayout.LayoutParams waveParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(14));
            waveParams.topMargin = dp(8);
            media.addView(wave, waveParams);
            final LinearLayout.LayoutParams mediaParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            mediaParams.topMargin = dp(8);
            card.addView(media, mediaParams);
            add(card);

            final ListPreference clockPref = findList("qs_header_clock_style");
            if (clockPref != null && clockPref.getEntries() != null) {
                label(R.string.tb_label_header_clock);
                final CharSequence[] values = clockPref.getEntryValues();
                chips(clockPref.getEntries(), clockPref.findIndexOfValue(clockPref.getValue()),
                        index -> setList(clockPref, values[index].toString()));
            }
        }

        private void buildSpoofing() {
            final boolean tricky = system("spoof_trickystore_enabled");
            final boolean pif = system("spoof_pif_enabled");
            final boolean photos = secure("pi_photos_spoof");
            final int count = (tricky ? 1 : 0) + (pif ? 1 : 0) + (photos ? 1 : 0);
            final LinearLayout card = card(20, 18, true);
            final LinearLayout top = new LinearLayout(mContext);
            top.setOrientation(LinearLayout.HORIZONTAL);
            top.setBaselineAligned(false);
            top.setGravity(Gravity.BOTTOM);
            final LinearLayout left = new LinearLayout(mContext);
            left.setOrientation(LinearLayout.VERTICAL);
            final TextView label = text(str(R.string.tb_spoof_label), 12, 800, mOnVariant);
            label.setAllCaps(true);
            label.setLetterSpacing(0.13f);
            left.addView(label);
            final String full = mContext.getString(R.string.tb_spoof_active, count);
            final String number = String.valueOf(count);
            final LinearLayout value = new LinearLayout(mContext);
            value.setOrientation(LinearLayout.HORIZONTAL);
            value.setBaselineAligned(false);
            value.setGravity(Gravity.BOTTOM);
            final TextView big = text(number, 56, 760, mAccent);
            big.setFontVariationSettings("'wdth' 118, 'wght' 760");
            value.addView(big);
            final TextView rest = text(full.substring(Math.min(full.length(),
                    full.indexOf(number) + number.length())), 20, 650, mOnVariant);
            final LinearLayout.LayoutParams restParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            restParams.bottomMargin = dp(8);
            value.addView(rest, restParams);
            left.addView(value);
            top.addView(left, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            final FrameLayout badge = new FrameLayout(mContext);
            badge.setBackground(round(mContainerColor, 20));
            badge.addView(icon(R.drawable.ic_lt_verified_user, 28, mOnContainer),
                    new FrameLayout.LayoutParams(dp(28), dp(28), Gravity.CENTER));
            top.addView(badge, new LinearLayout.LayoutParams(dp(56), dp(56)));
            card.addView(top);
            final LinearLayout checks = new LinearLayout(mContext);
            checks.setOrientation(LinearLayout.HORIZONTAL);
            checks.setBaselineAligned(false);
            final Object[][] items = {{R.string.tb_spoof_trickystore, tricky},
                    {R.string.tb_spoof_pif, pif}, {R.string.tb_spoof_photos, photos}};
            for (int i = 0; i < items.length; i++) {
                final boolean on = (Boolean) items[i][1];
                final int fg = on ? mOnContainer : mContext.getColor(R.color.lt_location_accent);
                final LinearLayout cell = new LinearLayout(mContext);
                cell.setOrientation(LinearLayout.VERTICAL);
                cell.setGravity(Gravity.CENTER);
                cell.setBackground(shape(on ? mContainerColor : mContainerHigh,
                        i == 0 ? 20 : 8, i == 2 ? 20 : 8, i == 2 ? 20 : 8, i == 0 ? 20 : 8));
                cell.addView(icon(on ? R.drawable.ic_tb_check_circle : R.drawable.ic_tb_cancel,
                        22, fg));
                final TextView name = text(str((Integer) items[i][0]), 12, 750, fg);
                final LinearLayout.LayoutParams np = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                np.topMargin = dp(2);
                cell.addView(name, np);
                final LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(0, dp(64), 1f);
                if (i > 0) {
                    cp.setMarginStart(dp(3));
                }
                checks.addView(cell, cp);
            }
            final LinearLayout.LayoutParams checksParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            checksParams.topMargin = dp(12);
            card.addView(checks, checksParams);
            final TextView hint = text(str(R.string.tb_spoof_hint), 13, 400, mOnVariant);
            final LinearLayout.LayoutParams hintParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            hintParams.topMargin = dp(12);
            card.addView(hint, hintParams);
            add(card);
        }
    }

    private static final class PackageLabel {
        private final Context mContext;

        PackageLabel(Context context) {
            mContext = context;
        }

        String get(String pkg) {
            if ("android".equals(pkg)) {
                return mContext.getString(R.string.default_value);
            }
            try {
                return mContext.getPackageManager().getApplicationInfo(pkg, 0)
                        .loadLabel(mContext.getPackageManager()).toString();
            } catch (android.content.pm.PackageManager.NameNotFoundException e) {
                return pkg;
            }
        }
    }

    private static final class FlowLayout extends ViewGroup {
        private final int mGap;

        FlowLayout(Context context, int gap) {
            super(context);
            mGap = gap;
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            final int width = MeasureSpec.getSize(widthMeasureSpec);
            final int available = width - getPaddingLeft() - getPaddingRight();
            int x = 0;
            int y = 0;
            int rowHeight = 0;
            for (int i = 0; i < getChildCount(); i++) {
                final View child = getChildAt(i);
                child.measure(MeasureSpec.makeMeasureSpec(available, MeasureSpec.AT_MOST),
                        MeasureSpec.makeMeasureSpec(child.getLayoutParams().height,
                                MeasureSpec.EXACTLY));
                if (x > 0 && x + child.getMeasuredWidth() > available) {
                    x = 0;
                    y += rowHeight + mGap;
                    rowHeight = 0;
                }
                x += child.getMeasuredWidth() + mGap;
                rowHeight = Math.max(rowHeight, child.getMeasuredHeight());
            }
            setMeasuredDimension(width, y + rowHeight + getPaddingTop() + getPaddingBottom());
        }

        @Override
        protected void onLayout(boolean changed, int l, int t, int r, int b) {
            final int available = r - l - getPaddingLeft() - getPaddingRight();
            final boolean rtl = getLayoutDirection() == LAYOUT_DIRECTION_RTL;
            int x = 0;
            int y = getPaddingTop();
            int rowHeight = 0;
            for (int i = 0; i < getChildCount(); i++) {
                final View child = getChildAt(i);
                final int w = child.getMeasuredWidth();
                final int h = child.getMeasuredHeight();
                if (x > 0 && x + w > available) {
                    x = 0;
                    y += rowHeight + mGap;
                    rowHeight = 0;
                }
                final int left = rtl ? r - l - getPaddingRight() - x - w : getPaddingLeft() + x;
                child.layout(left, y, left + w, y + h);
                x += w + mGap;
                rowHeight = Math.max(rowHeight, h);
            }
        }
    }
}
