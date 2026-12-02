/*
 * SPDX-FileCopyrightText: 2026 LightningOS
 * SPDX-License-Identifier: Apache-2.0
 */

package com.lightning.thunderbolt;

import com.android.settings.R;
import com.android.settings.widget.LightningPages;
import com.android.settings.widget.LightningPalette;

public final class ThunderboltPages {

    static final String HOME = "tb_home";
    static final String COLOURS = "tb_colours";
    static final String THEMES = "tb_themes";
    static final String LOCK = "tb_lock";
    static final String STATUS_BAR = "tb_statusbar";
    static final String NOTIFICATIONS = "tb_notifications";
    static final String QUICK_SETTINGS = "tb_qs";
    static final String POWER = "tb_power";
    static final String MISC = "tb_misc";
    static final String SPOOFING = "tb_spoofing";

    static final String PACKAGE = "com.lightning.thunderbolt.";
    static final String FRAGMENT_COLOURS = PACKAGE + "fragments.themes.ColorsSettingsFragment";
    static final String FRAGMENT_THEMES = PACKAGE + "fragments.themes.Themes";
    static final String FRAGMENT_LOCK = PACKAGE + "fragments.lockscreen.LockScreen";
    static final String FRAGMENT_STATUS_BAR = PACKAGE + "fragments.statusbar.StatusBar";
    static final String FRAGMENT_NOTIFICATIONS =
            PACKAGE + "fragments.notifications.Notifications";
    static final String FRAGMENT_QUICK_SETTINGS =
            PACKAGE + "fragments.quicksettings.QuickSettings";

    private ThunderboltPages() {}

    public static void registerAll() {
        final ThunderboltBlocks blocks = new ThunderboltBlocks();
        register(HOME, PACKAGE + "ThunderboltSettings", LightningPalette.THUNDER,
                R.drawable.lt_shape_sunny, R.drawable.ic_lt_bolt, R.string.tb_home_title,
                R.string.tb_home_sub, R.string.tb_kicker_home, blocks);
        register(COLOURS, FRAGMENT_COLOURS, LightningPalette.WALLPAPER,
                R.drawable.lt_shape_cookie, R.drawable.ic_lt_palette, R.string.tb_colours_title,
                R.string.tb_colours_sub, R.string.tb_kicker, blocks);
        register(THEMES, FRAGMENT_THEMES, LightningPalette.APPS, R.drawable.lt_shape_clover,
                R.drawable.ic_tb_format_paint, R.string.tb_themes_title, R.string.tb_themes_sub,
                R.string.tb_kicker, blocks);
        register(LOCK, FRAGMENT_LOCK, LightningPalette.MODES, R.drawable.lt_shape_sunny,
                R.drawable.ic_lt_lock, R.string.tb_lock_title, R.string.tb_lock_sub,
                R.string.tb_kicker, blocks);
        register(STATUS_BAR, FRAGMENT_STATUS_BAR, LightningPalette.NETWORK,
                R.drawable.lt_shape_pill, R.drawable.ic_tb_top_panel_open,
                R.string.tb_statusbar_title, R.string.tb_statusbar_sub, R.string.tb_kicker,
                blocks);
        register(NOTIFICATIONS, FRAGMENT_NOTIFICATIONS, LightningPalette.NOTIFICATIONS,
                R.drawable.lt_shape_squircle, R.drawable.ic_lt_notifications,
                R.string.tb_notifications_title, R.string.tb_notifications_sub,
                R.string.tb_kicker, blocks);
        register(QUICK_SETTINGS, FRAGMENT_QUICK_SETTINGS, LightningPalette.DEVICES,
                R.drawable.lt_shape_cookie, R.drawable.ic_tb_toggle_on, R.string.tb_qs_title,
                R.string.tb_qs_sub, R.string.tb_kicker, blocks);
        register(POWER, PACKAGE + "fragments.powermenu.PowerMenu", LightningPalette.SOUND,
                R.drawable.lt_shape_gem, R.drawable.ic_tb_power_settings_new,
                R.string.tb_power_title, R.string.tb_power_sub, R.string.tb_kicker, blocks);
        register(MISC, PACKAGE + "fragments.miscellaneous.Miscellaneous",
                LightningPalette.SYSTEM, R.drawable.lt_shape_gem, R.drawable.ic_lt_widgets,
                R.string.tb_misc_title, R.string.tb_misc_sub, R.string.tb_kicker, blocks);
        register(SPOOFING, PACKAGE + "fragments.miscellaneous.Spoofing",
                LightningPalette.SECURITY, R.drawable.lt_shape_squircle, R.drawable.ic_tb_masks,
                R.string.tb_spoofing_title, R.string.tb_spoofing_sub, R.string.tb_kicker, blocks);
    }

    private static void register(String id, String fragment, LightningPalette.Tone tone,
            int shape, int icon, int title, int summary, int kicker,
            LightningPages.Extension extension) {
        LightningPages.register(fragment, new LightningPages.Page(id, tone, shape, icon, title,
                summary, kicker, extension));
    }
}
