package com.music.echo.offline.files;

import com.music.echo.offline.R;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Ten-theme Theme Studio with persistent live application. */
final class ThemeScreenController {
    private final MainActivity activity;
    private FrameLayout[] themeTiles;
    private TextView[] themeStates;
    private boolean themeChanged;
    ThemeScreenController(MainActivity activity) {
        if (activity == null) throw new IllegalArgumentException("activity must not be null");
        this.activity = activity;
    }
    void open() {
        activity.themeScroll.setSaveEnabled(false);
        activity.themeScroll.scrollTo(0, 0);
        themeChanged = false;
        build();
        activity.showOverlay(activity.themeScroll);
    }
    /** Procedural theme crest; no franchise image assets are required. */
    private static GradientDrawable themePoster(int index) {
        int i = ToxiThemeSystem.normalize(index);
        GradientDrawable art = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{ToxiThemeSystem.SURFACES[i], ToxiThemeSystem.ACCENTS[i], ToxiThemeSystem.ACCENT_ENDS[i]});
        art.setCornerRadii(ToxiVisualSystem.profileCornerRadii(18f));
        art.setStroke(Math.max(1, ToxiVisualSystem.dp(1f)), ToxiThemeSystem.CHROME[i]);
        return art;
    }
    private static String themeSigil(int index) {
        String[] sigils = {"航","忍","刃","気","壁","✦","☺","◆","⟡","◉"};
        return sigils[ToxiThemeSystem.normalize(index)];
    }
    private static int themePosterResource(int index) {
        switch (ToxiThemeSystem.normalize(index)) {
            case 0: return R.drawable.theme_poster_onepiece;
            case 1: return R.drawable.theme_poster_naruto;
            case 2: return R.drawable.theme_poster_demon;
            case 3: return R.drawable.theme_poster_dragonball;
            case 4: return R.drawable.theme_poster_aot;
            case 5: return R.drawable.theme_poster_marvel;
            case 6: return R.drawable.theme_poster_oggy;
            case 7: return R.drawable.theme_poster_animal;
            case 8: return R.drawable.theme_poster_transformers;
            case 9: return R.drawable.theme_poster_alien;
            default: return 0;
        }
    }

    /** Crisp glass perimeter with a restrained specular highlight and inset rim. */
    private static android.graphics.drawable.Drawable glassCardBackground() {
        android.graphics.drawable.Drawable material = ToxiVisualSystem.surface(24, true);
        GradientDrawable specular = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0x58FFFFFF, 0x20FFFFFF, 0x06FFFFFF, 0x00FFFFFF});
        specular.setCornerRadii(ToxiVisualSystem.profileCornerRadii(24f));
        specular.setStroke(Math.max(1, ToxiVisualSystem.dp(0.8f)), 0x88FFFFFF);
        GradientDrawable innerRim = new GradientDrawable();
        innerRim.setColor(Color.TRANSPARENT);
        innerRim.setCornerRadii(ToxiVisualSystem.profileCornerRadii(22f));
        innerRim.setStroke(Math.max(1, ToxiVisualSystem.dp(0.55f)), 0x35FFFFFF);
        android.graphics.drawable.LayerDrawable layers = new android.graphics.drawable.LayerDrawable(
                new android.graphics.drawable.Drawable[]{material, specular, innerRim});
        int outerInset = Math.max(1, ToxiVisualSystem.dp(1));
        layers.setLayerInset(1, outerInset, outerInset, outerInset, outerInset);
        int innerInset = Math.max(2, ToxiVisualSystem.dp(3));
        layers.setLayerInset(2, innerInset, innerInset, innerInset, innerInset);
        return layers;
    }

    private void updateSelection(int selectedIndex) {
        if (themeTiles == null || themeStates == null) return;
        for (int i = 0; i < themeTiles.length; i++) {
            boolean active = i == selectedIndex;
            themeStates[i].setText(active ? "✓  SELECTED" : "SELECT WORLD");
            themeStates[i].setTextColor(active ? ToxiVisualSystem.accentForeground() : Color.WHITE);
            themeStates[i].setBackground(active ? ToxiVisualSystem.accentSurface(14) : ToxiVisualSystem.surface(14, false));
            themeTiles[i].setBackground(glassCardBackground());
            themeTiles[i].setSelected(active);
            themeTiles[i].setContentDescription(ToxiVisualSystem.THEME_NAMES[i]
                    + (active ? ". Active theme" : ". Tap to apply theme"));
        }
    }
    void build() {
        activity.themeScroll.setSaveEnabled(false);
        int restoreScrollY = Math.max(0, activity.themeScroll.getScrollY());
        activity.themeScroll.setFocusable(true);
        activity.themeScroll.setFocusableInTouchMode(true);
        activity.themeScroll.removeAllViews();
        LinearLayout panel = new LinearLayout(activity);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setClipChildren(false);
        panel.setClipToPadding(false);
        panel.setFocusable(false);
        panel.setFocusableInTouchMode(false);
        panel.setPadding(ToxiVisualSystem.dp(ToxiThemeEngine.spacing(16)), ToxiVisualSystem.dp(ToxiThemeEngine.spacing(10)), ToxiVisualSystem.dp(ToxiThemeEngine.spacing(16)), ToxiVisualSystem.dp(ToxiThemeEngine.spacing(8)));
        LinearLayout header = new LinearLayout(activity);
        header.setGravity(Gravity.CENTER_VERTICAL);
        ImageView back = ToxiVisualSystem.iconButton(activity, ToxiIcons.BACK, ToxiVisualSystem.TEXT_PRIMARY);
        int backTarget = ToxiVisualSystem.dp(ToxiThemeEngine.touchTarget(48));
        back.setContentDescription("Back");
        back.setScaleType(ImageView.ScaleType.CENTER);
        back.setFocusable(true);
        back.setClickable(true);
        back.setMinimumWidth(backTarget);
        back.setMinimumHeight(backTarget);
        back.setOnClickListener(v -> {
            activity.closeOverlay();
            if (themeChanged) { themeChanged = false; activity.recolor(); }
        });
        LinearLayout.LayoutParams backParams = new LinearLayout.LayoutParams(backTarget, backTarget);
        backParams.gravity = Gravity.CENTER_VERTICAL;
        header.addView(back, backParams);
        TextView title = ToxiVisualSystem.text(activity, "Your worlds", 25, ToxiVisualSystem.TEXT_PRIMARY, true);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(0, -2, 1f);
        titleLp.leftMargin = ToxiVisualSystem.dp(ToxiThemeEngine.spacing(8));
        header.addView(title, titleLp);
        panel.addView(header);
        title.setLetterSpacing(-0.025f);
        TextView subtitle = ToxiVisualSystem.text(activity, "Choose a world. Make it yours.", 13, ToxiVisualSystem.TEXT_SECONDARY, false);
        subtitle.setLineSpacing(ToxiVisualSystem.dp(ToxiThemeEngine.spacing(2)), 1.04f);
        subtitle.setPadding(ToxiVisualSystem.dp(ToxiThemeEngine.spacing(3)), 0, ToxiVisualSystem.dp(ToxiThemeEngine.spacing(3)), ToxiVisualSystem.dp(ToxiThemeEngine.spacing(12)));
        panel.addView(subtitle);
        TextView label = ToxiVisualSystem.text(activity, "THEME COLLECTION  ·  10 WORLDS", 10.5f, ToxiVisualSystem.TEXT_SECONDARY, true);
        label.setLetterSpacing(0.14f);
        label.setPadding(ToxiVisualSystem.dp(ToxiThemeEngine.spacing(3)), 0, 0, ToxiVisualSystem.dp(ToxiThemeEngine.spacing(10)));
        panel.addView(label);
        LinearLayout cards = new LinearLayout(activity);
        cards.setOrientation(LinearLayout.VERTICAL);
        cards.setClipChildren(false);
        cards.setClipToPadding(false);
        cards.setPadding(0, 0, 0, ToxiVisualSystem.dp(ToxiThemeEngine.spacing(8)));
        themeTiles = new FrameLayout[ToxiVisualSystem.THEME_NAMES.length];
        themeStates = new TextView[ToxiVisualSystem.THEME_NAMES.length];
        for (int i = 0; i < ToxiVisualSystem.THEME_NAMES.length; i++) {
            final int themeIndex = i;
            boolean selected = i == ToxiVisualSystem.THEME_INDEX;
            FrameLayout tile = new FrameLayout(activity);
            tile.setClipChildren(true);
            tile.setClipToPadding(true);
            tile.setBackground(glassCardBackground());
            ToxiVisualSystem.clipRound(tile, 24f);
            // Keep poster art in a dedicated responsive lane, separate from the text column.
            int cardWidth = activity.getResources().getDisplayMetrics().widthPixels
                    - ToxiVisualSystem.dp(32 + 32);
            int posterWidth = Math.max(ToxiVisualSystem.dp(96),
                    Math.min(ToxiVisualSystem.dp(136), Math.round(cardWidth * 0.34f)));
            FrameLayout crest = new FrameLayout(activity);
            int posterResource = themePosterResource(i);
            if (posterResource != 0) {
                ImageView poster = new ImageView(activity);
                poster.setImageResource(posterResource);
                poster.setScaleType(ImageView.ScaleType.FIT_CENTER);
                poster.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                crest.addView(poster, new FrameLayout.LayoutParams(-1, -1));
                crest.setContentDescription(ToxiVisualSystem.THEME_NAMES[i] + " character poster");
            } else {
                crest.setBackground(themePoster(i));
                TextView sigil = ToxiVisualSystem.text(activity, themeSigil(i), 42, ToxiThemeSystem.ACCENT_ENDS[i], true);
                sigil.setGravity(Gravity.CENTER);
                crest.addView(sigil, new FrameLayout.LayoutParams(-1, -1));
                crest.setContentDescription(ToxiVisualSystem.THEME_NAMES[i] + " original theme crest");
            }
            crest.setClipToOutline(true);
            ToxiVisualSystem.clipRound(crest, 18f);
            FrameLayout.LayoutParams posterParams = new FrameLayout.LayoutParams(
                    posterWidth, -1, Gravity.END | Gravity.CENTER_VERTICAL);
            posterParams.setMargins(ToxiVisualSystem.dp(8), ToxiVisualSystem.dp(8),
                    ToxiVisualSystem.dp(8), ToxiVisualSystem.dp(8));
            tile.addView(crest, posterParams);
            View wash = new View(activity);
            android.graphics.drawable.GradientDrawable washGradient =
                    new android.graphics.drawable.GradientDrawable(
                            android.graphics.drawable.GradientDrawable.Orientation.LEFT_RIGHT,
                            new int[]{Color.rgb(8, 12, 19), Color.rgb(8, 12, 19),
                                    Color.argb(228, 8, 12, 19), Color.argb(0, 8, 12, 19)});
            washGradient.setCornerRadii(ToxiVisualSystem.profileCornerRadii(24f));
            wash.setBackground(washGradient);
            tile.addView(wash, new FrameLayout.LayoutParams(-1, -1));
            LinearLayout content = new LinearLayout(activity);
            content.setOrientation(LinearLayout.VERTICAL);
            content.setGravity(Gravity.CENTER_VERTICAL);
            int textRightInset = posterWidth + ToxiVisualSystem.dp(8);
            content.setPadding(ToxiVisualSystem.dp(17), ToxiVisualSystem.dp(14),
                    textRightInset, ToxiVisualSystem.dp(14));
            TextView ordinal = ToxiVisualSystem.text(activity, String.format(java.util.Locale.US, "WORLD  %02d", i + 1), 9.5f, ToxiThemeSystem.ACCENT_ENDS[i], true);
            ordinal.setLetterSpacing(0.16f);
            content.addView(ordinal);
            TextView themeName = ToxiVisualSystem.text(activity, ToxiVisualSystem.THEME_NAMES[i], 19, Color.WHITE, true);
            themeName.setMaxLines(2);
            themeName.setEllipsize(android.text.TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(-1, -2);
            nameParams.topMargin = ToxiVisualSystem.dp(5);
            content.addView(themeName, nameParams);
            TextView description = ToxiVisualSystem.text(activity, ToxiVisualSystem.themeDescription(i), 11.5f, Color.argb(220, 238, 243, 248), false);
            description.setMaxLines(2);
            description.setEllipsize(android.text.TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams descParams = new LinearLayout.LayoutParams(-1, -2);
            descParams.topMargin = ToxiVisualSystem.dp(4);
            content.addView(description, descParams);
            TextView state = ToxiVisualSystem.text(activity, selected ? "✓  SELECTED" : "SELECT WORLD",
                    9.5f, selected ? ToxiThemeSystem.ACCENTS[i] : Color.WHITE, true);
            state.setLetterSpacing(0.07f);
            state.setGravity(Gravity.CENTER);
            state.setPadding(ToxiVisualSystem.dp(11), ToxiVisualSystem.dp(8), ToxiVisualSystem.dp(11), ToxiVisualSystem.dp(8));
            state.setBackground(selected ? ToxiVisualSystem.accentSurface(14) : ToxiVisualSystem.surface(14, false));
            LinearLayout.LayoutParams stateParams = new LinearLayout.LayoutParams(-2, -2);
            stateParams.topMargin = ToxiVisualSystem.dp(10);
            content.addView(state, stateParams);
            tile.addView(content, new FrameLayout.LayoutParams(-1, -1));
            themeTiles[i] = tile;
            themeStates[i] = state;
            tile.setContentDescription(ToxiVisualSystem.THEME_NAMES[i] + ". " + ToxiVisualSystem.themeDescription(i)
                    + (selected ? ". Active theme" : ". Tap to apply"));
            tile.setFocusable(false);
            tile.setOnClickListener(v -> {
                ToxiVisualSystem.feedback(v);
                if (themeIndex == ToxiVisualSystem.THEME_INDEX) return;
                ToxiVisualSystem.applyTheme(themeIndex, true);
                themeChanged = true;
                // Refresh the whole app immediately so system Back cannot leave the
                // previous theme's wallpaper and palette visible.
                activity.recolor();
            });
            ToxiVisualSystem.interactive(tile);
            cards.addView(tile, activity.lpm(-1, ToxiVisualSystem.dp(180), 0, 0, 0, 10));
            tile.setAlpha(1f);
            tile.setTranslationY(0f);
        }
        panel.addView(cards, new LinearLayout.LayoutParams(-1, -2));
        activity.themeScroll.setFillViewport(false);
        activity.themeScroll.setClipToPadding(false);
        activity.themeScroll.setDescendantFocusability(android.view.ViewGroup.FOCUS_AFTER_DESCENDANTS);
        activity.themeScroll.addView(panel, new ScrollView.LayoutParams(-1, -2));
        panel.setAlpha(1f);
        activity.themeScroll.post(() -> {
            if (activity.themeScroll.getChildCount() > 0) {
                int range = Math.max(0, activity.themeScroll.getChildAt(0).getHeight()
                        - activity.themeScroll.getHeight() + activity.themeScroll.getPaddingBottom());
                activity.themeScroll.scrollTo(0, Math.min(restoreScrollY, range));
            }
        });
    }
}