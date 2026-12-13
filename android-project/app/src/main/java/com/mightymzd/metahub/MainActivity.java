package com.mightymzd.metahub;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {
    private static final int BG = Color.rgb(10, 13, 22);
    private static final int CARD = Color.rgb(20, 25, 39);
    private static final int CARD_ALT = Color.rgb(26, 31, 48);
    private static final int TEXT = Color.rgb(241, 243, 255);
    private static final int MUTED = Color.rgb(151, 160, 186);
    private static final int ACCENT = Color.rgb(155, 140, 255);
    private static final int GREEN = Color.rgb(94, 221, 178);
    private static final int LINE = Color.rgb(46, 52, 73);

    private SharedPreferences prefs;
    private LinearLayout content;
    private TextView gameplayTab;
    private TextView customizeTab;
    private int activeTab = 0;
    private int selectedHz;
    private int worldScale;
    private boolean classicMenuPreference;
    private String deviceName;
    private int[] supportedRates;
    private TextView hzValue;
    private TextView worldValue;
    private TextView saveState;
    private static final String PREF_HEADSET = "selected_headset";

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        getWindow().getDecorView().setSystemUiVisibility(0);
        prefs = getSharedPreferences("mzd_hub", MODE_PRIVATE);
        String detectedDevice = detectDevice();
        deviceName = prefs.getString(PREF_HEADSET, "");
        if (deviceName.isEmpty()) deviceName = isSupportedHeadset(detectedDevice) ? detectedDevice : "Quest 3";
        supportedRates = ratesFor(deviceName);
        selectedHz = clampRate(prefs.getInt("hz", supportedRates[Math.min(2, supportedRates.length - 1)]));
        worldScale = clamp(prefs.getInt("world_scale", 100), 50, 150);
        classicMenuPreference = prefs.getBoolean("classic_menu", false);
        buildShell();
        render();
        if (!prefs.contains(PREF_HEADSET)) showHeadsetPicker(true);
    }

    private void buildShell() {
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(BG);
        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(dp(22), dp(16), dp(22), dp(10));
        root.addView(column, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout brandRow = new LinearLayout(this);
        brandRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView mark = text("M", 16, TEXT, true);
        mark.setGravity(Gravity.CENTER);
        mark.setBackground(round(ACCENT, 14, 0));
        LinearLayout.LayoutParams markLp = new LinearLayout.LayoutParams(dp(38), dp(38));
        brandRow.addView(mark, markLp);
        LinearLayout titleBlock = new LinearLayout(this);
        titleBlock.setOrientation(LinearLayout.VERTICAL);
        titleBlock.setPadding(dp(11), 0, 0, 0);
        titleBlock.addView(text("Mighty_MZD", 18, TEXT, true));
        titleBlock.addView(text("META HUB  ·  QUEST SETTINGS", 9, MUTED, true));
        brandRow.addView(titleBlock, new LinearLayout.LayoutParams(0, -2, 1));
        TextView devicePill = text(deviceName.toUpperCase(), 10, GREEN, true);
        devicePill.setPadding(dp(11), dp(8), dp(11), dp(8));
        devicePill.setBackground(round(Color.rgb(23, 54, 50), 30, 0));
        brandRow.addView(devicePill);
        column.addView(brandRow);

        TextView headline = text("Make your headset\nfeel like yours.", 29, TEXT, true);
        headline.setPadding(0, dp(22), 0, dp(5));
        column.addView(headline);
        TextView sub = text("Tune a profile and keep your favorite setup close.", 13, MUTED, false);
        column.addView(sub);

        LinearLayout tabs = new LinearLayout(this);
        tabs.setPadding(dp(5), dp(5), dp(5), dp(5));
        tabs.setBackground(round(CARD, 16, 0));
        LinearLayout.LayoutParams tabsLp = new LinearLayout.LayoutParams(-1, dp(48));
        tabsLp.topMargin = dp(20);
        column.addView(tabs, tabsLp);
        gameplayTab = tabLabel("Gameplay", true);
        customizeTab = tabLabel("Customisation", false);
        tabs.addView(gameplayTab, new LinearLayout.LayoutParams(0, -1, 1));
        tabs.addView(customizeTab, new LinearLayout.LayoutParams(0, -1, 1));
        gameplayTab.setOnClickListener(v -> { activeTab = 0; render(); });
        customizeTab.setOnClickListener(v -> { activeTab = 1; render(); });

        ScrollView scroll = new ScrollView(this);
        scroll.setClipToPadding(false);
        scroll.setFillViewport(false);
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(-1, 0, 1);
        scrollLp.topMargin = dp(15);
        column.addView(scroll, scrollLp);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(0, 0, 0, dp(18));
        scroll.addView(content);

        TextView footer = text("MZD  /  BUILT FOR QUEST", 9, MUTED, true);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, dp(7), 0, 0);
        column.addView(footer);
        setContentView(root);
    }

    private TextView tabLabel(String label, boolean active) {
        TextView t = text(label, 13, active ? TEXT : MUTED, true);
        t.setGravity(Gravity.CENTER);
        if (active) t.setBackground(round(CARD_ALT, 12, 0));
        return t;
    }

    private void render() {
        gameplayTab.setTextColor(activeTab == 0 ? TEXT : MUTED);
        customizeTab.setTextColor(activeTab == 1 ? TEXT : MUTED);
        gameplayTab.setBackground(round(activeTab == 0 ? CARD_ALT : Color.TRANSPARENT, 12, 0));
        customizeTab.setBackground(round(activeTab == 1 ? CARD_ALT : Color.TRANSPARENT, 12, 0));
        content.removeAllViews();
        if (activeTab == 0) renderGameplay(); else renderCustomization();
    }

    private void renderGameplay() {
        LinearLayout device = card();
        addEyebrow(device, "CURRENT HEADSET");
        TextView name = text(deviceName, 20, TEXT, true);
        LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(-1, -2);
        nlp.topMargin = dp(6);
        device.addView(name, nlp);
        TextView deviceNote = text("Available refresh rates are capped for this model.", 12, MUTED, false);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(-1, -2);
        dlp.topMargin = dp(4);
        device.addView(deviceNote, dlp);
        Button changeHeadset = button("Change headset", CARD_ALT, TEXT);
        device.addView(changeHeadset, matchTop(11));
        changeHeadset.setOnClickListener(v -> showHeadsetPicker(false));
        addCard(device);

        LinearLayout hz = card();
        addSectionTitle(hz, "Display refresh", "Higher Hz can use more battery and GPU headroom.");
        hzValue = text(selectedHz + " Hz", 30, ACCENT, true);
        hzValue.setPadding(0, dp(13), 0, dp(4));
        hz.addView(hzValue);
        TextView range = text(supportedRates[0] + " Hz  —  " + supportedRates[supportedRates.length - 1] + " Hz max", 11, MUTED, false);
        hz.addView(range);
        SeekBar hzSlider = slider(supportedRates.length - 1);
        hzSlider.setProgress(rateIndex(selectedHz));
        hzSlider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                selectedHz = supportedRates[progress]; hzValue.setText(selectedHz + " Hz");
                if (fromUser) prefs.edit().putInt("hz", selectedHz).apply();
            }
            @Override public void onStartTrackingTouch(SeekBar bar) { }
            @Override public void onStopTrackingTouch(SeekBar bar) { }
        });
        hz.addView(hzSlider, matchTop(7));
        LinearLayout ticks = new LinearLayout(this);
        ticks.setGravity(Gravity.CENTER_VERTICAL);
        for (int value : supportedRates) {
            TextView tick = text(value + "", 10, MUTED, false);
            tick.setGravity(Gravity.CENTER);
            ticks.addView(tick, new LinearLayout.LayoutParams(0, -2, 1));
        }
        hz.addView(ticks);
        addCard(hz);

        LinearLayout scale = card();
        addSectionTitle(scale, "World scale", "Saved as a preference here; a compatible game must apply it.");
        worldValue = text(worldScale + "%", 27, TEXT, true);
        worldValue.setPadding(0, dp(11), 0, dp(3));
        scale.addView(worldValue);
        SeekBar worldSlider = slider(100);
        worldSlider.setProgress(worldScale - 50);
        worldSlider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                worldScale = progress + 50; worldValue.setText(worldScale + "%");
                if (fromUser) prefs.edit().putInt("world_scale", worldScale).apply();
            }
            @Override public void onStartTrackingTouch(SeekBar bar) { }
            @Override public void onStopTrackingTouch(SeekBar bar) { }
        });
        scale.addView(worldSlider, matchTop(7));
        LinearLayout scaleLabels = new LinearLayout(this);
        TextView smaller = text("Smaller  ·  50%", 10, MUTED, false);
        TextView larger = text("150%  ·  Larger", 10, MUTED, false);
        scaleLabels.addView(smaller, new LinearLayout.LayoutParams(0, -2, 1));
        larger.setGravity(Gravity.RIGHT);
        scaleLabels.addView(larger, new LinearLayout.LayoutParams(0, -2, 1));
        scale.addView(scaleLabels);
        addCard(scale);

        LinearLayout note = card();
        note.setBackground(round(Color.rgb(29, 27, 54), 18, 0));
        addEyebrow(note, "ABOUT APPLYING SETTINGS");
        TextView noteText = text("Ocular Migraine can apply supported Quest display settings after you authorize its wireless debugging access. This hub currently saves your profile locally; it does not change headset settings or reboot it.", 12, TEXT, false);
        noteText.setLineSpacing(dp(3), 1f);
        LinearLayout.LayoutParams nt = new LinearLayout.LayoutParams(-1, -2);
        nt.topMargin = dp(7);
        note.addView(noteText, nt);
        Button launch = button("Open Ocular Migraine", ACCENT, Color.rgb(15, 14, 27));
        LinearLayout.LayoutParams launchLp = matchTop(13);
        note.addView(launch, launchLp);
        launch.setOnClickListener(v -> openOcularMigraine());
        addCard(note);

        LinearLayout save = card();
        Button saveButton = button("Save gameplay profile", GREEN, Color.rgb(9, 26, 24));
        save.addView(saveButton, new LinearLayout.LayoutParams(-1, dp(48)));
        saveState = text("", 11, MUTED, false);
        saveState.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams stateLp = new LinearLayout.LayoutParams(-1, -2);
        stateLp.topMargin = dp(8);
        save.addView(saveState, stateLp);
        saveButton.setOnClickListener(v -> saveGameplay());
        addCard(save);
    }

    private void renderCustomization() {
        LinearLayout intro = card();
        addEyebrow(intro, "CUSTOMISATION");
        TextView heading = text("Your headset,\nyour layout.", 26, TEXT, true);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(-1, -2);
        hlp.topMargin = dp(8);
        intro.addView(heading, hlp);
        TextView explainer = text("Choose the experience you want to build toward. Preferences are saved on this device.", 12, MUTED, false);
        LinearLayout.LayoutParams elp = matchTop(8);
        intro.addView(explainer, elp);
        addCard(intro);

        LinearLayout classic = card();
        addEyebrow(classic, "MENU EXPERIENCE");
        TextView title = text("Classic Quest menu", 18, TEXT, true);
        LinearLayout.LayoutParams clp = matchTop(7);
        classic.addView(title, clp);
        TextView desc = text("Remember that you want the original Meta Quest menu restored. The menu restoration project has not been connected yet, so this preference does not change the headset.", 12, MUTED, false);
        desc.setLineSpacing(dp(3), 1f);
        classic.addView(desc, matchTop(5));
        Button toggle = button(classicMenuPreference ? "Preference saved  ·  ON" : "Remember classic menu  ·  OFF",
                classicMenuPreference ? GREEN : CARD_ALT, classicMenuPreference ? Color.rgb(9, 26, 24) : TEXT);
        classic.addView(toggle, matchTop(13));
        toggle.setOnClickListener(v -> {
            classicMenuPreference = !classicMenuPreference;
            prefs.edit().putBoolean("classic_menu", classicMenuPreference).apply();
            render();
            Toast.makeText(this, classicMenuPreference ? "Preference saved" : "Preference cleared", Toast.LENGTH_SHORT).show();
        });
        addCard(classic);

        LinearLayout future = card();
        addEyebrow(future, "INTEGRATION STATUS");
        TextView status = text("Classic-menu restoration is tracked as a future integration. This toggle stores your choice only; it does not install or modify another app.", 12, TEXT, false);
        status.setLineSpacing(dp(3), 1f);
        future.addView(status, matchTop(7));
        addCard(future);
    }

    private void saveGameplay() {
        prefs.edit().putString(PREF_HEADSET, deviceName).putInt("hz", selectedHz).putInt("world_scale", worldScale).apply();
        if (saveState != null) saveState.setText("Saved locally  ·  " + selectedHz + " Hz  ·  " + worldScale + "% scale");
        Toast.makeText(this, "Gameplay profile saved on this device", Toast.LENGTH_SHORT).show();
    }

    private void showHeadsetPicker(boolean firstLaunch) {
        String[] models = {"Meta Quest 2", "Meta Quest 3S", "Meta Quest 3"};
        String[] values = {"Quest 2", "Quest 3S", "Quest 3"};
        int selected = 0;
        for (int i = 0; i < values.length; i++) if (values[i].equals(deviceName)) selected = i;
        AlertDialog.Builder builder = new AlertDialog.Builder(this)
                .setTitle(firstLaunch ? "Choose your headset" : "Headset settings")
                .setMessage("Pick the model you use. Mighty_MZD will only show refresh rates supported for that model.")
                .setSingleChoiceItems(models, selected, (dialog, which) -> {
                    String previous = deviceName;
                    deviceName = values[which];
                    supportedRates = ratesFor(deviceName);
                    selectedHz = clampRate(selectedHz);
                    prefs.edit().putString(PREF_HEADSET, deviceName).putInt("hz", selectedHz).apply();
                    render();
                    dialog.dismiss();
                    Toast.makeText(this, deviceName + " selected", Toast.LENGTH_SHORT).show();
                });
        if (!firstLaunch) builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private boolean isSupportedHeadset(String device) {
        return device.equals("Quest 2") || device.equals("Quest 3S") || device.equals("Quest 3");
    }

    private void openOcularMigraine() {
        try {
            for (android.content.pm.ApplicationInfo app : getPackageManager().getInstalledApplications(0)) {
                CharSequence label = getPackageManager().getApplicationLabel(app);
                if (label != null && label.toString().toLowerCase().contains("ocular migraine")) {
                    Intent launch = getPackageManager().getLaunchIntentForPackage(app.packageName);
                    if (launch != null) { startActivity(launch); return; }
                }
            }
        } catch (Exception ignored) { }
        new AlertDialog.Builder(this)
                .setTitle("Ocular Migraine not found")
                .setMessage("Install The Ocular Migraine separately, then open it from here. Its maintainer publishes the app and install steps on GitHub.")
                .setNegativeButton("Close", null)
                .setPositiveButton("Open project", (d, w) -> {
                    try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/petermg/TheOcularMigraineMCP"))); }
                    catch (ActivityNotFoundException ignored) { }
                }).show();
    }

    private LinearLayout card() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(17), dp(16), dp(17), dp(16));
        box.setBackground(round(CARD, 18, 0));
        return box;
    }

    private void addCard(View view) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.bottomMargin = dp(12);
        content.addView(view, lp);
    }

    private void addEyebrow(LinearLayout parent, String label) {
        TextView t = text(label, 9, MUTED, true);
        t.setLetterSpacing(.13f);
        parent.addView(t);
    }

    private void addSectionTitle(LinearLayout parent, String title, String subtitle) {
        parent.addView(text(title, 17, TEXT, true));
        TextView sub = text(subtitle, 11, MUTED, false);
        LinearLayout.LayoutParams lp = matchTop(4);
        parent.addView(sub, lp);
    }

    private SeekBar slider(int max) {
        SeekBar s = new SeekBar(this);
        s.setMax(max);
        if (Build.VERSION.SDK_INT >= 29) s.setMin(0);
        s.setProgressTintList(android.content.res.ColorStateList.valueOf(ACCENT));
        s.setThumbTintList(android.content.res.ColorStateList.valueOf(ACCENT));
        s.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(LINE));
        return s;
    }

    private Button button(String label, int fill, int color) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(13);
        b.setTextColor(color);
        b.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        b.setAllCaps(false);
        b.setBackground(round(fill, 13, 0));
        b.setPadding(dp(12), 0, dp(12), 0);
        return b;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private GradientDrawable round(int color, int radiusDp, int stroke) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radiusDp));
        if (stroke != 0) d.setStroke(dp(1), stroke);
        return d;
    }

    private LinearLayout.LayoutParams matchTop(int margin) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(margin);
        return lp;
    }

    private int dp(int value) { return Math.round(value * getResources().getDisplayMetrics().density); }
    private int clamp(int value, int min, int max) { return Math.max(min, Math.min(max, value)); }
    private int clampRate(int rate) {
        for (int supported : supportedRates) if (supported == rate) return rate;
        int best = supportedRates[0];
        for (int supported : supportedRates) if (Math.abs(rate - supported) < Math.abs(rate - best)) best = supported;
        return best;
    }
    private int rateIndex(int value) {
        for (int i = 0; i < supportedRates.length; i++) if (supportedRates[i] == value) return i;
        return 0;
    }

    private String detectDevice() {
        String model = Build.MODEL == null ? "" : Build.MODEL.toLowerCase();
        if (model.contains("quest 3s") || model.contains("quest3s")) return "Quest 3S";
        if (model.contains("quest 3") || model.contains("quest3")) return "Quest 3";
        if (model.contains("quest pro") || model.contains("questpro")) return "Quest Pro";
        if (model.contains("quest 2") || model.contains("quest2")) return "Quest 2";
        if (model.contains("oculus quest") || model.contains("quest 1") || model.contains("quest1")) return "Quest 1";
        return "Quest headset";
    }

    private int[] ratesFor(String device) {
        if (device.equals("Quest 1")) return new int[]{60, 72};
        if (device.equals("Quest 2")) return new int[]{60, 72, 80, 90, 120};
        if (device.equals("Quest 3S")) return new int[]{72, 80, 90, 120};
        if (device.equals("Quest 3")) return new int[]{72, 80, 90, 120};
        if (device.equals("Quest Pro")) return new int[]{72, 80, 90};
        return new int[]{72};
    }
}
