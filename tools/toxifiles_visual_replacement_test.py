#!/usr/bin/env python3
from pathlib import Path
import re
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
JAVA = ROOT / "app/src/main/java/com/music/echo/offline/files"
RES = ROOT / "app/src/main/res"
legacy_files = [
    "Ui.java", "Glyphs.java", "Rows.java", "ThemeCatalog.java", "OfflineToolUi.java",
    "GlowRing.java", "GradientRingView.java", "TouchGradientRingDrawable.java", "SquigglySeekBar.java",
]
for name in legacy_files:
    if (JAVA / name).exists():
        raise SystemExit(f"Legacy visual source remains: {name}")

legacy_tokens = ["Ui.", "Glyphs.", "Rows.", "ThemeCatalog.", "OfflineToolUi", "GlowRing.", "GradientRingView", "TouchGradientRingDrawable", "SquigglySeekBar"]
for source in JAVA.glob("*.java"):
    content = source.read_text(encoding="utf-8")
    for token in legacy_tokens:
        if token in content:
            raise SystemExit(f"Legacy visual reference {token!r} in {source.relative_to(ROOT)}")

required = [
    RES / "drawable/ic_toxifiles_notification.xml",
    RES / "drawable/toxifiles_splash.xml",
    RES / "drawable/toxifiles_splash_transparent.xml",
    RES / "drawable-nodpi/toxifiles_master_art.webp",
    RES / "values/themes.xml",
    RES / "values-v31/themes.xml",
]
for path in required:
    if not path.is_file() or path.stat().st_size == 0:
        raise SystemExit(f"Missing current visual resource: {path.relative_to(ROOT)}")

# Every anime theme must own four real Home category images.
category_themes = ("onepiece", "naruto", "demon", "dragonball", "aot", "marvel", "oggy", "animal", "transformers", "alien")
category_kinds = ("images", "videos", "audio", "documents")
for theme in category_themes:
    for kind in category_kinds:
        artwork = RES / "drawable-nodpi" / f"home_category_{theme}_{kind}.webp"
        if not artwork.is_file() or artwork.stat().st_size < 1000:
            raise SystemExit(f"Missing or invalid theme Home artwork: {artwork.relative_to(ROOT)}")
        data = artwork.read_bytes()
        if data[:4] != b"RIFF" or data[8:12] != b"WEBP":
            raise SystemExit(f"Theme Home artwork is not a valid WebP: {artwork.relative_to(ROOT)}")

manifest_root = ET.parse(ROOT / "app/src/main/AndroidManifest.xml").getroot()
android_ns = "{http://schemas.android.com/apk/res/android}"
application = manifest_root.find("application")
if application is None:
    raise SystemExit("Android manifest has no application element")
icon = application.get(android_ns + "icon")
round_icon = application.get(android_ns + "roundIcon")
if icon != "@drawable/toxifiles_master_art" or round_icon != "@drawable/toxifiles_master_art":
    raise SystemExit("Launcher manifest must use the current ToxiFiles master artwork")

checks = {
    "MainActivity.java": ["ToxiVisualSystem.surface", "ToxiFileRow"],
    "BrowserView.java": ["ToxiFileRow", "ToxiIcons", "buildGridRow"],
    "ViewerActivity.java": ["ToxiVisualSystem.initialize", "ToxiIcons", "ToxiProgressSeekBar"],
    "HtmlViewerActivity.java": ["ToxiVisualSystem.initialize", "ToxiIcons.REFRESH"],
    "AppLock.java": ["ToxiVisualSystem.booleanPreference"],
    "BackgroundAudioService.java": ["R.drawable.ic_toxifiles_notification"],
    "FileKinds.java": ["ToxiIcons.PDF", "ToxiIcons.TEXT"],
}
for filename, tokens in checks.items():
    content = (JAVA / filename).read_text(encoding="utf-8")
    for token in tokens:
        if token not in content:
            raise SystemExit(f"{filename} is missing new visual integration: {token}")

if (JAVA / "DynamicIslandView.java").exists():
    raise SystemExit("Dynamic Island implementation must remain removed")
for source in JAVA.glob("*.java"):
    content = source.read_text(encoding="utf-8")
    if "DynamicIslandView" in content or "dynamicIsland" in content:
        raise SystemExit(f"Dynamic Island runtime reference remains in {source.relative_to(ROOT)}")

theme = (JAVA / "ToxiThemeSystem.java").read_text(encoding="utf-8")
match = re.search(r'static final String\[\] NAMES = \{(.*?)\};', theme, re.S)
if not match or len(re.findall(r'"[^"]+"', match.group(1))) != 10:
    raise SystemExit("The new visual system must define exactly ten curated themes")
touch_engine = JAVA / "ToxiPowerTouchEngine.java"
visual_system = (JAVA / "ToxiVisualSystem.java").read_text(encoding="utf-8")
if not touch_engine.is_file() or "ToxiPowerTouchEngine.attach(view);" not in visual_system:
    raise SystemExit("Theme-aware touch engine is not integrated into shared interactive controls")
if "ToxiThemeEngine.activate(THEME_INDEX);" not in visual_system:
    raise SystemExit("Shared touch controls are not synchronized with the active theme profile")
for token in ["ACCENTS", "ACCENT_ENDS", "CANVAS", "SURFACES", "RAISED", "EDGES", "MUTED", "SOFT_ACCENTS"]:
    if token not in theme:
        raise SystemExit(f"Missing independent theme token group: {token}")

# The Theme Studio uses generated crests for all ten identities; the original
# five poster assets remain available to existing identity surfaces.
screen = (JAVA / "ThemeScreenController.java").read_text(encoding="utf-8")
for token in ["private static GradientDrawable themePoster(int index)", "private static String themeSigil(int index)",
              "new int[]{ToxiThemeSystem.SURFACES[i], ToxiThemeSystem.ACCENTS[i], ToxiThemeSystem.ACCENT_ENDS[i]}",
              "String[] sigils = {", "THEME COLLECTION  ·  10 WORLDS", "crest.setBackground(themePoster(i))"]:
    if token not in screen:
        raise SystemExit(f"Theme Studio generated crest implementation is missing: {token}")
for resource in ["theme_poster_onepiece", "theme_poster_naruto", "theme_poster_demon",
                 "theme_poster_dragonball", "theme_poster_aot"]:
    poster = RES / f"drawable-nodpi/{resource}.webp"
    if not poster.is_file() or poster.stat().st_size < 1000:
        raise SystemExit(f"Missing or invalid original theme poster: {poster.relative_to(ROOT)}")
    data = poster.read_bytes()
    if data[:4] != b"RIFF" or data[8:12] != b"WEBP":
        raise SystemExit(f"Original theme poster is not a real WebP: {poster.relative_to(ROOT)}")
# Full application-wide anime theme acceptance gate.
theme_engine = (JAVA / "ToxiThemeEngine.java").read_text(encoding="utf-8")
icons = (JAVA / "ToxiIcons.java").read_text(encoding="utf-8")
visual_system = (JAVA / "ToxiVisualSystem.java").read_text(encoding="utf-8")
main_activity = (JAVA / "MainActivity.java").read_text(encoding="utf-8")
navigation = (JAVA / "PrismNavigationDock.java").read_text(encoding="utf-8")
home = (JAVA / "NebulaHomeView.java").read_text(encoding="utf-8")
settings = (JAVA / "SettingsScreenController.java").read_text(encoding="utf-8")
browser = (JAVA / "BrowserView.java").read_text(encoding="utf-8")
identity_view = (JAVA / "ToxiThemeIdentityView.java").read_text(encoding="utf-8")
theme_test = (ROOT / "app/src/test/java/com/music/echo/offline/files/ToxiThemeSystemTest.java").read_text(encoding="utf-8")
# Every registered motif must reach its own visible vector drawing routine.
for motif, drawer in [("COMPASS", "drawCompass"), ("SPIRAL", "drawSpiral"),
                      ("FLOW", "drawFlow"), ("ORBIT", "drawOrbit"),
                      ("RAMPART", "drawRampart"), ("STAR_SHIELD", "drawStarShield"),
                      ("PLAYFUL_SWIRL", "drawPlayfulSwirl"), ("CLAW", "drawClaw"),
                      ("ENERGON_CIRCUIT", "drawEnergonCircuit"), ("XENO_HIVE", "drawXenoHive")]:
    if f"case {motif}: {drawer}(canvas); break;" not in identity_view or f"void {drawer}(Canvas canvas)" not in identity_view:
        raise SystemExit(f"Theme motif {motif} is not rendered by its dedicated vector identity")
if "switch (profile.motif)" not in icons or "profile.geometry" in icons or "cornerScale" in icons:
    raise SystemExit("Theme identity icon decoration must use fixed motif bounds, never theme-specific geometry")
for motif in ["COMPASS", "SPIRAL", "FLOW", "ORBIT", "RAMPART", "STAR_SHIELD", "PLAYFUL_SWIRL", "CLAW", "ENERGON_CIRCUIT", "XENO_HIVE"]:
    if f"case {motif}:" not in icons:
        raise SystemExit(f"Theme motif {motif} is missing from the fixed-geometry icon renderer")
if "static int radius(float baseDp)" not in theme_engine or "return Math.max(4, Math.round(baseDp));" not in theme_engine:
    raise SystemExit("Theme-specific corner scaling must not alter shared layout geometry")
if "profile().spacingScale" in theme_engine or "profile().cornerScale" in theme_engine or "profile().typeface" in theme_engine:
    raise SystemExit("Theme profiles must not override shared spacing, corner radii or typography")
if "return new float[]{radius, radius, radius, radius, radius, radius, radius, radius};" not in visual_system:
    raise SystemExit("All ten themes must share identical card and clipping corner geometry")
if "signalTextMeetsWcagAaOnEveryDarkAndLightThemeSurface" not in theme_test:
    raise SystemExit("Ten-theme WCAG AA signal-text regression coverage is missing")
if "ToxiThemeSystem.signalTextColor(THEME_INDEX, LIGHT_MODE)" not in visual_system:
    raise SystemExit("Shared visual runtime does not use the centralized contrast-safe signal token")

for token in ["Material", "Motif", "iconStroke", "edgeStrength", "highlightStrength", "motionScale", "static float spacing(float baseDp) { return baseDp; }", 'static String headingTypeface() { return "sans-serif"; }']:
    if token not in theme_engine:
        raise SystemExit(f"Theme engine is missing an independent profile mechanism: {token}")
for token in ["static boolean refresh(Context context)", "boolean changed = requestedIndex != THEME_INDEX",
               "PREFERENCES.getInt(", "applyWindowChrome(Window window, boolean edgeToEdge)",
               "styleDialog(dialog)", "fontFamily()", "ToxiPowerTouchEngine.attach(view);"]:
    if token not in visual_system:
        raise SystemExit(f"Shared visual runtime is missing required mechanism: {token}")
if "ToxiVisualSystem.refresh(this)" not in main_activity or "void recolor()" not in main_activity:
    raise SystemExit("MainActivity does not refresh persisted theme state and rebuild on resume")
if "ToxiVisualSystem.applyWindowChrome(getWindow(), true);" not in main_activity:
    raise SystemExit("MainActivity does not apply shared edge-to-edge system bar contrast")
if "getWindow().setStatusBarColor(Color.TRANSPARENT);" in main_activity or "getWindow().setNavigationBarColor(Color.TRANSPARENT);" in main_activity:
    raise SystemExit("MainActivity must route system bar setup through the shared window-chrome mechanism")
overlay_controller = (JAVA / "MainOverlayController.java").read_text(encoding="utf-8")
main_activity_for_overlay = (JAVA / "MainActivity.java").read_text(encoding="utf-8")
if "View[] screens;" not in main_activity_for_overlay or "activity.screens[" not in overlay_controller:
    raise SystemExit("Overlay controller must use MainActivity.screens")
if "activity.screenS[" in overlay_controller or "activity.screns[" in overlay_controller:
    raise SystemExit("Overlay controller contains an invalid screen-array reference")
if "int selectedTab = tab;" not in main_activity or "overlayController.refreshAppearance();" not in main_activity:
    raise SystemExit("Theme refresh must preserve the active tab and delegate active overlay restoration")
if "void refreshAppearance()" not in overlay_controller or "current.setVisibility(View.VISIBLE)" not in overlay_controller or "backgroundScreen.setVisibility(blur ? View.VISIBLE : View.INVISIBLE)" not in overlay_controller:
    raise SystemExit("Overlay manager must preserve blur, visibility and active overlay semantics during theme refresh")
for name in ["ViewerActivity.java", "HtmlViewerActivity.java"]:
    content = (JAVA / name).read_text(encoding="utf-8")
    if "ToxiVisualSystem.applyWindowChrome(getWindow(), true);" not in content or "ToxiVisualSystem.refresh(this);" not in content:
        raise SystemExit(f"{name} is missing shared edge-to-edge theme refresh")
for name in ["ToxiToolsActivity.java", "DeveloperStudioActivity.java"]:
    content = (JAVA / name).read_text(encoding="utf-8")
    if not re.search(r"ToxiVisualSystem\.applyWindowChrome\(getWindow\(\),\s*false\);", content):
        raise SystemExit(f"{name} is missing shared themed system bars")
if not all(token in navigation for token in ['"Home", "Files", "Tools", "Settings"', "recolor(", "navigationSurface()"]):
    raise SystemExit("The four original navigation destinations and theme-aware dock must remain")
for token in ["syncPalette()", "BACKGROUND = ToxiVisualSystem.CANVAS", "LIME = ToxiVisualSystem.ACCENT", "ICE = ToxiThemeSystem.ACCENT_ENDS"]:
    if token not in home:
        raise SystemExit(f"Home/Tools theme palette is missing: {token}")
# Each primary destination must render the active poster, not only recolor generic controls.
for filename, content, token in [
    ("NebulaHomeView.java", home, "new ThemeWallpaperDrawable(a)"),
    ("SettingsScreenController.java", settings, '"Settings", 24'),
    ("BrowserView.java", browser, "header.setBackground(ToxiVisualSystem.surface(24, true))"),
]:
    if token not in content:
        raise SystemExit(f"{filename} is missing its live anime identity surface")
for token in ["theme_poster_onepiece", "theme_poster_naruto", "theme_poster_demon",
              "theme_poster_dragonball", "theme_poster_aot", "void refresh()",
              "overlay.refresh()", "ToxiVisualSystem.THEME_NAMES[index]"]:
    if token not in identity_view:
        raise SystemExit(f"Shared anime identity surface is missing: {token}")
if "identityBanner" in browser or "ToxiThemeIdentityView.create" in browser:
    raise SystemExit("File lists must not insert a separate anime banner above the requested content")
if "SELECT WORLD" not in screen or "✓  SELECTED" not in screen:
    raise SystemExit("Theme Studio must expose explicit apply and selected states")
if "ImageView backdrop" in screen or "copyShade" in screen:
    raise SystemExit("Theme Studio must not render duplicate poster layers or ghosted artwork")
if "new ThemeWallpaperDrawable(a)" not in home or "categoryGlassSurface(accent)" not in home:
    raise SystemExit("Home must use full-page active-theme artwork and theme-adaptive premium glass cards")
if "Everything\\nin its element." in home or "A calm, precise view of the content on this device." in home:
    raise SystemExit("Home must not render the removed hero headline or descriptor")
for token in ["homeCompactTier(int screenHeightDp)", "homeCategoryCardHeightDp(int screenHeightDp)",
              "homeStoragePaddingDp(int screenHeightDp)", "homeOtherCardHeightDp(int screenHeightDp)",
              "homeCategoryIconSizeDp(a.getResources().getConfiguration().screenHeightDp)",
              "homeCategoryCardHeightDp(a.getResources().getConfiguration().screenHeightDp)"]:
    if token not in home:
        raise SystemExit(f"Single-screen Home responsive layout contract is missing: {token}")
if "homeDashboardFitsWithoutHeroCopyAndUsesThemeLockedResponsiveMetrics" not in theme_test:
    raise SystemExit("Ten-theme single-screen Home regression test is missing")
# All destinations must use the active theme artwork; section IDs cannot hard-code a franchise.
if "return new ThemeWallpaperDrawable(activity, themeArtwork());" not in home:
    raise SystemExit("Every section wallpaper must resolve from the currently selected theme")
if "switch (section)" in home[home.index("static Drawable sectionWallpaper"):home.index("private static int themeArtwork")]:
    raise SystemExit("Section wallpaper selection must not override the active theme")
# The wallpaper must be a single viewport-sized layer on the content root.
# Individual scroll containers must remain transparent; otherwise each screen crops
# its own poster and creates visible seams during navigation and overlay transitions.
if "content.setBackground(wallpaper(activity))" not in home:
    raise SystemExit("The shared content root must own the active theme wallpaper")
if "NebulaHomeView.applyThemeWallpapers(this);" not in main_activity:
    raise SystemExit("Theme changes must refresh the shared wallpaper root")
for token in [
    "homeScroll.setBackgroundColor(Color.TRANSPARENT)",
    "filesView.setBackgroundColor(Color.TRANSPARENT)",
    "toolsScroll.setBackgroundColor(Color.TRANSPARENT)",
    "settingsScroll.setBackgroundColor(Color.TRANSPARENT)",
    "themeScroll.setBackgroundColor(Color.TRANSPARENT)",
    "aboutScroll.setBackgroundColor(Color.TRANSPARENT)",
    "recycleScroll.setBackgroundColor(Color.TRANSPARENT)",
    "vaultScroll.setBackgroundColor(Color.TRANSPARENT)",
    "dupScroll.setBackgroundColor(Color.TRANSPARENT)",
    "favView.setBackgroundColor(Color.TRANSPARENT)",
    "listView.setBackgroundColor(Color.TRANSPARENT)",
]:
    if token not in home:
        raise SystemExit(f"Shared wallpaper architecture is missing transparent destination: {token}")
if "setBackground(sectionWallpaper(" in (home + main_activity + settings):
    raise SystemExit("A destination must not attach its own cropped wallpaper layer")
if "setBackground(NebulaHomeView.sectionWallpaper(" in settings:
    raise SystemExit("Settings must not render a separate poster crop")
if "setBackground(sectionWallpaper(a, 2))" in home:
    raise SystemExit("Tools must not render a separate poster crop")
# All ten themes own four real, distinct WebP covers. Fallback drawing remains available
# only as a defensive path; it is not the normal artwork source for any curated theme.
for theme_slug in category_themes:
    for category_kind in category_kinds:
        artwork = RES / "drawable-nodpi" / f"home_category_{theme_slug}_{category_kind}.webp"
        if not artwork.is_file() or artwork.stat().st_size < 1000:
            raise SystemExit(f"Missing curated category artwork: {artwork.relative_to(ROOT)}")
if len(re.findall(r'"[^"]+"', match.group(1))) != 10:
    raise SystemExit("All ten theme identities must remain registered")

if "themeScroll.setBackgroundColor(Color.TRANSPARENT)" not in main_activity:
    raise SystemExit("Theme Studio must reveal the shared wallpaper instead of painting an opaque backdrop")
if "activity.settings.setBackground(NebulaHomeView.wallpaper(activity))" in settings:
    raise SystemExit("Settings must preserve the unified active-theme wallpaper")
if "overlay.setBackgroundColor(Color.argb(alpha" in overlay_controller or "current.setBackgroundColor(Color.argb" in overlay_controller:
    raise SystemExit("Overlay manager must preserve section-specific character wallpapers")
for token in ["content.setPadding(contentLeftInset + railInset, 0, contentRightInset, 0)", "PrismNavigationDock.contentBottomInset(this)", "navigationController.isDockVisible()", "navigationController.isImeVisible()", "scroll.setClipToPadding(true)", "scroll.setOverScrollMode(View.OVER_SCROLL_NEVER)"]:
    if token not in main_activity:
        raise SystemExit(f"Overlay safe-area layout is missing: {token}")
for token in ["categoryCard(a, names[index]", "Visual library", "Motion library", "Sound library",
              "File library", "addOtherQuickAccess(a, host)", "Other sections", "APK files · System apps · Downloads · Other files",
              "themeCategoryArtworks(ToxiVisualSystem.THEME_INDEX)", "home_category_onepiece_images", "home_category_naruto_images",
              "home_category_demon_images", "home_category_dragonball_images", "home_category_aot_images",
              "setCategoryArtwork(a, artwork, artworkResource)", "BitmapFactory.Options bounds", "bounds.inJustDecodeBounds = true", "decode.inSampleSize = sample",
              "ImageView.ScaleType.CENTER_CROP", "artwork.setAlpha(1f)", "setAdjustViewBounds(false)",
              "05 CHANNELS", "\"Audio\"", "int categoryCardHeight = dp(a, homeCategoryCardHeightDp(a.getResources().getConfiguration().screenHeightDp))",
              "rowItems == 1 ? -1 : 0, categoryCardHeight",
              "a.homeScroll.post(() -> a.homeScroll.scrollTo(0, previousScrollY))"]:
    if token not in home:
        raise SystemExit(f"Reference homepage composition is missing: {token}")
if "a.openCategory(index)" not in home or "addStorage(a, host)" not in home:
    raise SystemExit("Home category actions and live storage overview must remain wired")
if "shadeDrawable" in home or "artwork.setAlpha(0.24f)" in home:
    raise SystemExit("Poster and category artwork must not be darkened by foreground scrims")
if "return themeArtwork();" not in home[home.index("private static int themeWallpaperArtwork"):home.index("static final class ThemeWallpaperDrawable")]:
    raise SystemExit("The active portrait theme poster must be the wallpaper source")
if "poster.setScaleType(ImageView.ScaleType.FIT_CENTER)" not in screen or "Gravity.END | Gravity.CENTER_VERTICAL" not in screen or "posterWidth + ToxiVisualSystem.dp(18)" not in screen:
    raise SystemExit("Theme posters must remain complete, undistorted portrait covers beside their names")
if "float coverScale = Math.max(bounds.width() / (float) bitmap.getWidth()," not in home:
    raise SystemExit("Active theme wallpaper must cover the complete screen bounds")
if "ImageView.ScaleType.CENTER_CROP" not in home or "poster.setScaleType(ImageView.ScaleType.FIT_CENTER)" not in screen:
    raise SystemExit("Theme and category artwork must preserve the complete source aspect ratio")
if "ToxiThemeIdentityView.create(a, 248" in home:
    raise SystemExit("Home must not reserve a separate anime identity banner")
if "ToxiThemeIdentityView.create(a, 196" in home or '"Tools", 24' not in home:
    raise SystemExit("Tools must use the compact shared page header without a separate identity banner")
creator_profile = (JAVA / "AboutScreenBuilder.java").read_text(encoding="utf-8")
if "CHANDU" not in creator_profile or "DOMINATORS" in creator_profile or "R.drawable.chandu_profile" not in creator_profile:
    raise SystemExit("Creator profile must use CHANDU, the supplied profile photo, and remove the legacy DOMINATORS identity")
for token in ["A practical problem-solver with a creative mindset.", "JavaScript", "C/C++", "ToxiFiles", "© 2026 CHANDU", "CONNECT", "Intent.ACTION_VIEW"]:
    if token not in creator_profile:
        raise SystemExit(f"Approved About screen content or functional contact behavior is missing: {token}")
if any(token in creator_profile for token in ["NovaBoard", "CodeNest", "Anime Watcher", "Trader", "DOMINATORS"]):
    raise SystemExit("About screen must not contain unrelated projects, interests or legacy branding")
if "private final int fixedHeightPx" not in identity_view or "setMeasuredDimension(measuredWidth, measuredHeight)" not in identity_view:
    raise SystemExit("Anime identity poster must be constrained to its designed banner height in wrap-content screens")
if "systemInsetDimension(\"status_bar_height\")" not in main_activity or "systemInsetDimension(\"navigation_bar_height\")" not in main_activity:
    raise SystemExit("First-frame system-bar safe-area fallback is missing")
if "scroll.setClipToPadding(true)" not in main_activity.split("private void applyScrollOverlayInsets", 1)[0]:
    raise SystemExit("Every vertical destination must use the shared clipped safe viewport")
if "scroll.setClipToPadding(true)" not in main_activity.split("private void configureVerticalScroll", 1)[1].split("private void applyScrollOverlayInsets", 1)[0]:
    raise SystemExit("Vertical scroll configuration must enforce dock-safe clipping")
if "scroll.setClipToPadding(false)" in main_activity.split("private void applyScrollOverlayInsets", 1)[1].split("void applyInsets", 1)[0]:
    raise SystemExit("Shared inset updates must preserve each section's configured clipping policy")
if "lv.setClipToPadding(false)" not in browser or "bottomClearance + ToxiVisualSystem.dp(8)" not in browser:
    raise SystemExit("File rows must draw under the transparent dock and retain scroll clearance")
if "glass.setColor(Color.TRANSPARENT)" not in home or "surface.setElevation(0f)" not in navigation:
    raise SystemExit("Navigation dock surface must remain visually transparent")
if "PrismNavigationDock.contentStartInset(this)" not in main_activity or "static int contentStartInset(MainActivity activity)" not in navigation:
    raise SystemExit("Expanded navigation rail must reserve its own non-overlapping content edge")
if "activity.applyInsets();" not in (JAVA / "MainNavigationController.java").read_text(encoding="utf-8"):
    raise SystemExit("Dock visibility changes must immediately resize the active content viewport")
if "content.setPadding(contentLeftInset + railInset, 0, contentRightInset, 0)" not in main_activity or "applyScrollOverlayInsets(homeScroll, bottomClearance)" not in main_activity or "setPadding(0, ToxiVisualSystem.TOP_INSET, 0, 0)" not in browser or "a.applyInsets();" not in home.split("static void buildHome", 1)[1].split("private static int[] themeCategoryArtworks", 1)[0] or "homeScroll.setClipToPadding(true)" in home or "float compact" in home or "dp(a, categoryCardHeight)" in home:
    raise SystemExit("All destinations must use full-height edge-to-edge scrolling with independent top and dock clearance")
theme_screen = (JAVA / "ThemeScreenController.java").read_text(encoding="utf-8")
for token in ["ToxiVisualSystem.THEME_NAMES", "ToxiVisualSystem.applyTheme", "activity.recolor()"]:
    if token not in theme_screen and token not in settings:
        raise SystemExit(f"Theme Studio and Settings must support live theme selection: {token}")
for token in ["activeProfileCanBeSwitchedAndRestoredWithoutStaleTokens", "eachThemeHasDistinctAccentAndChromeIdentity"]:
    if token not in theme_test:
        raise SystemExit(f"Theme unit regression test missing: {token}")
if "ToxiVisualSystem.refresh(this);" not in main_activity:
    raise SystemExit("Main screen must reload persisted appearance state after returning to foreground")
# Grand Voyage must render its own nautical chart language, not only reuse the shared palette.
for token in ["drawGrandVoyagePattern", "DashPathEffect", "Eight-point compass rose",
              "drawGrandVoyagePattern(canvas, width, height, step)"]:
    if token not in main_activity:
        raise SystemExit(f"Grand Voyage is missing its nautical chart treatment: {token}")

print("ToxiFiles visual replacement audit passed: ten themes, five curated WebP posters, five generated theme identities, shared live theme runtime, edge-to-edge system bar contract, all primary activities, metallic home/tools surfaces, four-tab navigation and the Grand Voyage chart motif.")


tools_view = (JAVA / "NebulaHomeView.java").read_text(encoding="utf-8")
if "toolPrimaryTextColor()" not in tools_view or "toolSecondaryTextColor()" not in tools_view:
    raise SystemExit("Tools text must use stable light/dark foreground tokens")
if "ToxiVisualSystem.signalTextColor()" not in tools_view or "toolInfoSurface()" not in tools_view:
    raise SystemExit("Tools icons and wallpaper-facing labels must use contrast-safe surfaces")
if "0xF21A2A3B" not in tools_view or "0xF2F7FAFD" not in tools_view:
    raise SystemExit("Tools cards must retain a stable high-opacity glass surface on every wallpaper")
if "dp(a, 148)" not in tools_view or "dp(a, 24)" not in tools_view:
    raise SystemExit("Tools cards must share the readable fixed card height and trailing content clearance")
if "applyScrollOverlayInsets(toolsScroll, bottomClearance + NebulaHomeView.dp(this, 20))" not in main_activity:
    raise SystemExit("Tools must reserve additional dock clearance for its final full-width card")

# Dock and overlay safe-area regression contracts.
main_activity_source = (JAVA / "MainActivity.java").read_text(encoding="utf-8")
dock_source = (JAVA / "PrismNavigationDock.java").read_text(encoding="utf-8")
if "content.setPadding(contentLeftInset + railInset, 0, contentRightInset, 0)" not in main_activity_source or "ToxiVisualSystem.BOTTOM_INSET + ToxiVisualSystem.dp(12)" not in main_activity_source or "applyScrollOverlayInsets(aboutScroll, bottomClearance)" not in main_activity_source:
    raise SystemExit("Every screen and overlay must reserve the correct system-safe content viewport")
if ".withEndAction(() ->" not in dock_source or "if (!imeVisible && surface.getVisibility() == View.VISIBLE)" not in dock_source:
    raise SystemExit("Dock must reset its translated state after the IME hide animation")

# Theme selection must reactivate its selected palette before any view tree is rebuilt.
main_activity_theme_source = (JAVA / "MainActivity.java").read_text(encoding="utf-8")
recolor_start = main_activity_theme_source.index("    void recolor() {")
recolor_body = main_activity_theme_source[recolor_start:recolor_start + 900]
if "ToxiVisualSystem.applyTheme(ToxiVisualSystem.THEME_INDEX, false);" not in recolor_body:
    raise SystemExit("Theme recolor must reactivate the selected palette before rebuilding views")
