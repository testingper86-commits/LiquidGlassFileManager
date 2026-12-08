package com.music.echo.offline.files;

/**
 * Pure Home layout metrics shared by the Android view layer and JVM regression tests.
 * Geometry depends only on available screen height, never on the selected visual theme.
 */
final class HomeLayoutMetrics {
    private HomeLayoutMetrics() { }

    static int homeCompactTier(int screenHeightDp) {
        if (screenHeightDp <= 680) return 2;
        if (screenHeightDp <= 780) return 1;
        return 0;
    }

    static int homeOuterVerticalPaddingDp(int screenHeightDp) {
        return homeCompactTier(screenHeightDp) == 2 ? 5 : homeCompactTier(screenHeightDp) == 1 ? 7 : 10;
    }

    static int homeHeaderVerticalPaddingDp(int screenHeightDp) {
        return homeCompactTier(screenHeightDp) == 2 ? 8 : homeCompactTier(screenHeightDp) == 1 ? 10 : 12;
    }

    static int homeHeaderBottomGapDp(int screenHeightDp) {
        return homeCompactTier(screenHeightDp) == 2 ? 6 : homeCompactTier(screenHeightDp) == 1 ? 9 : 12;
    }

    static int homeCategoryCardHeightDp(int screenHeightDp) {
        return homeCompactTier(screenHeightDp) == 2 ? 88 : homeCompactTier(screenHeightDp) == 1 ? 100 : 112;
    }

    static int homeCategoryContentPaddingDp(int screenHeightDp) {
        return homeCompactTier(screenHeightDp) == 2 ? 8 : homeCompactTier(screenHeightDp) == 1 ? 10 : 12;
    }

    static int homeCategoryIconSizeDp(int screenHeightDp) {
        return homeCompactTier(screenHeightDp) == 2 ? 38 : homeCompactTier(screenHeightDp) == 1 ? 42 : 46;
    }

    static int homeGridRowGapDp(int screenHeightDp) {
        return homeCompactTier(screenHeightDp) == 2 ? 6 : homeCompactTier(screenHeightDp) == 1 ? 8 : 10;
    }

    static int homeStoragePaddingDp(int screenHeightDp) {
        return homeCompactTier(screenHeightDp) == 2 ? 10 : homeCompactTier(screenHeightDp) == 1 ? 12 : 15;
    }

    static int homeStorageProgressTopGapDp(int screenHeightDp) {
        return homeCompactTier(screenHeightDp) == 2 ? 7 : homeCompactTier(screenHeightDp) == 1 ? 9 : 12;
    }

    static int homeStorageProgressBottomGapDp(int screenHeightDp) {
        return homeCompactTier(screenHeightDp) == 2 ? 5 : homeCompactTier(screenHeightDp) == 1 ? 7 : 9;
    }

    static int homeOtherCardHeightDp(int screenHeightDp) {
        return homeCompactTier(screenHeightDp) == 2 ? 48 : homeCompactTier(screenHeightDp) == 1 ? 52 : 58;
    }
}
