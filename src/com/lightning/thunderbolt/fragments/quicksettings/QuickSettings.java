/*
 * SPDX-FileCopyrightText: Evolution X
 * SPDX-License-Identifier: Apache-2.0
 */

package com.lightning.thunderbolt.fragments.quicksettings;

import android.content.Context;
import android.os.Bundle;

import androidx.preference.Preference;
import androidx.preference.Preference.OnPreferenceChangeListener;
import androidx.preference.PreferenceCategory;

import com.android.internal.logging.nano.MetricsProto.MetricsEvent;

import com.android.settings.R;
import com.android.settings.search.BaseSearchIndexProvider;
import com.android.settings.SettingsPreferenceFragment;
import com.android.settingslib.search.SearchIndexable;

import java.util.List;


import com.lightning.thunderbolt.utils.DeviceUtils;
import com.lightning.thunderbolt.utils.SystemUtils;

@SearchIndexable
public class QuickSettings extends SettingsPreferenceFragment implements
        Preference.OnPreferenceChangeListener {

    private static final String TAG = "QuickSettings";

    private static final String KEY_BRIGHTNESS_CATEGORY = "quick_settings_brightness_category";
    private static final String KEY_BRIGHTNESS_SLIDER_HAPTIC = "qs_brightness_slider_haptic";
    private static final String KEY_COMPACT_MEDIA_PLAYER_ENABLED = "qs_compact_media_player_mode";
    private static final String KEY_MEDIA_WAVEFORM_SEEKBAR = "media_waveform_seekbar";
    private static final String KEY_SHOW_AUTO_BRIGHTNESS = "qs_show_auto_brightness";

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        addPreferencesFromResource(R.xml.lightning_settings_quick_settings);

        final Context context = getContext();
        final PreferenceCategory brightness = findPreference(KEY_BRIGHTNESS_CATEGORY);
        if (!DeviceUtils.hasVibrator(context)) {
            brightness.removePreference(findPreference(KEY_BRIGHTNESS_SLIDER_HAPTIC));
        }
        if (!context.getResources().getBoolean(
                com.android.internal.R.bool.config_automatic_brightness_available)) {
            brightness.removePreference(findPreference(KEY_SHOW_AUTO_BRIGHTNESS));
        }
        for (String key : new String[] {KEY_BRIGHTNESS_SLIDER_HAPTIC,
                KEY_COMPACT_MEDIA_PLAYER_ENABLED, KEY_MEDIA_WAVEFORM_SEEKBAR}) {
            final Preference preference = findPreference(key);
            if (preference != null) {
                preference.setOnPreferenceChangeListener(this);
            }
        }
    }

    @Override
    public boolean onPreferenceChange(Preference preference, Object newValue) {
        SystemUtils.showSystemUiRestartDialog(getActivity());
        return true;
    }

    @Override
    public int getMetricsCategory() {
        return MetricsEvent.LIGHTNING;
    }

    public static final BaseSearchIndexProvider SEARCH_INDEX_DATA_PROVIDER = new BaseSearchIndexProvider(
            R.xml.lightning_settings_quick_settings) {

        @Override
        public List<String> getNonIndexableKeys(Context context) {
            List<String> keys = super.getNonIndexableKeys(context);

            if (!context.getResources().getBoolean(
                    com.android.internal.R.bool.config_automatic_brightness_available)) {
                keys.add(KEY_SHOW_AUTO_BRIGHTNESS);
            }

            if (!DeviceUtils.hasVibrator(context)) {
                keys.add(KEY_BRIGHTNESS_SLIDER_HAPTIC);
            }

            return keys;
        }
    };
}
