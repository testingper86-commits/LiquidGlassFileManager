package com.music.echo.offline.files;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public final class ToxiThemeSystemTest {
    @Test public void homeDashboardFitsWithoutHeroCopyAndUsesThemeLockedResponsiveMetrics() {
        assertEquals("The large-screen layout retains the original card geometry", 112,
                HomeLayoutMetrics.homeCategoryCardHeightDp(900));
        assertEquals("Medium screens use compact category cards", 100,
                HomeLayoutMetrics.homeCategoryCardHeightDp(760));
        assertEquals("Short screens use the compact category layout", 88,
                HomeLayoutMetrics.homeCategoryCardHeightDp(640));
        assertEquals(58, HomeLayoutMetrics.homeOtherCardHeightDp(900));
        assertEquals(52, HomeLayoutMetrics.homeOtherCardHeightDp(760));
        assertEquals(48, HomeLayoutMetrics.homeOtherCardHeightDp(640));
        int[] categoryHeights = new int[10];
        int[] storagePaddings = new int[10];
        for (int theme = 0; theme < 10; theme++) {
            ToxiThemeEngine.activate(theme);
            categoryHeights[theme] = HomeLayoutMetrics.homeCategoryCardHeightDp(640);
            storagePaddings[theme] = HomeLayoutMetrics.homeStoragePaddingDp(640);
        }
        for (int theme = 1; theme < 10; theme++) {
            assertEquals("Home card height must not vary by theme", categoryHeights[0], categoryHeights[theme]);
            assertEquals("Home storage spacing must not vary by theme", storagePaddings[0], storagePaddings[theme]);
        }
        assertEquals(2, HomeLayoutMetrics.homeCompactTier(640));
        assertEquals(1, HomeLayoutMetrics.homeCompactTier(760));
        assertEquals(0, HomeLayoutMetrics.homeCompactTier(900));
        ToxiThemeEngine.activate(0);
    }

    @Test public void exposesAllTenRequestedThemeIdentitiesInOrder() {
        assertEquals(10, ToxiThemeSystem.NAMES.length);
        assertEquals("One Piece · Grand Voyage", ToxiThemeSystem.NAMES[0]);
        assertEquals("Naruto · Shinobi Spirit", ToxiThemeSystem.NAMES[1]);
        assertEquals("Demon Slayer · Breathing Legends", ToxiThemeSystem.NAMES[2]);
        assertEquals("Dragon Ball · Ultra Instinct", ToxiThemeSystem.NAMES[3]);
        assertEquals("Attack on Titan · Titan Frontier", ToxiThemeSystem.NAMES[4]);
        assertEquals("Marvel Avengers · Earth's Mightiest", ToxiThemeSystem.NAMES[5]);
        assertEquals("Oggy · Cartoon Chaos", ToxiThemeSystem.NAMES[6]);
        assertEquals("Animal Kingdom · Wild Earth", ToxiThemeSystem.NAMES[7]);
        assertEquals("Transformers · Cybertron", ToxiThemeSystem.NAMES[8]);
        assertEquals("Alien Worlds · Beyond Earth", ToxiThemeSystem.NAMES[9]);
        assertEquals(10, ToxiThemeSystem.DESCRIPTIONS.length);
        assertEquals(10, new java.util.HashSet<>(java.util.Arrays.asList(ToxiThemeSystem.NAMES)).size());
    }

    @Test public void everyThemeHasDistinctDarkLightAndMetallicGlassTokens() {
        assertTrue(ToxiThemeSystem.hasIndependentTokens());
        for (int i = 0; i < 10; i++) {
            assertFalse(ToxiThemeSystem.CANVAS[i] == ToxiThemeSystem.SURFACES[i]);
            assertFalse(ToxiThemeSystem.SURFACES[i] == ToxiThemeSystem.RAISED[i]);
            assertFalse(ToxiThemeSystem.ACCENTS[i] == ToxiThemeSystem.ACCENT_ENDS[i]);
            assertFalse(ToxiThemeSystem.LIGHT_CANVAS[i] == ToxiThemeSystem.LIGHT_SURFACES[i]);
            assertTrue(ToxiThemeSystem.CHROME[i] != ToxiThemeSystem.ACCENTS[i]);
        }
    }

    @Test public void eachThemeProfileKeepsItsOwnMaterialMotifAndMotion() {
        java.util.HashSet<ToxiThemeEngine.Material> materials = new java.util.HashSet<>();
        java.util.HashSet<ToxiThemeEngine.Motif> motifs = new java.util.HashSet<>();
        java.util.Set<Float> strokes = new java.util.HashSet<>();
        java.util.Set<Long> durations = new java.util.HashSet<>();
        for (int i = 0; i < 10; i++) {
            ToxiThemeEngine.activate(i);
            ToxiThemeEngine.Profile profile = ToxiThemeEngine.profile();
            assertEquals(i, profile.index);
            materials.add(profile.material);
            motifs.add(profile.motif);
            strokes.add(profile.iconStroke);
            durations.add(ToxiThemeEngine.motionDuration(200));
            assertEquals("Every theme must share one heading typeface", "sans-serif",
                    ToxiThemeEngine.headingTypeface());
            assertTrue(ToxiThemeEngine.radius(16) >= 4);
            assertTrue(ToxiThemeEngine.iconStroke() > 0f);
            assertTrue(ToxiThemeEngine.edgeAlpha(180) >= 0);
            assertTrue(ToxiThemeEngine.edgeAlpha(180) <= 255);
            assertTrue(ToxiThemeEngine.highlightAlpha(120) >= 0);
            assertTrue(ToxiThemeEngine.highlightAlpha(120) <= 255);
            assertTrue(ToxiThemeEngine.motionDuration(200) >= 90);
            assertTrue(ToxiThemeEngine.motionDistance(10) > 0f);
            assertTrue(ToxiThemeEngine.touchTarget(32) >= 48f);
            assertTrue(ToxiThemeEngine.touchTarget(56) >= 56f);
        }
        assertEquals(10, materials.size());
        assertEquals(10, motifs.size());
        assertTrue(strokes.size() >= 3);
        assertTrue(durations.size() >= 3);
        ToxiThemeEngine.activate(0);
    }

    @Test public void allTenThemesKeepLayoutGeometryLockedWhileVisualTokensRemainDistinct() {
        java.util.Set<Integer> radii = new java.util.HashSet<>();
        java.util.Set<Float> spacing = new java.util.HashSet<>();
        java.util.Set<Float> touchTargets = new java.util.HashSet<>();
        java.util.Set<Float> strokes = new java.util.HashSet<>();
        java.util.Set<Float> edges = new java.util.HashSet<>();
        java.util.Set<Float> highlights = new java.util.HashSet<>();
        java.util.Set<Long> durations = new java.util.HashSet<>();
        float previousDensity = ToxiVisualSystem.D;
        ToxiVisualSystem.D = 1f;
        java.util.Set<String> silhouettes = new java.util.HashSet<>();
        for (int i = 0; i < ToxiThemeSystem.NAMES.length; i++) {
            ToxiThemeEngine.activate(i);
            radii.add(ToxiThemeEngine.radius(16));
            spacing.add(ToxiThemeEngine.spacing(12f));
            touchTargets.add(ToxiThemeEngine.touchTarget(48f));
            strokes.add(ToxiThemeEngine.iconStroke());
            edges.add((float) ToxiThemeEngine.edgeAlpha(200));
            highlights.add((float) ToxiThemeEngine.highlightAlpha(120));
            durations.add(ToxiThemeEngine.motionDuration(200));
            silhouettes.add(java.util.Arrays.toString(ToxiVisualSystem.profileCornerRadii(18f)));
        }
        assertEquals("Corner radius must be identical across all themes", 1, radii.size());
        assertEquals("Layout spacing must be identical across all themes", 1, spacing.size());
        assertEquals("Touch target dimensions must be identical across all themes", 1, touchTargets.size());
        assertEquals("Clipping silhouettes must be identical across all themes", 1, silhouettes.size());
        assertTrue("Theme icon strokes retain visual identity", strokes.size() >= 3);
        assertEquals("Theme edge treatments retain visual identity", 10, edges.size());
        assertEquals("Theme highlight treatments retain visual identity", 10, highlights.size());
        assertEquals("Theme motion treatments retain visual identity", 10, durations.size());
        ToxiThemeEngine.activate(0);
        ToxiVisualSystem.D = previousDensity;
    }


    @Test public void themeEngineNormalizesInvalidSavedIndexes() {
        ToxiThemeEngine.activate(-10);
        assertEquals(0, ToxiThemeEngine.profile().index);
        ToxiThemeEngine.activate(100);
        assertEquals(9, ToxiThemeEngine.profile().index);
    }

    @Test public void activeProfileCanBeSwitchedAndRestoredWithoutStaleTokens() {
        for (int i = 0; i < ToxiThemeSystem.NAMES.length; i++) {
            ToxiThemeEngine.activate(i);
            assertEquals(i, ToxiThemeEngine.profile().index);
            assertEquals(ToxiThemeSystem.NAMES.length, ToxiThemeSystem.ACCENTS.length);
            assertEquals(ToxiThemeSystem.NAMES.length, ToxiThemeSystem.CHROME.length);
            assertEquals(ToxiThemeSystem.NAMES.length, ToxiThemeSystem.ACCENT_ENDS.length);
            assertEquals(ToxiThemeSystem.NAMES.length, ToxiThemeSystem.LIGHT_CANVAS.length);
            assertEquals(ToxiThemeSystem.NAMES.length, ToxiThemeSystem.LIGHT_SURFACES.length);
        }
        ToxiThemeEngine.activate(0);
        assertEquals(0, ToxiThemeEngine.profile().index);
    }

    @Test public void persistedThemeSurvivesFreshEngineRestorationAndRebuildsPalette() {
        final java.util.Map<String, Integer> durable = new java.util.HashMap<>();
        ToxiThemePersistence.Store writer = new ToxiThemePersistence.Store() {
            @Override public int readTheme() { return durable.containsKey("theme") ? durable.get("theme") : 0; }
            @Override public void writeTheme(int index) { durable.put("theme", index); }
        };
        for (int i = 0; i < ToxiThemeSystem.NAMES.length; i++) {
            assertEquals(i, ToxiThemePersistence.save(writer, i));
            ToxiThemeEngine.activate(0); // Simulate a newly created runtime after process recreation.
            ToxiThemePersistence.Store reader = new ToxiThemePersistence.Store() {
                @Override public int readTheme() { return durable.containsKey("theme") ? durable.get("theme") : 0; }
                @Override public void writeTheme(int index) { durable.put("theme", index); }
            };
            assertEquals(i, ToxiThemePersistence.restore(reader));
            assertEquals(i, ToxiThemeEngine.profile().index);
            assertEquals(ToxiThemeSystem.ACCENTS[i], ToxiThemeSystem.ACCENTS[ToxiThemeEngine.profile().index]);
            assertEquals(ToxiThemeSystem.CANVAS[i], ToxiThemeSystem.CANVAS[ToxiThemeEngine.profile().index]);
        }
        ToxiThemeEngine.activate(0);
    }

    @Test public void persistedThemeRestorationUsesSafeDefaultAndClampsCorruptValues() {
        final int[] stored = {Integer.MIN_VALUE};
        ToxiThemePersistence.Store store = new ToxiThemePersistence.Store() {
            @Override public int readTheme() { return stored[0]; }
            @Override public void writeTheme(int index) { stored[0] = index; }
        };
        assertEquals(0, ToxiThemePersistence.restore(null));
        assertEquals(0, ToxiThemePersistence.restore(store));
        stored[0] = Integer.MAX_VALUE;
        assertEquals(ToxiThemeSystem.NAMES.length - 1, ToxiThemePersistence.restore(store));
        ToxiThemeEngine.activate(0);
    }

    @Test public void eachThemeHasDistinctAccentAndChromeIdentity() {
        java.util.HashSet<Integer> pairs = new java.util.HashSet<>();
        for (int i = 0; i < 10; i++) {
            assertFalse(ToxiThemeSystem.ACCENTS[i] == ToxiThemeSystem.CHROME[i]);
            assertFalse(ToxiThemeSystem.ACCENT_ENDS[i] == ToxiThemeSystem.CHROME[i]);
            assertTrue(ToxiThemeSystem.SOFT_ACCENTS[i] != ToxiThemeSystem.CANVAS[i]);
            assertTrue(ToxiThemeSystem.LIGHT_EDGES[i] != ToxiThemeSystem.LIGHT_CANVAS[i]);
            pairs.add(ToxiThemeSystem.ACCENTS[i] ^ ToxiThemeSystem.CHROME[i]);
        }
        assertEquals(10, pairs.size());
    }

    @Test public void approvedCanvaPaletteAnchorsAreAppliedToMatchingThemes() {
        assertEquals(0xFFF04D5E, ToxiThemeSystem.ACCENTS[2]);
        assertEquals(0xFFB9A9FF, ToxiThemeSystem.ACCENT_ENDS[2]);
        assertEquals(0xFF000810, ToxiThemeSystem.CANVAS[2]);
        assertEquals(0xFF241827, ToxiThemeSystem.SURFACES[2]);
        assertEquals(0xFF59C7FF, ToxiThemeSystem.ACCENTS[3]);
        assertEquals(0xFF8D7CFF, ToxiThemeSystem.ACCENT_ENDS[3]);
        assertEquals(0xFF111C31, ToxiThemeSystem.SURFACES[3]);
        assertEquals(0xFFE43757, ToxiThemeSystem.ACCENTS[4]);
        assertEquals(0xFFF2B64B, ToxiThemeSystem.ACCENT_ENDS[4]);
        assertEquals(0xFF050810, ToxiThemeSystem.CANVAS[4]);
        assertEquals(0xFF202832, ToxiThemeSystem.SURFACES[4]);
    }

    @Test public void typographyRolesMatchTheApprovedThemeDirections() {
        ToxiThemeEngine.activate(0);
        assertEquals("sans-serif", ToxiThemeEngine.headingTypeface());
        ToxiThemeEngine.activate(1);
        assertEquals("sans-serif", ToxiThemeEngine.headingTypeface());
        ToxiThemeEngine.activate(2);
        assertEquals("sans-serif", ToxiThemeEngine.headingTypeface());
        ToxiThemeEngine.activate(3);
        assertEquals("sans-serif", ToxiThemeEngine.headingTypeface());
        ToxiThemeEngine.activate(4);
        assertEquals("sans-serif", ToxiThemeEngine.headingTypeface());
        assertEquals("sans-serif", ToxiThemeEngine.bodyTypeface());
        assertEquals("monospace", ToxiThemeEngine.monoTypeface());
        ToxiThemeEngine.activate(0);
    }

    @Test public void signalTextMeetsWcagAaOnEveryDarkAndLightThemeSurface() {
        for (int i = 0; i < ToxiThemeSystem.NAMES.length; i++) {
            int darkSignal = ToxiThemeSystem.signalTextColor(i, false);
            assertTrue("Dark signal text must meet WCAG AA on normal surface for theme " + i,
                    ToxiThemeSystem.contrastRatio(darkSignal, ToxiThemeSystem.SURFACES[i]) >= 4.5f);
            assertTrue("Dark signal text must meet WCAG AA on raised surface for theme " + i,
                    ToxiThemeSystem.contrastRatio(darkSignal, ToxiThemeSystem.RAISED[i]) >= 4.5f);
            int lightSignal = ToxiThemeSystem.signalTextColor(i, true);
            assertTrue("Light signal text must meet WCAG AA on light canvas for theme " + i,
                    ToxiThemeSystem.contrastRatio(lightSignal, ToxiThemeSystem.LIGHT_CANVAS[i]) >= 4.5f);
            assertTrue("Light signal text must meet WCAG AA on light surface for theme " + i,
                    ToxiThemeSystem.contrastRatio(lightSignal, ToxiThemeSystem.LIGHT_SURFACES[i]) >= 4.5f);
            assertTrue("Light signal text must meet WCAG AA on raised surface for theme " + i,
                    ToxiThemeSystem.contrastRatio(lightSignal, ToxiThemeSystem.LIGHT_RAISED[i]) >= 4.5f);
        }
    }

    @Test public void themeIndexIsSafelyBoundedForSavedPreferenceMigration() {
        assertEquals(0, ToxiThemeSystem.normalize(-1));
        assertEquals(0, ToxiThemeSystem.normalize(0));
        assertEquals(4, ToxiThemeSystem.normalize(4));
        assertEquals(5, ToxiThemeSystem.normalize(5));
        assertEquals(9, ToxiThemeSystem.normalize(99));
    }
}
