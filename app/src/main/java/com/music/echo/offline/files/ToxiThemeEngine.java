package com.music.echo.offline.files;

/** Runtime theme profiles contain visual identity tokens only; structural layout metrics are immutable. */
final class ToxiThemeEngine {
    enum Material { OCEAN_TITANIUM, CHAKRA_FORGED, BREATHING_STEEL, AURA_ALLOY, MILITARY_TITANIUM, HERO_ALLOY, CARTOON_GLASS, ORGANIC_TITANIUM, CYBER_FORGED, XENO_BIOLUMINESCENT }
    enum Motif { COMPASS, SPIRAL, FLOW, ORBIT, RAMPART, STAR_SHIELD, PLAYFUL_SWIRL, CLAW, ENERGON_CIRCUIT, XENO_HIVE }

    static final class Profile {
        final int index;
        final String identity;
        final Material material;
        final Motif motif;
        final float iconStroke, edgeStrength, highlightStrength, motionScale;

        Profile(int index, String identity, Material material, Motif motif,
                float iconStroke, float edgeStrength, float highlightStrength, float motionScale) {
            this.index = index;
            this.identity = identity;
            this.material = material;
            this.motif = motif;
            this.iconStroke = iconStroke;
            this.edgeStrength = edgeStrength;
            this.highlightStrength = highlightStrength;
            this.motionScale = motionScale;
        }
    }

    private static final Profile[] PROFILES = {
        new Profile(0, "Grand Voyage", Material.OCEAN_TITANIUM, Motif.COMPASS, 1.75f, .58f, .24f, 1.00f),
        new Profile(1, "Shinobi Spirit", Material.CHAKRA_FORGED, Motif.SPIRAL, 2.00f, .72f, .20f, .92f),
        new Profile(2, "Breathing Legends", Material.BREATHING_STEEL, Motif.FLOW, 1.82f, .68f, .28f, 1.08f),
        new Profile(3, "Ultra Instinct", Material.AURA_ALLOY, Motif.ORBIT, 1.90f, .62f, .34f, 1.18f),
        new Profile(4, "Titan Frontier", Material.MILITARY_TITANIUM, Motif.RAMPART, 1.96f, .82f, .16f, .86f),
        new Profile(5, "Earth's Mightiest", Material.HERO_ALLOY, Motif.STAR_SHIELD, 1.88f, .70f, .32f, 1.12f),
        new Profile(6, "Cartoon Chaos", Material.CARTOON_GLASS, Motif.PLAYFUL_SWIRL, 1.62f, .54f, .38f, 1.24f),
        new Profile(7, "Wild Earth", Material.ORGANIC_TITANIUM, Motif.CLAW, 1.78f, .66f, .26f, .96f),
        new Profile(8, "Cybertron", Material.CYBER_FORGED, Motif.ENERGON_CIRCUIT, 2.08f, .78f, .30f, 1.16f),
        new Profile(9, "Beyond Earth", Material.XENO_BIOLUMINESCENT, Motif.XENO_HIVE, 1.84f, .74f, .42f, 1.06f)
    };

    private static int activeIndex;
    private ToxiThemeEngine() { }

    static Profile profile() {
        return PROFILES[ToxiThemeSystem.normalize(activeIndex)];
    }

    static void activate(int index) {
        activeIndex = ToxiThemeSystem.normalize(index);
    }

    /** Structural corner dimensions are invariant across all ten visual themes. */
    static int radius(float baseDp) {
        return Math.max(4, Math.round(baseDp));
    }

    /** Display typography is fixed so theme changes cannot alter text metrics or layout. */
    static String headingTypeface() { return "sans-serif"; }

    /** Neutral high-legibility body face; theme character is carried by display typography. */
    static String bodyTypeface() { return "sans-serif"; }

    /** Monospaced face for paths, dates, sizes and compact technical metadata. */
    static String monoTypeface() { return "monospace"; }

    /** Layout spacing is a shared contract; themes may not scale or reposition content. */
    static float spacing(float baseDp) { return baseDp; }

    /** Keep interactive targets at least 48 dp while allowing larger profiles to grow. */
    static float touchTarget(float baseDp) {
        return Math.max(48f, baseDp);
    }

    static float iconStroke() { return profile().iconStroke; }

    static int edgeAlpha(int baseAlpha) {
        return Math.max(0, Math.min(255, Math.round(baseAlpha * profile().edgeStrength)));
    }

    static int highlightAlpha(int baseAlpha) {
        float strength = 0.65f + profile().highlightStrength;
        return Math.max(0, Math.min(255, Math.round(baseAlpha * strength)));
    }

    static long motionDuration(long baseMillis) {
        return Math.max(90L, Math.round(baseMillis * profile().motionScale));
    }

    static float motionDistance(float baseDp) { return baseDp * profile().motionScale; }
}
