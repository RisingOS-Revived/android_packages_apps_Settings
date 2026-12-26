/*
 * Copyright (C) 2026 The RisingOS_Revived Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.android.settings.core;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.RecyclerView;

import com.android.settings.R;
import com.android.settingslib.Utils;

import eightbitlab.com.blurview.BlurTarget;
import eightbitlab.com.blurview.BlurView;

final class SubpagePillHeader {
    private final Activity mActivity;
    private final TextView mTitle;

    SubpagePillHeader(Activity activity) {
        mActivity = activity;
        final CoordinatorLayout root = activity.findViewById(R.id.content_parent);
        final View frame = activity.findViewById(R.id.content_frame);
        final View appBar = activity.findViewById(R.id.app_bar);
        final int background =
                Utils.getColorAttrDefaultColor(activity, android.R.attr.colorBackground);
        final int foreground =
                Utils.getColorAttrDefaultColor(activity, android.R.attr.textColorPrimary);

        final BlurTarget target = new BlurTarget(activity);
        root.removeView(frame);
        target.addView(frame, new ViewGroup.LayoutParams(-1, -1));
        root.addView(target, 0, new CoordinatorLayout.LayoutParams(-1, -1));

        final View fade = new View(activity);
        fade.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[] {background, background & 0x00ffffff}));
        root.addView(fade, new CoordinatorLayout.LayoutParams(-1, dp(80)));

        appBar.setBackgroundColor(Color.TRANSPARENT);
        appBar.bringToFront();
        appBar.getViewTreeObserver().addOnPreDrawListener(() -> {
            clearOldTitle(appBar);
            return true;
        });

        final BlurView pill = new BlurView(activity);
        final LinearLayout row = new LinearLayout(activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(4), 0, dp(20), 0);

        final ImageButton back = new ImageButton(activity);
        back.setImageResource(com.android.settingslib.collapsingtoolbar.R.drawable
                .settingslib_expressive_icon_back);
        back.setBackgroundColor(Color.TRANSPARENT);
        back.setContentDescription(activity.getString(
                com.android.internal.R.string.action_bar_up_description));
        back.setOnClickListener(v -> activity.onNavigateUp());
        row.addView(back, new LinearLayout.LayoutParams(dp(48), dp(48)));

        mTitle = new TextView(activity);
        mTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        mTitle.setTextColor(foreground);
        mTitle.setSingleLine(true);
        mTitle.setEllipsize(TextUtils.TruncateAt.END);
        mTitle.setAccessibilityHeading(true);
        row.addView(mTitle);
        pill.addView(row, new ViewGroup.LayoutParams(-2, dp(52)));

        final GradientDrawable shape = new GradientDrawable();
        shape.setCornerRadius(dp(26));
        shape.setColor(Color.TRANSPARENT);
        pill.setBackground(shape);
        pill.setOutlineProvider(ViewOutlineProvider.BACKGROUND);
        pill.setClipToOutline(true);
        pill.setTranslationZ(dp(8));

        final CoordinatorLayout.LayoutParams params = new CoordinatorLayout.LayoutParams(-2, -2);
        params.setMargins(dp(12), dp(8), dp(104), 0);
        params.setMarginStart(dp(12));
        params.setMarginEnd(dp(104));
        root.addView(pill, params);

        target.post(() -> {
            pill.setupWith(target)
                    .setFrameClearDrawable(activity.getWindow().getDecorView().getBackground())
                    .setBlurRadius(12f);
            pill.setOverlayColor(activity.getColor(R.color.search_bar_blur_overlay));
            if (activity.getActionBar() != null) {
                activity.getActionBar().setDisplayHomeAsUpEnabled(false);
                activity.getActionBar().setDisplayShowTitleEnabled(false);
            }
        });

        root.getViewTreeObserver().addOnGlobalLayoutListener(() -> inset((ViewGroup) frame));
        setTitle(activity.getTitle());
    }

    void setTitle(CharSequence title) {
        mTitle.setText(title);
    }

    private void inset(ViewGroup frame) {
        final int space = dp(68);
        final ViewGroup list = findScroller(frame, frame.getHeight() / 2);
        if (list == null) {
            return;
        }
        int top = 0;
        for (View v = list; v != frame; v = (View) v.getParent()) {
            top += v.getTop();
        }
        final boolean fixedContentAbove = top > frame.getPaddingTop();
        final int framePadding = fixedContentAbove ? space : 0;
        if (frame.getPaddingTop() != framePadding) {
            frame.setPadding(0, framePadding, 0, 0);
        }
        if (!fixedContentAbove && list.getPaddingTop() < space) {
            list.setClipToPadding(false);
            list.setPadding(list.getPaddingLeft(), space,
                    list.getPaddingRight(), list.getPaddingBottom());
            if (list instanceof RecyclerView) {
                ((RecyclerView) list).scrollToPosition(0);
            }
        }
    }

    private static void clearOldTitle(android.view.View view) {
        if (view instanceof com.google.android.material.appbar.CollapsingToolbarLayout) {
            final com.google.android.material.appbar.CollapsingToolbarLayout layout =
                    (com.google.android.material.appbar.CollapsingToolbarLayout) view;
            if (layout.isTitleEnabled()) {
                layout.setTitleEnabled(false);
            }
        }
        if (view instanceof android.widget.Toolbar) {
            final android.widget.Toolbar bar = (android.widget.Toolbar) view;
            if (!android.text.TextUtils.isEmpty(bar.getTitle())) {
                bar.setTitle(null);
            }
        } else if (view instanceof androidx.appcompat.widget.Toolbar) {
            final androidx.appcompat.widget.Toolbar bar = (androidx.appcompat.widget.Toolbar) view;
            if (!android.text.TextUtils.isEmpty(bar.getTitle())) {
                bar.setTitle(null);
            }
        } else if (view instanceof android.view.ViewGroup) {
            final android.view.ViewGroup group = (android.view.ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                clearOldTitle(group.getChildAt(i));
            }
        }
    }

    private static ViewGroup findScroller(ViewGroup parent, int minHeight) {
        for (int i = 0; i < parent.getChildCount(); i++) {
            final View child = parent.getChildAt(i);
            if (child.getVisibility() != View.VISIBLE || !(child instanceof ViewGroup)) {
                continue;
            }
            if ((child instanceof RecyclerView || child instanceof ScrollView
                    || child instanceof NestedScrollView) && child.getHeight() > minHeight) {
                return (ViewGroup) child;
            }
            final ViewGroup found = findScroller((ViewGroup) child, minHeight);
            if (found != null) {
                return found;
            }
        }
        return null;
    }

    private int dp(int value) {
        return Math.round(value * mActivity.getResources().getDisplayMetrics().density);
    }
}
