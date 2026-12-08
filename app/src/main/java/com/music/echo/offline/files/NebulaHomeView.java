package com.music.echo.offline.files;

import com.music.echo.offline.R;

import android.animation.ValueAnimator;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.PixelFormat;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.os.StatFs;
import android.util.LruCache;
import android.view.Gravity;
import android.view.animation.DecelerateInterpolator;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import androidx.appcompat.widget.AppCompatImageView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import java.io.File;

/** Independent NEBULA OS home and tools presentation. All actions delegate to existing app modules. */
final class NebulaHomeView {
    static int BACKGROUND = ToxiVisualSystem.CANVAS;
    static int PANEL = ToxiVisualSystem.SURFACE_COLOR;
    static int PANEL_ALT = ToxiVisualSystem.RAISED_SURFACE;
    static int BORDER = ToxiVisualSystem.EDGE_STROKE;
    static int LIME = ToxiVisualSystem.ACCENT;
    static int ICE = ToxiThemeSystem.ACCENT_ENDS[0];
    static int VIOLET = ToxiIcons.mix(ToxiVisualSystem.ACCENT, ToxiVisualSystem.TEXT_PRIMARY, 0.28f);
    static int TEXT = ToxiVisualSystem.TEXT_PRIMARY;
    static int MUTED = ToxiVisualSystem.TEXT_SECONDARY;
    private static final int[] ACCENTS = new int[7];
    private static final int CATEGORY_ARTWORK_CACHE_BYTES = (int) Math.min(
            Integer.MAX_VALUE, Math.max(4L * 1024L * 1024L,
                    Runtime.getRuntime().maxMemory() / 12L));
    private static final LruCache<Integer, Bitmap> CATEGORY_ARTWORK_CACHE =
            new LruCache<Integer, Bitmap>(CATEGORY_ARTWORK_CACHE_BYTES) {
                @Override protected int sizeOf(Integer key, Bitmap bitmap) {
                    return bitmap == null ? 0 : bitmap.getByteCount();
                }
            };

    private static void syncPalette() {
        BACKGROUND = ToxiVisualSystem.CANVAS;
        PANEL = ToxiVisualSystem.SURFACE_COLOR;
        PANEL_ALT = ToxiVisualSystem.RAISED_SURFACE;
        BORDER = ToxiVisualSystem.EDGE_STROKE;
        LIME = ToxiVisualSystem.ACCENT;
        ICE = ToxiThemeSystem.ACCENT_ENDS[ToxiVisualSystem.THEME_INDEX];
        VIOLET = ToxiIcons.mix(ToxiVisualSystem.ACCENT, ToxiVisualSystem.TEXT_PRIMARY, 0.28f);
        TEXT = ToxiVisualSystem.TEXT_PRIMARY;
        MUTED = ToxiVisualSystem.TEXT_SECONDARY;
        int theme = ToxiThemeSystem.normalize(ToxiVisualSystem.THEME_INDEX);
        int primary = ToxiThemeSystem.ACCENTS[theme];
        int secondary = ToxiThemeSystem.ACCENT_ENDS[theme];
        int chrome = ToxiThemeSystem.CHROME[theme];
        int edge = ToxiThemeSystem.EDGES[theme];
        int[] accents = {primary, secondary, chrome, edge, ToxiThemeSystem.MUTED[theme],
                ToxiThemeSystem.SOFT_ACCENTS[theme], ToxiIcons.mix(primary, secondary, 0.5f)};
        System.arraycopy(accents, 0, ACCENTS, 0, ACCENTS.length);
    }

    private NebulaHomeView() { }

    static Drawable wallpaper(MainActivity a) {
        syncPalette();
        return new ThemeWallpaperDrawable(a);
    }

    /** Screen-height tiers only compress spacing; theme identity never changes layout metrics. */
    static int homeCompactTier(int screenHeightDp) {
        return HomeLayoutMetrics.homeCompactTier(screenHeightDp);
    }

    static int homeOuterVerticalPaddingDp(int screenHeightDp) {
        return HomeLayoutMetrics.homeOuterVerticalPaddingDp(screenHeightDp);
    }

    static int homeHeaderVerticalPaddingDp(int screenHeightDp) {
        return HomeLayoutMetrics.homeHeaderVerticalPaddingDp(screenHeightDp);
    }

    static int homeHeaderBottomGapDp(int screenHeightDp) {
        return HomeLayoutMetrics.homeHeaderBottomGapDp(screenHeightDp);
    }

    static int homeCategoryCardHeightDp(int screenHeightDp) {
        return HomeLayoutMetrics.homeCategoryCardHeightDp(screenHeightDp);
    }

    static int homeCategoryContentPaddingDp(int screenHeightDp) {
        return HomeLayoutMetrics.homeCategoryContentPaddingDp(screenHeightDp);
    }

    static int homeCategoryIconSizeDp(int screenHeightDp) {
        return HomeLayoutMetrics.homeCategoryIconSizeDp(screenHeightDp);
    }

    static int homeGridRowGapDp(int screenHeightDp) {
        return HomeLayoutMetrics.homeGridRowGapDp(screenHeightDp);
    }

    static int homeStoragePaddingDp(int screenHeightDp) {
        return HomeLayoutMetrics.homeStoragePaddingDp(screenHeightDp);
    }

    static int homeStorageProgressTopGapDp(int screenHeightDp) {
        return HomeLayoutMetrics.homeStorageProgressTopGapDp(screenHeightDp);
    }

    static int homeStorageProgressBottomGapDp(int screenHeightDp) {
        return HomeLayoutMetrics.homeStorageProgressBottomGapDp(screenHeightDp);
    }

    static int homeOtherCardHeightDp(int screenHeightDp) {
        return HomeLayoutMetrics.homeOtherCardHeightDp(screenHeightDp);
    }

    static void buildHome(MainActivity a, LinearLayout host) {
        syncPalette();
        host.removeAllViews();
        // Preserve the user's position when indexing, storage updates or theme changes
        // rebuild this shared layout. A theme must never reset or shift Home geometry.
        final int previousScrollY = a.homeScroll.getScrollY();
        a.homeScroll.setFillViewport(true);
        a.homeScroll.setVerticalScrollBarEnabled(false);
        a.homeScroll.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        a.homeScroll.setClipToPadding(false);
        a.homeScroll.setClipChildren(false);
        a.homeScroll.setNestedScrollingEnabled(false);
        a.homeScrollFooter = null;
        host.setOrientation(LinearLayout.VERTICAL);
        // One canonical layout grid is shared by all ten themes. Theme artwork and
        // accent colors may change; spacing, typography and card geometry never do.
        // MainActivity owns system-bar and dock scroll insets independently of this content.
        host.setPadding(dp(a, 16), dp(a, homeOuterVerticalPaddingDp(a.getResources().getConfiguration().screenHeightDp)),
                dp(a, 16), dp(a, homeOuterVerticalPaddingDp(a.getResources().getConfiguration().screenHeightDp)));
        a.homeScroll.setBackgroundColor(Color.TRANSPARENT);
        host.setBackgroundColor(Color.TRANSPARENT);
        LinearLayout mast = new LinearLayout(a);
        mast.setGravity(Gravity.CENTER_VERTICAL);
        mast.setPadding(dp(a, 14), dp(a, homeHeaderVerticalPaddingDp(a.getResources().getConfiguration().screenHeightDp)),
                dp(a, 14), dp(a, homeHeaderVerticalPaddingDp(a.getResources().getConfiguration().screenHeightDp)));
        int headerBase = PANEL_ALT;
        GradientDrawable headerGlass = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{
                        Color.argb(ToxiVisualSystem.LIGHT_MODE ? 224 : 174,
                                Color.red(headerBase), Color.green(headerBase), Color.blue(headerBase)),
                        Color.argb(ToxiVisualSystem.LIGHT_MODE ? 202 : 142,
                                Color.red(PANEL), Color.green(PANEL), Color.blue(PANEL))
                });
        headerGlass.setCornerRadii(ToxiVisualSystem.profileCornerRadii(20f));
        headerGlass.setStroke(Math.max(1, ToxiVisualSystem.dp(1f)), BORDER);
        mast.setBackground(headerGlass);
        LinearLayout identity = new LinearLayout(a);
        identity.setOrientation(LinearLayout.VERTICAL);
        TextView word = text(a, "TOXIFILES", 22, TEXT, true);
        word.setLetterSpacing(0.16f);
        identity.addView(word);
        mast.addView(identity, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView live = text(a, "●  LOCAL", 9, LIME, true);
        live.setLetterSpacing(0.08f);
        live.setBackground(background(PANEL_ALT, BORDER, 18));
        live.setPadding(dp(a, 12), dp(a, 9), dp(a, 12), dp(a, 9));
        mast.addView(live);
        host.addView(mast, margins(a, -1, -2, 0, 0, 0,
                homeHeaderBottomGapDp(a.getResources().getConfiguration().screenHeightDp)));

        if (!a.hasAccess()) {
            LinearLayout access = panel(a, 22);
            access.addView(text(a, "Connect your device storage", 17, TEXT, true));
            access.addView(text(a, "Grant access to browse your files and folders.", 12, MUTED, false), margins(a, -1, -2, 0, 8, 0, 15));
            TextView grant = actionText(a, "AUTHORIZE STORAGE  ↗", LIME);
            grant.setGravity(Gravity.CENTER);
            grant.setBackground(background(PANEL_ALT, BORDER, 15));
            grant.setPadding(0, dp(a, 14), 0, dp(a, 14));
            grant.setOnClickListener(v -> a.showStorageAccess());
            ToxiVisualSystem.interactive(grant);
            access.addView(grant, new LinearLayout.LayoutParams(-1, -2));
            host.addView(access);
            a.applyInsets();
            a.homeScroll.post(() -> a.homeScroll.scrollTo(0, previousScrollY));
            return;
        }

        addStorage(a, host);
        LinearLayout section = new LinearLayout(a);
        section.setGravity(Gravity.CENTER_VERTICAL);
        TextView sectionTitle = text(a, "EXPLORE YOUR CONTENT", 10, TEXT, true);
        sectionTitle.setLetterSpacing(0.14f);
        section.addView(sectionTitle, new LinearLayout.LayoutParams(0, -2, 1f));
        section.addView(text(a, "05 CHANNELS", 8.5f, MUTED, true));
        host.addView(section, margins(a, -1, -2, 0, 2, 0, 10));

        String[] names = {"Images", "Videos", "Audio", "Documents"};
        String[] details = {"Visual library", "Motion library", "Sound library", "File library"};
        String[] glyphs = {"images", "clapperboard", "audio-lines", "files"};
        int themeAccent = ToxiThemeSystem.ACCENTS[ToxiThemeSystem.normalize(ToxiVisualSystem.THEME_INDEX)];
        int[] accents = {themeAccent, themeAccent, themeAccent, themeAccent};
        int[] cardArtworks = themeCategoryArtworks(ToxiVisualSystem.THEME_INDEX);
        int columns = gridColumns(a);
        int rowCount = (names.length + columns - 1) / columns;
        for (int row = 0; row < rowCount; row++) {
            LinearLayout gridRow = new LinearLayout(a);
            gridRow.setOrientation(LinearLayout.HORIZONTAL);
            int rowItems = Math.min(columns, names.length - row * columns);
            for (int col = 0; col < rowItems; col++) {
                final int index = row * columns + col;
                LinearLayout item = categoryCard(a, names[index], details[index], glyphs[index], accents[index], cardArtworks[index], index);
                item.setContentDescription(names[index] + ". " + details[index] + ". Open category.");
                item.setFocusable(true);
                item.setOnClickListener(v -> {
                    ToxiVisualSystem.feedback(v);
                    a.openCategory(index);
                });
                ToxiVisualSystem.interactive(item);
                // Convert the canonical 112dp card height exactly once. The previous
                // implementation converted an already-pixel value a second time, making
                // cards several times taller than their row on high-density phones.
                int categoryCardHeight = dp(a, homeCategoryCardHeightDp(a.getResources().getConfiguration().screenHeightDp));
                LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                        rowItems == 1 ? -1 : 0, categoryCardHeight, rowItems == 1 ? 0f : 1f);
                if (rowItems > 1) {
                    if (col == 0) cardLp.rightMargin = dp(a, 6);
                    else if (col == rowItems - 1) cardLp.leftMargin = dp(a, 6);
                    else { cardLp.leftMargin = dp(a, 6); cardLp.rightMargin = dp(a, 6); }
                }
                gridRow.addView(item, cardLp);
                animateHomeCard(a, item, index);
            }
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(-1, dp(a, homeCategoryCardHeightDp(a.getResources().getConfiguration().screenHeightDp)));
            rowLp.bottomMargin = dp(a, homeGridRowGapDp(a.getResources().getConfiguration().screenHeightDp));
            host.addView(gridRow, rowLp);
        }
        addOtherQuickAccess(a, host);
        // Reapply safe scroll clearance after rebuilding. Without this, the Home builder
        // resets the shared dock padding and clips the final quick-access row beneath it.
        a.homeScrollFooter = null;
        a.applyInsets();
        a.homeScroll.post(() -> a.homeScroll.scrollTo(0, previousScrollY));
    }


    private static int[] themeCategoryArtworks(int themeIndex) {
        switch (ToxiThemeSystem.normalize(themeIndex)) {
            case 0: return new int[]{R.drawable.home_category_onepiece_images, R.drawable.home_category_onepiece_videos,
                    R.drawable.home_category_onepiece_audio, R.drawable.home_category_onepiece_documents};
            case 1: return new int[]{R.drawable.home_category_naruto_images, R.drawable.home_category_naruto_videos,
                    R.drawable.home_category_naruto_audio, R.drawable.home_category_naruto_documents};
            case 2: return new int[]{R.drawable.home_category_demon_images, R.drawable.home_category_demon_videos,
                    R.drawable.home_category_demon_audio, R.drawable.home_category_demon_documents};
            case 3: return new int[]{R.drawable.home_category_dragonball_images, R.drawable.home_category_dragonball_videos,
                    R.drawable.home_category_dragonball_audio, R.drawable.home_category_dragonball_documents};
            case 4: return new int[]{R.drawable.home_category_aot_images, R.drawable.home_category_aot_videos,
                    R.drawable.home_category_aot_audio, R.drawable.home_category_aot_documents};
            case 5: return new int[]{R.drawable.home_category_marvel_images, R.drawable.home_category_marvel_videos, R.drawable.home_category_marvel_audio, R.drawable.home_category_marvel_documents};
            case 6: return new int[]{R.drawable.home_category_oggy_images, R.drawable.home_category_oggy_videos, R.drawable.home_category_oggy_audio, R.drawable.home_category_oggy_documents};
            case 7: return new int[]{R.drawable.home_category_animal_images, R.drawable.home_category_animal_videos, R.drawable.home_category_animal_audio, R.drawable.home_category_animal_documents};
            case 8: return new int[]{R.drawable.home_category_transformers_images, R.drawable.home_category_transformers_videos, R.drawable.home_category_transformers_audio, R.drawable.home_category_transformers_documents};
            case 9: return new int[]{R.drawable.home_category_alien_images, R.drawable.home_category_alien_videos, R.drawable.home_category_alien_audio, R.drawable.home_category_alien_documents};
            default: return new int[]{-1, -2, -3, -4};
        }
    }

    /**
     * Decodes large category artwork near its on-screen resolution. This keeps
     * 8K source assets sharp on high-density displays without allocating a
     * full 8K ARGB bitmap for every visible card.
     */
    private static void setCategoryArtwork(MainActivity a, ImageView target, int resourceId) {
        if (resourceId <= 0) {
            target.setImageDrawable(new ThemeCategoryDrawable(-resourceId - 1));
            return;
        }
        Bitmap bitmap = CATEGORY_ARTWORK_CACHE.get(resourceId);
        if (bitmap == null || bitmap.isRecycled()) {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeResource(a.getResources(), resourceId, bounds);
            int largest = Math.max(bounds.outWidth, bounds.outHeight);
            int sample = 1;
            while (largest > 1440 && sample <= (Integer.MAX_VALUE / 2)
                    && largest / (sample * 2) >= 960) {
                sample *= 2;
            }
            BitmapFactory.Options decode = new BitmapFactory.Options();
            decode.inSampleSize = sample;
            decode.inPreferredConfig = Bitmap.Config.ARGB_8888;
            bitmap = BitmapFactory.decodeResource(a.getResources(), resourceId, decode);
            if (bitmap != null && !bitmap.isRecycled()) {
                CATEGORY_ARTWORK_CACHE.put(resourceId, bitmap);
            }
        }
        if (bitmap != null && !bitmap.isRecycled()) {
            target.setImageBitmap(bitmap);
        } else {
            target.setImageResource(resourceId);
        }
    }

    /**
     * Fits the complete original cover inside its card. The matrix centers the full image
     * without clipping characters, lettering, or edge details on any screen aspect ratio.
     */
    /** Full-bleed category artwork with stable, centered edge-to-edge scaling. */
    private static final class FocusedArtworkView extends AppCompatImageView {
        FocusedArtworkView(MainActivity context, int categoryIndex) {
            super(context);
            setScaleType(ImageView.ScaleType.FIT_CENTER);
            setAdjustViewBounds(false);
        }
    }

    private static LinearLayout categoryCard(MainActivity a, String name, String detail, String glyph, int accent, int artworkResource, int categoryIndex) {
        FrameLayout card = new FrameLayout(a);
        card.setBackground(categoryGlassSurface(accent));
        ToxiVisualSystem.clipRound(card, 22f);
        card.setClipChildren(true);
        card.setClipToPadding(true);

        FocusedArtworkView artwork = new FocusedArtworkView(a, categoryIndex);
        setCategoryArtwork(a, artwork, artworkResource);
        artwork.setScaleType(ImageView.ScaleType.CENTER_CROP);
        // Cover-fit: fill the card bounds while preserving source aspect ratio; never stretch.
        artwork.setAlpha(1f);
        artwork.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        card.addView(artwork, new FrameLayout.LayoutParams(-1, -1));
        LinearLayout content = new LinearLayout(a);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.TOP);
        int homeHeight = a.getResources().getConfiguration().screenHeightDp;
        int categoryPadding = homeCategoryContentPaddingDp(homeHeight);
        content.setPadding(dp(a, categoryPadding), dp(a, categoryPadding),
                dp(a, categoryPadding), dp(a, Math.max(7, categoryPadding - 1)));
        LinearLayout iconLine = new LinearLayout(a);
        iconLine.setGravity(Gravity.CENTER_VERTICAL);
        FrameLayout iconWell = new FrameLayout(a);
        iconWell.setBackground(background(Color.argb(48, Color.red(accent), Color.green(accent), Color.blue(accent)),
                Color.argb(170, Color.red(accent), Color.green(accent), Color.blue(accent)), 14));
        Glyph icon = new Glyph(a, glyph, accent);
        iconWell.addView(icon, new FrameLayout.LayoutParams(dp(a, 27), dp(a, 27), Gravity.CENTER));
        int categoryIconSize = homeCategoryIconSizeDp(homeHeight);
        iconLine.addView(iconWell, new LinearLayout.LayoutParams(dp(a, categoryIconSize), dp(a, categoryIconSize)));
        content.addView(iconLine, new LinearLayout.LayoutParams(-1, dp(a, categoryIconSize)));
        View spacer = new View(a);
        content.addView(spacer, new LinearLayout.LayoutParams(1, 0, 1f));
        LinearLayout bottomLine = new LinearLayout(a);
        bottomLine.setGravity(Gravity.BOTTOM | Gravity.CENTER_VERTICAL);
        LinearLayout copy = new LinearLayout(a);
        copy.setOrientation(LinearLayout.VERTICAL);
        copy.setGravity(Gravity.BOTTOM);
        TextView title = text(a, name, 15.5f, TEXT, true);
        title.setSingleLine(true);
        title.setEllipsize(android.text.TextUtils.TruncateAt.END);
        title.setShadowLayer(dp(a, 2), 0f, dp(a, 1), Color.BLACK);
        copy.addView(title, margins(a, -1, -2, 0, 0, 0, 3));
        TextView subtitle = text(a, detail, 10.5f, MUTED, false);
        subtitle.setSingleLine(true);
        subtitle.setEllipsize(android.text.TextUtils.TruncateAt.END);
        subtitle.setShadowLayer(dp(a, 2), 0f, dp(a, 1), Color.BLACK);
        copy.addView(subtitle);
        bottomLine.addView(copy, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView arrow = text(a, "→", 20, accent, true);
        arrow.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        bottomLine.addView(arrow, new LinearLayout.LayoutParams(dp(a, 25), -2));
        content.addView(bottomLine, new LinearLayout.LayoutParams(-1, -2));
        card.addView(content, new FrameLayout.LayoutParams(-1, -1));
        return contentCardWrapper(a, card);
    }

    private static LinearLayout contentCardWrapper(MainActivity a, FrameLayout card) {
        LinearLayout wrapper = new LinearLayout(a);
        wrapper.setOrientation(LinearLayout.VERTICAL);
        wrapper.addView(card, new LinearLayout.LayoutParams(-1, -1));
        wrapper.setClipChildren(true);
        wrapper.setClipToPadding(true);
        return wrapper;
    }

    private static Drawable categoryGlassSurface(int accent) {
        int base = PANEL_ALT;
        int topAlpha = ToxiVisualSystem.LIGHT_MODE ? 218 : 86;
        int bottomAlpha = ToxiVisualSystem.LIGHT_MODE ? 188 : 54;
        GradientDrawable glass = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{Color.argb(topAlpha, Color.red(base), Color.green(base), Color.blue(base)),
                        Color.argb(bottomAlpha, Color.red(PANEL), Color.green(PANEL), Color.blue(PANEL)),
                        Color.argb(ToxiVisualSystem.LIGHT_MODE ? 176 : 42, Color.red(BACKGROUND), Color.green(BACKGROUND), Color.blue(BACKGROUND))});
        glass.setCornerRadii(ToxiVisualSystem.profileCornerRadii(22f));
        int edge = Color.argb(ToxiThemeEngine.edgeAlpha(225), Color.red(accent), Color.green(accent), Color.blue(accent));
        glass.setStroke(Math.max(1, ToxiVisualSystem.dp(ToxiThemeEngine.spacing(1.1f))), edge);
        return glass;
    }

    private static void addOtherQuickAccess(MainActivity a, LinearLayout host) {
        FrameLayout card = new FrameLayout(a);
        card.setBackground(categoryGlassSurface(ICE));
        card.setClipToOutline(true);
        ImageView artwork = new ImageView(a);
        int posterResource = themeArtwork();
        if (posterResource == 0) artwork.setImageDrawable(new ThemeWallpaperDrawable(a));
        else artwork.setImageResource(posterResource);
        artwork.setScaleType(ImageView.ScaleType.CENTER_CROP);
        artwork.setAlpha(1f);
        artwork.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        card.addView(artwork, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout row = new LinearLayout(a);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(a, 15), dp(a, 12), dp(a, 15), dp(a, 12));
        FrameLayout iconWell = new FrameLayout(a);
        iconWell.setBackground(background(Color.argb(48, Color.red(ICE), Color.green(ICE), Color.blue(ICE)), BORDER, 13));
        Glyph icon = new Glyph(a, "grid", ICE);
        iconWell.addView(icon, new FrameLayout.LayoutParams(dp(a, 23), dp(a, 23), Gravity.CENTER));
        row.addView(iconWell, new LinearLayout.LayoutParams(dp(a, 46), dp(a, 46)));
        LinearLayout copy = new LinearLayout(a);
        copy.setOrientation(LinearLayout.VERTICAL);
        copy.setPadding(dp(a, 13), 0, 0, 0);
        copy.addView(text(a, "Other sections", 15, TEXT, true));
        TextView quickAccessDetails = text(a, "APK files · System apps · Downloads · Other files", 10.5f, MUTED, false);
        quickAccessDetails.setSingleLine(true);
        quickAccessDetails.setEllipsize(android.text.TextUtils.TruncateAt.END);
        copy.addView(quickAccessDetails, margins(a, -1, -2, 0, 4, 0, 0));
        row.addView(copy, new LinearLayout.LayoutParams(0, -2, 1f));
        row.addView(text(a, "↗", 20, ICE, true));
        card.addView(row, new FrameLayout.LayoutParams(-1, -1));
        card.setContentDescription("Other sections. APK files, system apps, downloaded apps and other files.");
        card.setFocusable(true);
        card.setOnClickListener(v -> { ToxiVisualSystem.feedback(v); a.showOtherSections(); });
        ToxiVisualSystem.interactive(card);
        int screenHeightDp = a.getResources().getConfiguration().screenHeightDp;
        int quickHeight = homeOtherCardHeightDp(screenHeightDp);
        int quickPadding = homeCompactTier(screenHeightDp) == 2 ? 7 : homeCompactTier(screenHeightDp) == 1 ? 9 : 12;
        row.setPadding(dp(a, 15), dp(a, quickPadding), dp(a, 15), dp(a, quickPadding));
        int quickIconSize = quickHeight - quickPadding * 2;
        iconWell.getLayoutParams().width = dp(a, quickIconSize);
        iconWell.getLayoutParams().height = dp(a, quickIconSize);
        // Use the otherwise-empty lower Home viewport to position this final shortcut
        // close to the dock. The flexible space belongs ABOVE the card, never below it:
        // this keeps the dock-to-card gap compact without adding content or scroll range.
        View quickAccessSpacer = new View(a);
        quickAccessSpacer.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams spacerParams = new LinearLayout.LayoutParams(-1, 0);
        host.addView(quickAccessSpacer, spacerParams);
        host.addView(card, margins(a, -1, dp(a, quickHeight), 0, 2, 0, 2));
        host.post(() -> {
            if (host.getHeight() <= 0 || card.getHeight() <= 0) return;
            int bottomMargin = 0;
            ViewGroup.LayoutParams cardLayout = card.getLayoutParams();
            if (cardLayout instanceof LinearLayout.LayoutParams) {
                bottomMargin = ((LinearLayout.LayoutParams) cardLayout).bottomMargin;
            }
            int targetHeight = Math.max(0, host.getHeight() - card.getTop()
                    - card.getHeight() - bottomMargin - host.getPaddingBottom());
            ViewGroup.LayoutParams spacerLayout = quickAccessSpacer.getLayoutParams();
            if (spacerLayout.height != targetHeight) {
                spacerLayout.height = targetHeight;
                quickAccessSpacer.setLayoutParams(spacerLayout);
            }
        });
    }

    private static int gridColumns(MainActivity a) {
        int widthDp = a.getResources().getConfiguration().screenWidthDp;
        if (widthDp >= 900) return 4;
        if (widthDp >= 600) return 3;
        return 2;
    }

    static void animateHomeCard(MainActivity a, View card, int index) {
        if (ToxiVisualSystem.booleanPreference("reduce_motion", false)
                || (Build.VERSION.SDK_INT >= 26 && !ValueAnimator.areAnimatorsEnabled())) {
            card.setAlpha(1f);
            card.setTranslationY(0f);
            card.setScaleX(1f);
            card.setScaleY(1f);
            return;
        }
        card.setAlpha(0f);
        card.setTranslationY(dp(a, 12));
        card.setScaleX(0.985f);
        card.setScaleY(0.985f);
        card.post(() -> {
            if (!card.isAttachedToWindow()) {
                card.setAlpha(1f);
                card.setTranslationY(0f);
                card.setScaleX(1f);
                card.setScaleY(1f);
                return;
            }
            card.animate().cancel();
            card.animate()
                    .alpha(1f)
                    .scaleX(1f).scaleY(1f)
                    .translationY(0f)
                    .setStartDelay(index * 35L)
                    .setDuration(ToxiThemeEngine.motionDuration(260L))
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        });
    }

    static void buildTools(MainActivity a, LinearLayout host) {
        syncPalette();
        host.removeAllViews();
        host.setOrientation(LinearLayout.VERTICAL);
        host.setPadding(dp(a, 16), dp(a, 18), dp(a, 16), dp(a, 12));
        a.toolsScroll.setBackgroundColor(Color.TRANSPARENT);
        host.setBackgroundColor(Color.TRANSPARENT);

        LinearLayout toolsHeader = new LinearLayout(a);
        toolsHeader.setGravity(Gravity.CENTER_VERTICAL);
        toolsHeader.setPadding(dp(a, 16), dp(a, 6), dp(a, 12), dp(a, 6));
        toolsHeader.setBackground(ToxiVisualSystem.surface(24, true));
        int toolPrimaryText = toolPrimaryTextColor();
        int toolSecondaryText = toolSecondaryTextColor();
        TextView title = text(a, "Tools", 24, toolPrimaryText, true);
        title.setTextColor(toolPrimaryText);
        toolsHeader.addView(title, new LinearLayout.LayoutParams(0, -2, 1f));
        host.addView(toolsHeader, margins(a, -1, -2, 0, 0, 0, 12));

        TextView subtitle = text(a, "Seven focused utilities. Each opens directly.", 13, toolSecondaryText, false);
        subtitle.setTextColor(toolSecondaryText);
        subtitle.setShadowLayer(dp(a, 1.2f), 0f, dp(a, 1f),
                ToxiVisualSystem.LIGHT_MODE ? 0x55FFFFFF : 0x99000000);
        subtitle.setPadding(dp(a, 12), dp(a, 8), dp(a, 12), dp(a, 8));
        subtitle.setBackground(toolInfoSurface());
        host.addView(subtitle, margins(a, -1, -2, 0, 0, 0, 12));

        LinearLayout sectionHeader = new LinearLayout(a);
        sectionHeader.setGravity(Gravity.CENTER_VERTICAL);
        sectionHeader.setPadding(dp(a, 12), dp(a, 9), dp(a, 12), dp(a, 9));
        sectionHeader.setBackground(toolInfoSurface());
        TextView sectionName = text(a, "OFFLINE UTILITIES", 11, toolPrimaryText, true);
        sectionName.setTextColor(toolPrimaryText);
        sectionName.setLetterSpacing(0.12f);
        sectionHeader.addView(sectionName, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView toolCount = text(a, "7 TOOLS", 9, toolSecondaryText, true);
        toolCount.setTextColor(toolSecondaryText);
        toolCount.setLetterSpacing(0.1f);
        sectionHeader.addView(toolCount);
        host.addView(sectionHeader, margins(a, -1, -2, 0, 0, 0, 10));
        String[] names = {"Dual-Pane Explorer", "Hex Editor", "Folder Comparator", "Encoding Converter", "ZIP Editor", "Integrity Studio", "Text Editor"};
        String[] glyphs = {"columns-2", "binary", "compare", "languages", "archive", "shield-check", "code"};
        String[] details = {"Two folders side by side", "Inspect and edit bytes", "Compare folder contents", "Convert text encodings", "Manage ZIP contents", "Verify file checksums", "Edit and search text"};
        int columns = gridColumns(a);
        int rowCount = (names.length + columns - 1) / columns;
        for (int row = 0; row < rowCount; row++) {
            LinearLayout line = new LinearLayout(a);
            line.setOrientation(LinearLayout.HORIZONTAL);
            int rowItems = Math.min(columns, names.length - row * columns);
            for (int col = 0; col < rowItems; col++) {
                final int index = row * columns + col;
                LinearLayout card = new LinearLayout(a);
                card.setOrientation(LinearLayout.VERTICAL);
                card.setGravity(Gravity.CENTER_HORIZONTAL);
                card.setPadding(dp(a, 10), dp(a, 12), dp(a, 10), dp(a, 10));
                card.setBackground(toolCardSurface(ACCENTS[index]));
                ToxiVisualSystem.clipRound(card, 22f);
                card.setClipToOutline(true);
                card.setElevation(dp(a, 2));
                FrameLayout iconWell = new FrameLayout(a);
                int iconSignal = ToxiVisualSystem.signalTextColor();
                iconWell.setBackground(background(
                        Color.argb(34, Color.red(ACCENTS[index]), Color.green(ACCENTS[index]), Color.blue(ACCENTS[index])),
                        Color.argb(150, Color.red(iconSignal), Color.green(iconSignal), Color.blue(iconSignal)), 14));
                Glyph icon = new Glyph(a, glyphs[index], iconSignal);
                iconWell.addView(icon, new FrameLayout.LayoutParams(dp(a, 29), dp(a, 29), Gravity.CENTER));
                card.addView(iconWell, new LinearLayout.LayoutParams(dp(a, 44), dp(a, 44)));
                TextView name = text(a, names[index], 14, toolPrimaryText, true);
                name.setTextColor(toolPrimaryText);
                name.setGravity(Gravity.CENTER);
                name.setMaxLines(2);
                card.addView(name, margins(a, -1, -2, 0, 7, 0, 0));
                TextView detail = text(a, details[index], 11, toolSecondaryText, false);
                detail.setTextColor(toolSecondaryText);
                detail.setGravity(Gravity.CENTER);
                detail.setMaxLines(2);
                card.addView(detail, margins(a, -1, -2, 0, 2, 0, 0));
                card.setContentDescription(names[index] + ". " + details[index]);
                card.setFocusable(true);
                card.setOnClickListener(v -> a.launchNebulaTool(index));
                ToxiVisualSystem.interactive(card);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        rowItems == 1 ? -1 : 0, dp(a, 148), rowItems == 1 ? 0f : 1f);
                if (rowItems > 1) {
                    if (col == 0) lp.rightMargin = dp(a, 6);
                    else if (col == rowItems - 1) lp.leftMargin = dp(a, 6);
                    else {
                        lp.leftMargin = dp(a, 6);
                        lp.rightMargin = dp(a, 6);
                    }
                }
                line.addView(card, lp);
                animateHomeCard(a, card, index);
            }
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(-1, dp(a, 148));
            rowLp.bottomMargin = dp(a, 6);
            host.addView(line, rowLp);
        }
        View footer = new View(a);
        // The parent ScrollView already reserves the dock and system insets; keep only a small visual tail.
        host.addView(footer, new LinearLayout.LayoutParams(-1, dp(a, 24)));
    }

    private static void addStorage(MainActivity a, LinearLayout host) {
        StorageCapacity capacity = readStorageCapacity(a);
        long total = capacity.total;
        long available = capacity.available;
        long used = capacity.used;
        int percent = total > 0 ? (int) Math.max(0L, Math.min(100L,
                Math.round((double) used * 100.0d / (double) total))) : -1;

        LinearLayout card = panel(a, 22);
        LinearLayout top = new LinearLayout(a);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView storageMark = text(a, "▤", 23, LIME, true);
        storageMark.setGravity(Gravity.CENTER);
        top.addView(storageMark, new LinearLayout.LayoutParams(dp(a, 34), dp(a, 36)));
        LinearLayout copy = new LinearLayout(a);
        copy.setOrientation(LinearLayout.VERTICAL);
        copy.setPadding(dp(a, 9), 0, 0, 0);
        TextView storageLabel = text(a, "STORAGE OVERVIEW", 9.5f, ICE, true);
        storageLabel.setLetterSpacing(0.06f);
        copy.addView(storageLabel);
        top.addView(copy, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView pct = text(a, total > 0 ? percent + "%" : "--", 27, LIME, true);
        top.addView(pct);
        card.addView(top);

        ProgressBar progress = new ProgressBar(a, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(100);
        progress.setProgress(total > 0 ? percent : 0);
        progress.setProgressTintList(ColorStateList.valueOf(LIME));
        progress.setProgressBackgroundTintList(ColorStateList.valueOf(BORDER));
        progress.setIndeterminate(false);
        LinearLayout.LayoutParams progressLp = new LinearLayout.LayoutParams(-1, dp(a, 8));
        progressLp.topMargin = dp(a, homeStorageProgressTopGapDp(a.getResources().getConfiguration().screenHeightDp));
        progressLp.bottomMargin = dp(a, homeStorageProgressBottomGapDp(a.getResources().getConfiguration().screenHeightDp));
        card.addView(progress, progressLp);

        LinearLayout values = new LinearLayout(a);
        values.setOrientation(LinearLayout.HORIZONTAL);
        values.addView(storageValue(a, "USED", total > 0 ? formatSize(used) : "Unavailable", LIME), new LinearLayout.LayoutParams(0, -2, 1f));
        values.addView(storageValue(a, "AVAILABLE", total > 0 ? formatSize(available) : "Unavailable", ICE), new LinearLayout.LayoutParams(0, -2, 1f));
        card.addView(values);
        if (capacity.error != null) card.addView(text(a, capacity.error, 9, MUTED, false), margins(a, -1, -2, 0, 8, 0, 0));
        card.setContentDescription(total > 0 ? capacity.label + ". " + formatSize(used) + " used, " + formatSize(available) + " available, " + percent + " percent used. Tap to analyze storage." : "Device storage information unavailable. Tap to analyze storage.");
        card.setFocusable(true);
        card.setOnClickListener(v -> a.openStorageAnalyzer());
        ToxiVisualSystem.interactive(card);
        host.addView(card, margins(a, -1, -2, 0, 0, 0, 9));
    }

    private static final class StorageCapacity {
        final String label;
        final long total, available, used;
        final String error;
        StorageCapacity(String label, long total, long available, String error) {
            this.label = label;
            this.total = Math.max(0L, total);
            this.available = Math.max(0L, Math.min(this.total, available));
            this.used = this.total - this.available;
            this.error = error;
        }
    }

    private static StorageCapacity readStorageCapacity(MainActivity activity) {
        File root = android.os.Environment.getExternalStorageDirectory();
        if (root == null) return new StorageCapacity("Shared storage", 0L, 0L, "Storage volume unavailable");
        try {
            StatFs stats = new StatFs(root.getAbsolutePath());
            long total = stats.getTotalBytes();
            long available = Math.min(total, Math.max(0L, stats.getAvailableBytes()));
            if (total <= 0L) return new StorageCapacity("Shared storage", 0L, 0L, "System did not report volume capacity");
            return new StorageCapacity("Primary shared storage", total, available, null);
        } catch (IllegalArgumentException | SecurityException failure) {
            return new StorageCapacity("Shared storage", 0L, 0L, "Storage statistics unavailable");
        }
    }

    private static View storageValue(MainActivity a, String label, String value, int accent) {
        LinearLayout block = new LinearLayout(a);
        block.setOrientation(LinearLayout.VERTICAL);
        block.addView(text(a, label, 9, MUTED, true));
        block.addView(text(a, value, 15, accent, true), margins(a, -1, -2, 0, 4, 0, 0));
        return block;
    }

    private static View exploreCard(MainActivity a, String name, String detail, String glyph, int accent) {
        LinearLayout card = new LinearLayout(a);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(a, 13), dp(a, 11), dp(a, 11), dp(a, 10));
        card.setBackground(background(PANEL, BORDER, 16));
        Glyph icon = new Glyph(a, glyph, accent);
        card.addView(icon, new LinearLayout.LayoutParams(dp(a, 28), dp(a, 28)));
        card.addView(text(a, name, 13, TEXT, true), margins(a, -1, -2, 0, 7, 0, 0));
        TextView sub = text(a, detail, 10, MUTED, false);
        sub.setMaxLines(1);
        card.addView(sub, margins(a, -1, -2, 0, 3, 0, 0));
        card.setContentDescription(name + ". " + detail);
        card.setFocusable(true);
        return card;
    }

    private static void addSectionTitle(MainActivity a, LinearLayout host, String title, String trailing) {
        LinearLayout row = new LinearLayout(a);
        row.setGravity(Gravity.CENTER_VERTICAL);
        TextView left = text(a, title, 11, TEXT, true);
        left.setLetterSpacing(0.12f);
        row.addView(left, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView right = text(a, trailing, 9, MUTED, true);
        right.setLetterSpacing(0.1f);
        row.addView(right);
        host.addView(row, margins(a, -1, -2, 0, 0, 0, 11));
    }

    private static int toolPrimaryTextColor() {
        return ToxiVisualSystem.LIGHT_MODE ? 0xFF172433 : 0xFFF4F7FB;
    }

    private static int toolSecondaryTextColor() {
        return ToxiVisualSystem.LIGHT_MODE ? 0xFF46596B : 0xFFD5DFE9;
    }

    /** Stable, high-opacity glass behind text that otherwise sits directly on wallpaper. */
    private static Drawable toolInfoSurface() {
        boolean light = ToxiVisualSystem.LIGHT_MODE;
        GradientDrawable surface = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                light
                        ? new int[]{0xEEF8FAFC, 0xEAEAF0F5}
                        : new int[]{0xE91A2A3B, 0xE5152434});
        surface.setCornerRadius(ToxiVisualSystem.dp(14));
        surface.setStroke(Math.max(1, ToxiVisualSystem.dp(1f)),
                Color.argb(150, Color.red(ToxiVisualSystem.CHROME),
                        Color.green(ToxiVisualSystem.CHROME), Color.blue(ToxiVisualSystem.CHROME)));
        return surface;
    }

    private static Drawable toolCardSurface(int accent) {
        // Keep wallpaper visible as a subtle material texture without letting its
        // brightness or artwork control the contrast of the utility card contents.
        boolean light = ToxiVisualSystem.LIGHT_MODE;
        int[] colors = light
                ? new int[]{0xF2F7FAFD, 0xEEF0F4F8, 0xEAE6EDF3}
                : new int[]{0xF21A2A3B, 0xEE142438, 0xEA101D2D};
        GradientDrawable card = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, colors);
        card.setCornerRadius(ToxiVisualSystem.dp(ToxiThemeEngine.radius(22)));
        int edge = ToxiVisualSystem.CHROME;
        card.setStroke(Math.max(1, ToxiVisualSystem.dp(1.1f)),
                Color.argb(210, Color.red(edge), Color.green(edge), Color.blue(edge)));
        return card;
    }

    private static int dpRadius(int value) {
        return Math.max(1, ToxiVisualSystem.dp(value));
    }

    private static LinearLayout panel(MainActivity a, int radius) {
        LinearLayout panel = new LinearLayout(a);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(a, 15), dp(a, 15), dp(a, 15), dp(a, 14));
        panel.setBackground(homeGlassSurface(radius, true));
        return panel;
    }

    private static Drawable homeGlassSurface(int radius, boolean raised) {
        int base = raised ? PANEL_ALT : PANEL;
        int alpha = ToxiVisualSystem.LIGHT_MODE ? 178 : 48;
        GradientDrawable glass = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{Color.argb(Math.min(86, alpha + 20), Color.red(base), Color.green(base), Color.blue(base)),
                        Color.argb(alpha, Color.red(base), Color.green(base), Color.blue(base)),
                        Color.argb(Math.max(24, alpha - 12), Color.red(BACKGROUND), Color.green(BACKGROUND), Color.blue(BACKGROUND))});
        glass.setCornerRadius(ToxiVisualSystem.dp(radius));
        int edge = Color.argb(ToxiThemeEngine.edgeAlpha(210), Color.red(BORDER), Color.green(BORDER), Color.blue(BORDER));
        glass.setStroke(Math.max(1, ToxiVisualSystem.dp(1f)), edge);
        return glass;
    }

    /** Every destination follows the one selected theme identity; section IDs never choose artwork. */
    static Drawable sectionWallpaper(MainActivity activity, int section) {
        syncPalette();
        return new ThemeWallpaperDrawable(activity, themeArtwork());
    }

    /** Refresh all attached and lazily-created destinations from the same active theme profile. */
    static void applyThemeWallpapers(MainActivity activity) {
        if (activity == null) return;
        if (activity.content != null) activity.content.setBackground(wallpaper(activity));
        // One wallpaper is rendered by the full-screen content surface. Every destination
        // remains transparent so scrolling and overlay transitions cannot create poster seams.
        if (activity.homeScroll != null) activity.homeScroll.setBackgroundColor(Color.TRANSPARENT);
        if (activity.filesView != null) activity.filesView.setBackgroundColor(Color.TRANSPARENT);
        if (activity.toolsScroll != null) activity.toolsScroll.setBackgroundColor(Color.TRANSPARENT);
        if (activity.settingsScroll != null) activity.settingsScroll.setBackgroundColor(Color.TRANSPARENT);
        if (activity.themeScroll != null) activity.themeScroll.setBackgroundColor(Color.TRANSPARENT);
        if (activity.aboutScroll != null) activity.aboutScroll.setBackgroundColor(Color.TRANSPARENT);
        if (activity.recycleScroll != null) activity.recycleScroll.setBackgroundColor(Color.TRANSPARENT);
        if (activity.vaultScroll != null) activity.vaultScroll.setBackgroundColor(Color.TRANSPARENT);
        if (activity.dupScroll != null) activity.dupScroll.setBackgroundColor(Color.TRANSPARENT);
        if (activity.favView != null) activity.favView.setBackgroundColor(Color.TRANSPARENT);
        if (activity.listView != null) activity.listView.setBackgroundColor(Color.TRANSPARENT);
    }

    private static int themeArtwork() {
        switch (ToxiThemeSystem.normalize(ToxiVisualSystem.THEME_INDEX)) {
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

    private static int themeWallpaperArtwork() {
        // The original portrait poster is the single source of truth for the wallpaper.
        // It is rendered with FIT_CENTER below, so every word and edge remains visible.
        return themeArtwork();
    }

    static final class ThemeWallpaperDrawable extends Drawable {
        private final Bitmap bitmap;
        private final Paint imagePaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        private final Paint backdropPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        private final Paint shadePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        ThemeWallpaperDrawable(MainActivity activity) {
            this(activity, themeArtwork());
        }
        ThemeWallpaperDrawable(MainActivity activity, int artworkResource) {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inPreferredConfig = Bitmap.Config.RGB_565;
            // Resolve the wide wallpaper for the active theme when the caller supplies
            // the active poster identity; preserve explicit resources from other callers.
            int activePoster = themeArtwork();
            int resolvedArtwork = artworkResource == activePoster ? themeWallpaperArtwork() : artworkResource;
            bitmap = BitmapFactory.decodeResource(activity.getResources(), resolvedArtwork, options);
            // Keep franchise artwork as atmosphere only; foreground UI owns visual priority.
            // Wallpaper is atmosphere only; it must never compete with scrolling content.
            // Two-layer portrait treatment: a subdued full-bleed crop fills the viewport,
            // while the complete uncropped poster remains visible in the center. This avoids
            // stretching or sacrificing the source composition on tall phone displays.
            imagePaint.setAlpha(255);
            backdropPaint.setAlpha(0);
            shadePaint.setAlpha(0);
        }
        @Override public void draw(Canvas canvas) {
            android.graphics.Rect bounds = getBounds();
            if (bitmap != null && !bitmap.isRecycled() && bitmap.getWidth() > 0 && bitmap.getHeight() > 0) {
                // Full-bleed theme wallpaper: cover the complete display bounds and
                // center the crop so no empty bands or poster seams remain.
                float coverScale = Math.max(bounds.width() / (float) bitmap.getWidth(),
                        bounds.height() / (float) bitmap.getHeight());
                float coverWidth = bitmap.getWidth() * coverScale;
                float coverHeight = bitmap.getHeight() * coverScale;
                float coverLeft = bounds.left + (bounds.width() - coverWidth) * 0.5f;
                float coverTop = bounds.top + (bounds.height() - coverHeight) * 0.5f;
                canvas.drawBitmap(bitmap, null, new android.graphics.RectF(coverLeft, coverTop,
                        coverLeft + coverWidth, coverTop + coverHeight), imagePaint);
            } else {
                canvas.drawColor(BACKGROUND);
                drawThemeMotif(canvas, bounds, ToxiThemeEngine.profile().motif, ToxiVisualSystem.ACCENT,
                        ToxiThemeSystem.ACCENT_ENDS[ToxiVisualSystem.THEME_INDEX]);
            }
        }
        @Override public void setAlpha(int alpha) {
            imagePaint.setAlpha(alpha);
            backdropPaint.setAlpha(Math.round(alpha * 0.44f));
            shadePaint.setAlpha(alpha);
            invalidateSelf();
        }
        @Override public void setColorFilter(ColorFilter filter) {
            imagePaint.setColorFilter(filter);
            backdropPaint.setColorFilter(filter);
            shadePaint.setColorFilter(filter);
            invalidateSelf();
        }
        @Override public int getOpacity() { return PixelFormat.OPAQUE; }
    }

    /** Lightweight, theme-aware abstract category artwork for themes without raster assets. */
    private static final class ThemeCategoryDrawable extends Drawable {
        private final int category;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        ThemeCategoryDrawable(int category) { this.category = Math.max(0, Math.min(3, category)); }
        @Override public void draw(Canvas canvas) {
            android.graphics.Rect b = getBounds();
            int accent = ToxiVisualSystem.ACCENT;
            int secondary = ToxiThemeSystem.ACCENT_ENDS[ToxiVisualSystem.THEME_INDEX];
            canvas.drawColor(BACKGROUND);
            drawThemeMotif(canvas, b, ToxiThemeEngine.profile().motif, accent, secondary);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.argb(46, Color.red(secondary), Color.green(secondary), Color.blue(secondary)));
            float unit = Math.max(18f, Math.min(b.width(), b.height()) * .18f);
            switch (category) {
                case 0:
                    canvas.drawCircle(b.right - unit, b.top + unit, unit * .72f, paint);
                    canvas.drawCircle(b.right - unit, b.top + unit, unit * .42f, paint);
                    break;
                case 1:
                    paint.setStrokeWidth(Math.max(2f, unit * .10f));
                    paint.setStyle(Paint.Style.STROKE);
                    canvas.drawArc(new RectF(b.right - unit * 2.8f, b.top - unit, b.right + unit,
                            b.top + unit * 2.8f), 205f, 260f, false, paint);
                    break;
                case 2:
                    paint.setStrokeWidth(Math.max(2f, unit * .12f));
                    paint.setStyle(Paint.Style.STROKE);
                    canvas.drawCircle(b.right - unit * .9f, b.top + unit * .9f, unit * .58f, paint);
                    canvas.drawCircle(b.right - unit * .9f, b.top + unit * .9f, unit * .28f, paint);
                    break;
                default:
                    Path page = new Path();
                    page.moveTo(b.right - unit * 1.8f, b.top + unit * .25f);
                    page.lineTo(b.right - unit * .45f, b.top + unit * .25f);
                    page.lineTo(b.right - unit * .45f, b.top + unit * 1.9f);
                    page.lineTo(b.right - unit * 1.8f, b.top + unit * 1.9f);
                    page.close();
                    canvas.drawPath(page, paint);
                    break;
            }
        }
        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); invalidateSelf(); }
        @Override public void setColorFilter(ColorFilter filter) { paint.setColorFilter(filter); invalidateSelf(); }
        @Override public int getOpacity() { return PixelFormat.OPAQUE; }
    }

    private static void drawThemeMotif(Canvas canvas, android.graphics.Rect bounds,
            ToxiThemeEngine.Motif motifType, int accent, int secondary) {
        int save = canvas.save();
        canvas.translate(bounds.left, bounds.top);
        float w = bounds.width(), h = bounds.height();
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Math.max(1f, ToxiVisualSystem.dp(1.2f)));
        p.setColor(Color.argb(58, Color.red(accent), Color.green(accent), Color.blue(accent)));
        float unit = Math.max(20f, Math.min(w, h) * .22f);
        if (motifType == ToxiThemeEngine.Motif.PLAYFUL_SWIRL || motifType == ToxiThemeEngine.Motif.SPIRAL
                || motifType == ToxiThemeEngine.Motif.FLOW) {
            for (int i = 0; i < 5; i++) {
                RectF arc = new RectF(w * .56f - i * unit * .16f, h * .02f - i * unit * .16f,
                        w * 1.12f + i * unit * .16f, h * .96f + i * unit * .16f);
                canvas.drawArc(arc, 25f, 255f, false, p);
            }
        } else if (motifType == ToxiThemeEngine.Motif.RAMPART
                || motifType == ToxiThemeEngine.Motif.ENERGON_CIRCUIT) {
            for (int i = 0; i < 6; i++) {
                float x = w * .56f + i * unit * .28f;
                canvas.drawLine(x, 0f, x, h, p);
                canvas.drawLine(w * .56f, i * unit * .45f, w, i * unit * .45f, p);
            }
        } else if (motifType == ToxiThemeEngine.Motif.CLAW || motifType == ToxiThemeEngine.Motif.XENO_HIVE) {
            for (int i = 0; i < 5; i++) {
                Path line = new Path();
                line.moveTo(w * .58f + i * unit * .34f, 0f);
                line.lineTo(w * .52f + i * unit * .30f, h * .5f);
                line.lineTo(w * .72f + i * unit * .24f, h);
                canvas.drawPath(line, p);
            }
        } else {
            p.setColor(Color.argb(50, Color.red(secondary), Color.green(secondary), Color.blue(secondary)));
            for (int i = 1; i <= 4; i++) canvas.drawCircle(w * .82f, h * .18f, unit * i * .52f, p);
        }
        canvas.restoreToCount(save);
    }

    private static TextView text(MainActivity a, String value, float size, int color, boolean medium) {
        TextView view = new TextView(a);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color == LIME ? ToxiVisualSystem.signalTextColor() : color);
        view.setTypeface(Typeface.create(ToxiVisualSystem.fontFamily(), medium ? Typeface.BOLD : Typeface.NORMAL));
        view.setIncludeFontPadding(false);
        return view;
    }

    private static TextView actionText(MainActivity a, String value, int color) {
        return text(a, value, 12, color, true);
    }

    static GradientDrawable navigationSurface() {
        syncPalette();
        // The dock has no backdrop, tint or enclosing border: wallpaper and scrolling
        // content remain visible through the entire navigation footprint on every theme.
        GradientDrawable glass = new GradientDrawable();
        glass.setColor(Color.TRANSPARENT);
        glass.setCornerRadius(ToxiVisualSystem.dp(25));
        return glass;
    }

    static GradientDrawable navigationHighlight() {
        syncPalette();
        GradientDrawable active = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{Color.argb(48, Color.red(LIME), Color.green(LIME), Color.blue(LIME)),
                        Color.argb(22, Color.red(ICE), Color.green(ICE), Color.blue(ICE))});
        active.setCornerRadius(ToxiVisualSystem.dp(18));
        active.setStroke(Math.max(1, ToxiVisualSystem.dp(1f)),
                Color.argb(190, Color.red(LIME), Color.green(LIME), Color.blue(LIME)));
        return active;
    }

    static Drawable navigationItemSurface() { syncPalette(); return new RippleDrawable(ColorStateList.valueOf(Color.argb(32, Color.red(TEXT), Color.green(TEXT), Color.blue(TEXT))), null, null); }

    private static GradientDrawable background(int color, int stroke, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(ToxiVisualSystem.dp(radius));
        d.setStroke(Math.max(1, ToxiVisualSystem.dp(1f)), stroke);
        return d;
    }

    private static LinearLayout.LayoutParams margins(MainActivity a, int width, int height, int left, int top, int right, int bottom) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(width, height);
        lp.setMargins(dp(a, left), dp(a, top), dp(a, right), dp(a, bottom));
        return lp;
    }

    static int dp(MainActivity a, float value) {
        // Layout dimensions are structural, not theme tokens. Keeping density conversion
        // independent of spacingScale locks Home geometry across all ten visual themes.
        return Math.round(value * a.getResources().getDisplayMetrics().density);
    }

    private static String formatSize(long bytes) {
        if (bytes < 1024L) return bytes + " B";
        String[] units = {"KB", "MB", "GB", "TB"};
        double value = bytes;
        int unit = -1;
        do { value /= 1024.0; unit++; } while (value >= 1024.0 && unit < units.length - 1);
        return String.format(java.util.Locale.ROOT, value >= 10 ? "%.0f %s" : "%.1f %s", value, units[unit]);
    }

    /** Compact geometric outline icon set used only by the NEBULA surfaces. */
    static final class Glyph extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final String name;
        private int tint;
        private final Path path = new Path();
        private final RectF rect = new RectF();

        Glyph(android.content.Context context, String name, int tint) {
            super(context);
            this.name = name;
            this.tint = tint;
            setLayerType(View.LAYER_TYPE_SOFTWARE, null);
            setFocusable(false);
        }

        void setTint(int color) { tint = color; invalidate(); }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float scale = Math.min(getWidth(), getHeight()) / 24f;
            if (scale <= 0f) return;
            canvas.save();
            canvas.translate((getWidth() - 24f * scale) / 2f, (getHeight() - 24f * scale) / 2f);
            canvas.scale(scale, scale);
            paint.setColor(tint);
            paint.setStrokeWidth(1.7f);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            paint.setStyle(Paint.Style.STROKE);
            switch (name) {
                case "search":
                case "file-search":
                    if (name.equals("file-search")) {
                        path.reset(); path.moveTo(4, 2.5f); path.lineTo(14, 2.5f); path.lineTo(18, 6.5f); path.lineTo(18, 11);
                        path.moveTo(14, 2.5f); path.lineTo(14, 7); path.lineTo(18, 7); canvas.drawPath(path, paint);
                        canvas.drawLine(4, 2.5f, 4, 20.5f, paint); canvas.drawLine(4, 20.5f, 11, 20.5f, paint);
                    }
                    canvas.drawCircle(name.equals("search") ? 10 : 13, name.equals("search") ? 10 : 13, 6.2f, paint);
                    canvas.drawLine(name.equals("search") ? 14.5f : 17.5f, name.equals("search") ? 14.5f : 17.5f, 21.5f, 21.5f, paint);
                    break;
                case "folder": case "folder-open":
                    path.reset(); path.moveTo(2.5f, 6); path.lineTo(9, 6); path.lineTo(11, 8.5f); path.lineTo(21.5f, 8.5f);
                    path.lineTo(19.5f, 19.5f); path.lineTo(4, 19.5f); path.close(); canvas.drawPath(path, paint);
                    if (name.equals("folder-open")) { canvas.drawLine(2.5f, 10, 21, 10, paint); canvas.drawLine(4, 19.5f, 7, 12.5f, paint); canvas.drawLine(7, 12.5f, 22, 12.5f, paint); }
                    break;
                case "images":
                    rect.set(2.5f, 3, 21.5f, 21); canvas.drawRoundRect(rect, 3, 3, paint);
                    canvas.drawCircle(15.5f, 8, 1.6f, paint);
                    path.reset(); path.moveTo(4, 18); path.lineTo(9, 12.5f); path.lineTo(12, 15.5f); path.lineTo(15, 12); path.lineTo(20, 18); canvas.drawPath(path, paint); break;
                case "clapperboard":
                    rect.set(2.5f, 7, 21.5f, 21); canvas.drawRoundRect(rect, 2, 2, paint);
                    path.reset(); path.moveTo(2.5f, 7); path.lineTo(20, 3); path.lineTo(22, 8); path.lineTo(3.5f, 12); path.close(); canvas.drawPath(path, paint);
                    canvas.drawLine(8, 5.7f, 10, 10.5f, paint); canvas.drawLine(14, 4.3f, 16, 9.2f, paint); break;
                case "audio-lines":
                    float[] heights = {7, 13, 18, 10, 15, 7, 12};
                    for (int i = 0; i < heights.length; i++) canvas.drawLine(3 + i * 3, 12 - heights[i] / 2, 3 + i * 3, 12 + heights[i] / 2, paint); break;
                case "files":
                    path.reset(); path.moveTo(5, 2.5f); path.lineTo(15, 2.5f); path.lineTo(20, 7.5f); path.lineTo(20, 21); path.lineTo(5, 21); path.close(); canvas.drawPath(path, paint);
                    canvas.drawLine(15, 2.5f, 15, 7.5f, paint); canvas.drawLine(15, 7.5f, 20, 7.5f, paint);
                    canvas.drawLine(8, 12, 17, 12, paint); canvas.drawLine(8, 16, 16, 16, paint); break;
                case "download":
                    canvas.drawLine(12, 2.5f, 12, 15, paint); path.reset(); path.moveTo(6.5f, 10); path.lineTo(12, 15.5f); path.lineTo(17.5f, 10); canvas.drawPath(path, paint);
                    canvas.drawLine(4, 18, 4, 21, paint); canvas.drawLine(4, 21, 20, 21, paint); canvas.drawLine(20, 21, 20, 18, paint); break;
                case "compare":
                    canvas.drawLine(3, 7, 20, 7, paint); path.reset(); path.moveTo(16, 3); path.lineTo(20, 7); path.lineTo(16, 11); canvas.drawPath(path, paint);
                    canvas.drawLine(21, 17, 4, 17, paint); path.reset(); path.moveTo(8, 13); path.lineTo(4, 17); path.lineTo(8, 21); canvas.drawPath(path, paint); break;
                case "binary":
                    paint.setStyle(Paint.Style.FILL); paint.setTypeface(Typeface.create("monospace", Typeface.BOLD)); paint.setTextSize(9); canvas.drawText("01", 2, 10, paint); canvas.drawText("10", 8, 20, paint); break;
                case "shield-check":
                    path.reset(); path.moveTo(12, 2.5f); path.lineTo(20, 5.5f); path.lineTo(19, 13); path.lineTo(16, 18); path.lineTo(12, 21.5f); path.lineTo(8, 18); path.lineTo(5, 13); path.lineTo(4, 5.5f); path.close(); canvas.drawPath(path, paint);
                    path.reset(); path.moveTo(8, 12); path.lineTo(11, 15); path.lineTo(16.5f, 9); canvas.drawPath(path, paint); break;
                case "archive":
                    rect.set(3, 8, 21, 21); canvas.drawRoundRect(rect, 2, 2, paint); rect.set(2, 3, 22, 8); canvas.drawRoundRect(rect, 1.5f, 1.5f, paint);
                    canvas.drawLine(9, 13, 15, 13, paint); canvas.drawLine(10, 16, 14, 16, paint); break;
                case "code":
                    path.reset(); path.moveTo(8.5f, 6); path.lineTo(3, 12); path.lineTo(8.5f, 18); canvas.drawPath(path, paint);
                    path.reset(); path.moveTo(15.5f, 6); path.lineTo(21, 12); path.lineTo(15.5f, 18); canvas.drawPath(path, paint);
                    canvas.drawLine(14, 4, 10, 20, paint); break;
                case "columns-2":
                    rect.set(2.5f, 3, 10.5f, 21); canvas.drawRoundRect(rect, 1.5f, 1.5f, paint);
                    rect.set(13.5f, 3, 21.5f, 21); canvas.drawRoundRect(rect, 1.5f, 1.5f, paint);
                    canvas.drawLine(12, 4, 12, 20, paint); break;
                case "languages":
                    canvas.drawCircle(12, 12, 9, paint);
                    canvas.drawOval(8, 3, 16, 21, paint);
                    canvas.drawLine(4, 9, 20, 9, paint);
                    canvas.drawLine(4, 15, 20, 15, paint); break;
                case "house":
                    path.reset(); path.moveTo(2.5f, 11); path.lineTo(12, 3); path.lineTo(21.5f, 11); path.moveTo(5, 9.5f); path.lineTo(5, 21); path.lineTo(19, 21); path.lineTo(19, 9.5f); path.moveTo(9.5f, 21); path.lineTo(9.5f, 14); path.lineTo(14.5f, 14); path.lineTo(14.5f, 21); canvas.drawPath(path, paint); break;
                case "grid":
                    for (int y = 0; y < 2; y++) for (int x = 0; x < 2; x++) { rect.set(3 + x * 10, 3 + y * 10, 11 + x * 10, 11 + y * 10); canvas.drawRoundRect(rect, 1.8f, 1.8f, paint); } break;
                case "settings":
                    canvas.drawCircle(12, 12, 4, paint); canvas.drawCircle(12, 12, 8, paint);
                    for (int i = 0; i < 8; i++) { double angle = Math.PI * i / 4; float x1 = 12 + (float)Math.cos(angle) * 9; float y1 = 12 + (float)Math.sin(angle) * 9; float x2 = 12 + (float)Math.cos(angle) * 11; float y2 = 12 + (float)Math.sin(angle) * 11; canvas.drawLine(x1, y1, x2, y2, paint); } break;
                default:
                    canvas.drawCircle(12, 12, 8, paint); canvas.drawCircle(12, 12, 2, paint); break;
            }
            canvas.restore();
        }
    }
}
