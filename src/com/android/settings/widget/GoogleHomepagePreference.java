/*
 * Copyright (C) 2026 The RisingOS_Revived Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.settings.widget;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;

import androidx.preference.PreferenceViewHolder;

import com.android.settings.R;

/**
 * Entry of the Google settings in the Rising Style.
 *
 * The Google app keeps sending the name and the photo of the account to this entry, and its own
 * position. They are ignored here, so it always looks like the other rows and stays the last one.
 */
public class GoogleHomepagePreference extends HomepagePreference {

    // Not close to Integer.MAX_VALUE: preferences are sorted by subtracting their orders, which
    // would overflow with the negative ones of the list
    private static final int LAST = 1000000;

    public GoogleHomepagePreference(Context context) {
        super(context);
        super.setTitle(context.getString(R.string.home_google_title));
        super.setSummary(context.getString(R.string.home_google_summary));
        super.setIcon(context.getDrawable(R.drawable.ic_homepage_google_services));
        super.setOrder(LAST);
    }

    @Override
    public void setTitle(CharSequence title) {
        // Fixed
    }

    @Override
    public void setSummary(CharSequence summary) {
        // Fixed
    }

    @Override
    public void setIcon(Drawable icon) {
        // Fixed
    }

    @Override
    public void setOrder(int order) {
        // Fixed
    }

    @Override
    public void onBindViewHolder(PreferenceViewHolder holder) {
        super.onBindViewHolder(holder);
        // HomepagePreference hides the summary of most entries
        final View summary = holder.findViewById(android.R.id.summary);
        if (summary != null) {
            summary.getLayoutParams().width = ViewGroup.LayoutParams.WRAP_CONTENT;
            summary.getLayoutParams().height = ViewGroup.LayoutParams.WRAP_CONTENT;
            summary.setVisibility(View.VISIBLE);
            summary.requestLayout();
        }
    }
}
