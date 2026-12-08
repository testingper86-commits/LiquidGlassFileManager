package com.music.echo.offline.files;

import com.music.echo.offline.R;


import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.view.ViewGroup;
import java.util.ArrayList;
import java.util.List;

final class SettingsScreenController {
    private final MainActivity activity;

    SettingsScreenController(MainActivity activity) {
        if (activity == null) throw new IllegalArgumentException("activity must not be null");
        this.activity = activity;
    }

    void build() {
        activity.settings.removeAllViews();
        activity.settingsScroll.setBackgroundColor(android.graphics.Color.TRANSPARENT);
        activity.settings.setBackgroundColor(android.graphics.Color.TRANSPARENT);
        LinearLayout settingsHeader = new LinearLayout(activity);
        settingsHeader.setGravity(android.view.Gravity.CENTER_VERTICAL);
        settingsHeader.setPadding(ToxiVisualSystem.dp(16), ToxiVisualSystem.dp(6),
                ToxiVisualSystem.dp(12), ToxiVisualSystem.dp(6));
        settingsHeader.setBackground(ToxiVisualSystem.surface(24, true));
        LinearLayout settingsIdentity = new LinearLayout(activity);
        settingsIdentity.setOrientation(LinearLayout.VERTICAL);
        TextView t = ToxiVisualSystem.text(activity, "Settings", 24,
                ToxiVisualSystem.TEXT_PRIMARY, true);
        t.setSingleLine(true);
        settingsIdentity.addView(t, new LinearLayout.LayoutParams(-1, -2));
        settingsHeader.addView(settingsIdentity, new LinearLayout.LayoutParams(0, -2, 1f));
        activity.settings.addView(settingsHeader,
                activity.lpm(-1, -2, 14, 8, 14, 16));
        t.setOnClickListener(v -> {
            int taps = ToxiVisualSystem.PREFERENCES.getInt("developer_unlock_taps", 0) + 1;
            if (taps >= 7) {
                ToxiVisualSystem.PREFERENCES.edit().putBoolean("developer_options_unlocked", true).putInt("developer_unlock_taps", 0).apply();
                ToxiVisualSystem.toast(activity, "Developer options unlocked");
                activity.buildSettings();
            } else {
                ToxiVisualSystem.PREFERENCES.edit().putInt("developer_unlock_taps", taps).apply();
                if (taps >= 4) ToxiVisualSystem.toast(activity, (7 - taps) + " more taps to unlock developer options");
            }
        });
        activity.settings.addView(activity.section("Appearance"));
        activity.settings.addView(activity.row(ToxiIcons.PALETTE, "Theme", ToxiVisualSystem.THEME_NAMES[ToxiVisualSystem.THEME_INDEX], null, v -> activity.openThemeScreen()), activity.lpm(-1, -2, 16, 0, 16, 10));
        activity.settings.addView(activity.switchRow(ToxiIcons.PALETTE, "Light appearance", "Use a bright, high-clarity surface palette", "light", false, () -> {
            ToxiVisualSystem.refresh(activity);
            activity.setTheme(ToxiVisualSystem.LIGHT_MODE ? R.style.AppTheme_Light : R.style.AppTheme);
            activity.recolor();
        }), activity.lpm(-1, -2, 16, 0, 16, 10));
        activity.settings.addView(activity.row(ToxiIcons.INFO, "Font style", new String[]{"System Sans", "Rounded", "Serif", "Monospace"}[ToxiVisualSystem.PREFERENCES.getInt("font_family", 0)], null, v -> activity.fontDialog()), activity.lpm(-1, -2, 16, 0, 16, 10));


        activity.settings.addView(activity.section("Files & Folders"));
        activity.settings.addView(activity.switchRow(ToxiIcons.EYE, "Show hidden files", "Files and folders starting with a dot", "hidden", false, () -> activity.filesView.reload()), activity.lpm(-1, -2, 16, 0, 16, 10));
        activity.settings.addView(activity.switchRow(ToxiIcons.OPEN, "Open files in ToxiFiles", "Built-in viewer for photos, video, audio, PDF and text", "inapp", true, null), activity.lpm(-1, -2, 16, 0, 16, 10));
        activity.settings.addView(activity.switchRow(ToxiIcons.TRASH, "Confirm before deleting", null, "confirm", true, null), activity.lpm(-1, -2, 16, 0, 16, 10));
        activity.settings.addView(activity.row(ToxiIcons.SORT, "Default sort", null, null, v -> activity.filesView.sortDialog()), activity.lpm(-1, -2, 16, 0, 16, 10));

        activity.settings.addView(activity.section("Storage Access"));
        activity.settings.addView(activity.row(ToxiIcons.DATABASE, "Storage permission", activity.hasAccess() ? "Allowed · manage access" : "Not allowed · tap to fix", null, v -> {
            if (!activity.hasAccess()) { activity.showStorageAccess(); return; }
            try {
                Intent manage = Build.VERSION.SDK_INT >= 30
                        ? new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, Uri.parse("package:" + activity.getPackageName()))
                        : new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + activity.getPackageName()));
                activity.startActivity(manage);
            } catch (Exception e) { ToxiVisualSystem.toast(activity, "Open Android Settings > Apps > ToxiFiles > Permissions"); }
        }), activity.lpm(-1, -2, 16, 0, 16, 10));
        activity.settings.addView(activity.row(ToxiIcons.REFRESH, "Rescan storage", "Refresh categories and search", null, v -> { Indexer.I.dirty = true; activity.startIndex(); ToxiVisualSystem.toast(activity, "Scanning\u2026"); }), activity.lpm(-1, -2, 16, 0, 16, 10));

        activity.settings.addView(activity.section("Recycle Bin"));
        activity.settings.addView(activity.switchRow(ToxiIcons.TRASH, "Move deleted files to Recycle Bin", "Keep deleted files here before permanent removal", "recyclebin", true, null), activity.lpm(-1, -2, 16, 0, 16, 10));
        View recycleBinRow = activity.row(ToxiIcons.TRASH, "Recycle Bin", "Checking items…", null, v -> activity.showRecycleBin());
        activity.settings.addView(recycleBinRow, activity.lpm(-1, -2, 16, 0, 16, 10));
        activity.settings.addView(activity.row(ToxiIcons.TRASH, "Recycle Bin retention", ToxiVisualSystem.PREFERENCES.getInt("recyclebin_days", 30) + " days", null, v -> activity.retentionDialog()), activity.lpm(-1, -2, 16, 0, 16, 10));

        activity.settings.addView(activity.section("App Lock"));
        activity.settings.addView(activity.row(ToxiIcons.LOCK, AppLock.hasPin(activity) ? "Change App Lock PIN" : "Set App Lock PIN", "Biometric unlock is offered first on supported devices", null, v -> activity.setAppLockPin()), activity.lpm(-1, -2, 16, 0, 16, 10));
        activity.settings.addView(activity.switchRow(ToxiIcons.SHIELD, "Require unlock to open app", "Re-locks after you leave the app or the screen turns off", "applock_on", false, () -> {
            if (ToxiVisualSystem.booleanPreference("applock_on", false) && !AppLock.hasPin(activity)) { ToxiVisualSystem.toast(activity, "Set an App Lock PIN first"); ToxiVisualSystem.setBooleanPreference("applock_on", false); activity.buildSettings(); }
        }), activity.lpm(-1, -2, 16, 0, 16, 10));

        String defFolder = ToxiVisualSystem.PREFERENCES.getString("default_folder", null);
        activity.settings.addView(activity.row(ToxiIcons.FOLDER, "Starting folder", defFolder != null ? defFolder : "Internal storage root (choose a folder in Files to set another)", null, v -> {
            if (defFolder == null) { ToxiVisualSystem.toast(activity, "Open a folder in Files, then choose Set as default start folder from its action menu"); return; }
            ToxiVisualSystem.dialogBuilder(activity).setTitle("Reset default folder?").setMessage("Will start from Internal storage root again.")
                    .setNegativeButton("Cancel", null)
                    .setPositiveButton("Reset", (d, w) -> { ToxiVisualSystem.PREFERENCES.edit().remove("default_folder").apply(); activity.buildSettings(); }).show();
        }), activity.lpm(-1, -2, 16, 0, 16, 10));


        activity.settings.addView(activity.section("Secure Vault"));
        activity.settings.addView(activity.row(ToxiIcons.LOCK, Vault.hasPin(activity) ? "Change Vault PIN" : "Set Vault PIN", "AES-256 encrypted, key held in Android Keystore", null, v -> activity.setVaultPin()), activity.lpm(-1, -2, 16, 0, 16, 10));
        View vaultRow = activity.row(ToxiIcons.FOLDER, "Open Vault", "Checking items…", null, v -> activity.promptVaultPin());
        activity.settings.addView(vaultRow, activity.lpm(-1, -2, 16, 0, 16, 10));

        activity.settings.addView(activity.section("Wi-Fi Transfer"));
        activity.settings.addView(activity.row(ToxiIcons.WIFI, "Receive via Wi-Fi", "Both devices must be on the same Wi-Fi network", null, v -> activity.receiveViaWifi()), activity.lpm(-1, -2, 16, 0, 16, 10));
        activity.settings.addView(activity.row(ToxiIcons.WIFI, "Send via Wi-Fi", "Select files in Files, then choose Send via Wi-Fi from the file action menu", null, v -> ToxiVisualSystem.toast(activity, "Select files in Files first, then choose Send via Wi-Fi from the file action menu")), activity.lpm(-1, -2, 16, 0, 16, 10));

        activity.settings.addView(activity.section("SD Card & USB Storage"));
        activity.settings.addView(activity.row(ToxiIcons.CLOUD, "Browse other storage", "Browse SD cards, USB drives or cloud documents; import files and copy files out", null, v -> activity.openOtherStorage()), activity.lpm(-1, -2, 16, 0, 16, 10));


        if (ToxiVisualSystem.booleanPreference("developer_options_unlocked", false)) {
            activity.settings.addView(activity.section("Developer options"));
            activity.settings.addView(activity.row(ToxiIcons.ANALYTICS, "Usage & diagnostics", "Local app version, Android details, storage permission and crash status", null, v -> activity.showUsageDiagnostics()), activity.lpm(-1, -2, 16, 0, 16, 10));
            activity.settings.addView(activity.row(ToxiIcons.ANALYTICS, "Developer Studio", "12 offline tools for source, APK, database, binary and asset inspection", null, v -> { if (ToxiVisualSystem.booleanPreference("developer_options_unlocked", false)) activity.startActivity(new Intent(activity, DeveloperStudioActivity.class)); }), activity.lpm(-1, -2, 16, 0, 16, 10));
            activity.settings.addView(activity.row(ToxiIcons.REFRESH, "Reset developer options", "Hide this section again", null, v -> { ToxiVisualSystem.PREFERENCES.edit().putBoolean("developer_options_unlocked", false).apply(); activity.buildSettings(); }), activity.lpm(-1, -2, 16, 0, 16, 10));
        }

        // Keep About at the end of Settings, in its own collapsible section.
        // This prevents it from sitting above Storage Access or SD Card & USB Storage.
        activity.settings.addView(activity.section("About"));
        activity.settings.addView(activity.row(ToxiIcons.INFO, "About ToxiFiles", activity.versionName(), null, v -> activity.showAbout()), activity.lpm(-1, -2, 16, 0, 16, 12));

        // Present settings as clear, collapsible groups instead of one long wall of options.
        // Appearance starts open; every other section is closed until the user selects it.
        boolean inSection = false;
        boolean appearanceSection = false;
        for (int i = 0; i < activity.settings.getChildCount(); i++) {
            View child = activity.settings.getChildAt(i);
            if ("settings_section".equals(child.getTag())) {
                inSection = true;
                appearanceSection = child instanceof TextView && ((TextView) child).getText().toString().contains("APPEARANCE");
                child.setVisibility(View.VISIBLE);
                if (child instanceof TextView) {
                    TextView heading = (TextView) child;
                    String label = heading.getText().toString();
                    heading.setText(label);
                    activity.setLeadingIcon(heading, appearanceSection ? ToxiIcons.DOWN : ToxiIcons.NEXT);
                    heading.setContentDescription(label + (appearanceSection ? ", expanded settings section. Double tap to collapse." : ", collapsed settings section. Double tap to expand."));
                }
            } else if (inSection) {
                child.setVisibility(appearanceSection ? View.VISIBLE : View.GONE);
            }
        }
        ToxiVisualSystem.revealChildren(activity.settings);

        // Keep filesystem enumeration off the UI thread so Settings appears immediately.
        final View recycleRowRef = recycleBinRow;
        final View vaultRowRef = vaultRow;
        final int retentionDays = ToxiVisualSystem.PREFERENCES.getInt("recyclebin_days", 30);
        activity.executeIo(() -> {
            final int binCount = RecycleBin.count(activity);
            final int vaultCount = Vault.list(activity).size();
            activity.runUiIfAlive(() -> {
                if (recycleRowRef.getParent() == activity.settings) {
                    updateSubtitle(recycleRowRef, binCount == 0 ? "Empty"
                            : binCount + " item" + (binCount == 1 ? "" : "s")
                                    + " • auto-removed after " + retentionDays + " days");
                }
                if (vaultRowRef.getParent() == activity.settings) {
                    updateSubtitle(vaultRowRef, vaultCount + " item" + (vaultCount == 1 ? "" : "s"));
                }
            });
        });
    }

    private static void updateSubtitle(View row, String value) {
        ArrayList<TextView> labels = new ArrayList<>();
        collectTextViews(row, labels);
        if (labels.size() > 1) labels.get(1).setText(value);
    }

    private static void collectTextViews(View view, List<TextView> result) {
        if (view instanceof TextView) result.add((TextView) view);
        else if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) collectTextViews(group.getChildAt(i), result);
        }
    }


}
