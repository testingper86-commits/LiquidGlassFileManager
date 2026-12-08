package com.music.echo.offline.files;

import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.graphics.Typeface;
import android.graphics.Color;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.function.IntConsumer;

/**
 * Prism navigation architecture.
 *
 * Compact displays use a floating bottom dock; expanded displays use a persistent
 * vertical command rail. Both modes share one selection model and callback path.
 */
final class PrismNavigationDock {
    private static final int TAB_COUNT = 4;
    private static final int DOCK_HEIGHT_DP = 64;
    private static final int DOCK_SIDE_INSET_DP = 16;
    private static final int DOCK_BOTTOM_GAP_DP = 6;
    private static final String[] TAB_NAMES = {"Home", "Files", "Tools", "Settings"};
    private final MainActivity activity;
    private final FrameLayout root;
    private final IntConsumer onTabSelected;
    private final FrameLayout surface;
    private final View[] items = new View[TAB_COUNT];
    private LinearLayout tabGroup;
    private final NebulaHomeView.Glyph[] glyphs = new NebulaHomeView.Glyph[TAB_COUNT];
    private final TextView[] labels = new TextView[TAB_COUNT];
    private int selectedTab;
    private boolean built;
    private boolean rail;
    private boolean imeVisible;

    PrismNavigationDock(MainActivity activity, FrameLayout root, IntConsumer onTabSelected) {
        if (activity == null || root == null || onTabSelected == null) {
            throw new IllegalArgumentException("navigation dependencies must not be null");
        }
        this.activity = activity;
        this.root = root;
        this.surface = new FrameLayout(activity);
        this.onTabSelected = onTabSelected;
    }

    void build() {
        if (built) return;
        built = true;
        surface.setBackground(NebulaHomeView.navigationSurface());
        ToxiVisualSystem.clipRound(surface, 22);
        surface.setClipToPadding(false);
        surface.setClipChildren(false);
        surface.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
        applySurfaceRipple();
        surface.setElevation(ToxiVisualSystem.dp(ToxiThemeEngine.spacing(5)));
        // Selection is rendered on the tab itself; no moving overlay can cover labels or taps.
        String[] symbols = {"house", "folder", "grid", "settings"};
        for (int i = 0; i < TAB_COUNT; i++) {
            final int index = i;
            LinearLayout item = new LinearLayout(activity);
            item.setGravity(Gravity.CENTER);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setMinimumWidth(ToxiVisualSystem.dp(ToxiThemeEngine.touchTarget(48)));
            item.setMinimumHeight(ToxiVisualSystem.dp(ToxiThemeEngine.touchTarget(48)));
            item.setPadding(NebulaHomeView.dp(activity, ToxiThemeEngine.spacing(2)), NebulaHomeView.dp(activity, ToxiThemeEngine.spacing(2)),
                    NebulaHomeView.dp(activity, ToxiThemeEngine.spacing(2)), NebulaHomeView.dp(activity, ToxiThemeEngine.spacing(2)));
            glyphs[i] = new NebulaHomeView.Glyph(activity, symbols[i], NebulaHomeView.TEXT);
            glyphs[i].setContentDescription(TAB_NAMES[i]);
            item.addView(glyphs[i], new LinearLayout.LayoutParams(
                    NebulaHomeView.dp(activity, ToxiThemeEngine.spacing(24)), NebulaHomeView.dp(activity, ToxiThemeEngine.spacing(24))));
            labels[i] = new TextView(activity);
            labels[i].setText(TAB_NAMES[i]);
            labels[i].setTextSize(9.5f);
            labels[i].setIncludeFontPadding(false);
            labels[i].setTypeface(Typeface.create(ToxiVisualSystem.fontFamily(), Typeface.BOLD));
            labels[i].setTextColor(ToxiVisualSystem.TEXT_SECONDARY);
            LinearLayout.LayoutParams label = new LinearLayout.LayoutParams(-2, -2);
            label.topMargin = NebulaHomeView.dp(activity, ToxiThemeEngine.spacing(5));
            item.addView(labels[i], label);
            item.setContentDescription(TAB_NAMES[i]);
            item.setFocusable(true);
            item.setOnClickListener(v -> {
                ToxiVisualSystem.feedback(v);
                if (!ToxiVisualSystem.booleanPreference("reduce_motion", false)) {
                    v.animate().cancel();
                    float pressScale = 1f - (0.035f * ToxiThemeEngine.profile().motionScale);
                    v.setScaleX(pressScale);
                    v.setScaleY(pressScale);
                    v.animate().scaleX(1f).scaleY(1f).setDuration(ToxiThemeEngine.motionDuration(165L))
                            .setInterpolator(new android.view.animation.OvershootInterpolator(1.25f)).start();
                }
                onTabSelected.accept(index);
            });
            ToxiVisualSystem.interactive(item);
            items[i] = item;
        }
        rebuildGeometry();
        root.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            boolean expanded = activity.getResources().getConfiguration().screenWidthDp >= 700;
            if (expanded != rail) rebuildGeometry();
        });
        moveHighlight(selectedTab);
    }

    private void rebuildGeometry() {
        if (!built && surface.getParent() != null) return;
        rail = activity.getResources().getConfiguration().screenWidthDp >= 700;
        // Removing tabGroup from surface does not detach its children. Explicitly detach
        // each tab from its previous parent before adding it to the replacement group.
        // Otherwise a configuration/size change reuses a View that still belongs to the
        // old LinearLayout and Android throws "The specified child already has a parent".
        surface.removeAllViews();
        for (View item : items) {
            if (item == null) continue;
            ViewGroup previousParent = (ViewGroup) item.getParent();
            if (previousParent != null) previousParent.removeView(item);
        }
        surface.setBackground(NebulaHomeView.navigationSurface());
        tabGroup = new LinearLayout(activity);
        tabGroup.setOrientation(rail ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
        tabGroup.setGravity(Gravity.CENTER);
        tabGroup.setBaselineAligned(false);
        int inset = ToxiVisualSystem.dp(ToxiThemeEngine.spacing(6));
        surface.setPadding(inset, inset, inset, inset);
        for (View item : items) {
            if (item == null) continue;
            LinearLayout.LayoutParams lp = rail
                    ? new LinearLayout.LayoutParams(-1, 0, 1f)
                    : new LinearLayout.LayoutParams(0, -1, 1f);
            tabGroup.addView(item, lp);
        }
        surface.addView(tabGroup, new FrameLayout.LayoutParams(-1, -1));
        FrameLayout.LayoutParams params;
        if (rail) {
            params = new FrameLayout.LayoutParams(NebulaHomeView.dp(activity, ToxiThemeEngine.spacing(76)),
                    NebulaHomeView.dp(activity, ToxiThemeEngine.spacing(316)), Gravity.START | Gravity.CENTER_VERTICAL);
            params.setMargins(NebulaHomeView.dp(activity, ToxiThemeEngine.spacing(12)), 0, 0, 0);
        } else {
            params = new FrameLayout.LayoutParams(-1, NebulaHomeView.dp(activity, ToxiThemeEngine.spacing(DOCK_HEIGHT_DP)), Gravity.BOTTOM);
            int sideInset = NebulaHomeView.dp(activity, ToxiThemeEngine.spacing(DOCK_SIDE_INSET_DP));
            params.setMargins(sideInset, 0, sideInset, dockBottomMargin());
        }
        if (surface.getParent() == root) root.removeView(surface);
        root.addView(surface, params);
        surface.requestLayout();
        applySelectionColors();
        if (imeVisible) setImeVisible(true);
    }


    FrameLayout view() { return surface; }

    void setVisible(boolean visible) { surface.setVisibility(visible ? View.VISIBLE : View.GONE); }

    void setImeVisible(boolean visible) {
        imeVisible = visible;
        if (rail) return;
        surface.animate().cancel();
        boolean reduceMotion = ToxiVisualSystem.booleanPreference("reduce_motion", false);
        float hiddenOffset = surface.getHeight() + NebulaHomeView.dp(activity, ToxiThemeEngine.spacing(24));
        surface.setImportantForAccessibility(visible ? View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
                : View.IMPORTANT_FOR_ACCESSIBILITY_YES);
        if (reduceMotion) {
            surface.setTranslationY(visible ? hiddenOffset : 0f);
            surface.setAlpha(visible ? 0f : 1f);
        } else {
            surface.animate().translationY(visible ? hiddenOffset : 0f).alpha(visible ? 0f : 1f)
                    .setDuration(ToxiThemeEngine.motionDuration(180L))
                    .setInterpolator(new DecelerateInterpolator(1.5f))
                    .withEndAction(() -> {
                        if (!imeVisible && surface.getVisibility() == View.VISIBLE) {
                            surface.setTranslationY(0f);
                            surface.setAlpha(1f);
                        }
                    }).start();
        }
    }

    private int dockBottomMargin() {
        return Math.max(ToxiVisualSystem.BOTTOM_INSET, NebulaHomeView.dp(activity, 6))
                + NebulaHomeView.dp(activity, ToxiThemeEngine.spacing(DOCK_BOTTOM_GAP_DP));
    }

    /** Reserve the dock footprint in the parent viewport, not inside each child scroll view. */
    static int contentBottomInset(MainActivity activity) {
        int dockHeight = NebulaHomeView.dp(activity, ToxiThemeEngine.spacing(DOCK_HEIGHT_DP));
        int dockMargin = Math.max(ToxiVisualSystem.BOTTOM_INSET, NebulaHomeView.dp(activity, 6))
                + NebulaHomeView.dp(activity, ToxiThemeEngine.spacing(DOCK_BOTTOM_GAP_DP));
        return dockHeight + dockMargin + NebulaHomeView.dp(activity, 12);
    }

    /** Reserve the expanded navigation rail on wide displays. */
    static int contentStartInset(MainActivity activity) {
        if (activity.getResources().getConfiguration().screenWidthDp < 700) return 0;
        return NebulaHomeView.dp(activity, ToxiThemeEngine.spacing(100));
    }

    void applyBottomInset() {
        if (rail || surface.getParent() != root || surface.getLayoutParams() == null) return;
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) surface.getLayoutParams();
        params.bottomMargin = dockBottomMargin();
        surface.setLayoutParams(params);
        surface.requestLayout();
    }

    void moveHighlight(int index) {
        selectedTab = Math.max(0, Math.min(TAB_COUNT - 1, index));
        if (built) applySelectionColors();
    }

    private void applySurfaceRipple() {
        int accent = ToxiVisualSystem.ACCENT;
        surface.setForeground(new android.graphics.drawable.RippleDrawable(
                android.content.res.ColorStateList.valueOf(Color.argb(30, Color.red(accent),
                        Color.green(accent), Color.blue(accent))), null, null));
    }

    private void applySelectionColors() {
        for (int i = 0; i < TAB_COUNT; i++) {
            if (labels[i] == null || glyphs[i] == null) continue;
            int color = i == selectedTab ? ToxiVisualSystem.signalTextColor() : ToxiVisualSystem.TEXT_SECONDARY;
            labels[i].setTextColor(color);
            glyphs[i].setTint(color);
            items[i].setSelected(i == selectedTab);
            items[i].setActivated(i == selectedTab);
            items[i].setBackground(i == selectedTab ? NebulaHomeView.navigationHighlight()
                    : NebulaHomeView.navigationItemSurface());
            items[i].setContentDescription(TAB_NAMES[i] + (i == selectedTab ? ", selected" : ""));
        }
    }

    void recolor(int selectedIndex) {
        surface.setBackground(NebulaHomeView.navigationSurface());
        applySurfaceRipple();
        moveHighlight(selectedIndex);
    }
}
