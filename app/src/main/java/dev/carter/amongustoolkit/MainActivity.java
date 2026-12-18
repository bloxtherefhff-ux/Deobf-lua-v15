package dev.carter.amongustoolkit;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class MainActivity extends Activity {
    private static final String GAME_PACKAGE = "com.innersloth.spacemafia";
    private static final String PREFS = "cosmetic_tracker";
    private static final String ITEMS_KEY = "items";
    private static final String OWNED_KEY = "owned";

    private TextView result;
    private TextView preview;
    private TextView selectedLabel;
    private LinearLayout collectionRows;
    private View[] swatches;
    private int selectedIndex = 0;

    private final int bg = 0xff0a0a0e;
    private final int panel = 0xff191116;
    private final int accent = 0xffff4155;
    private final int[] palette = {
        0xffe53935, 0xff1e88e5, 0xff43a047,
        0xffffc107, 0xff8e24aa, 0xffeeeeee
    };
    private final String[] colorNames = {
        "Red", "Blue", "Green", "Yellow", "Purple", "White"
    };
    private final String[] categories = {
        "Hat", "Skin", "Pet", "Visor", "Nameplate", "Other"
    };

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);

        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(28), dp(20), dp(28));
        root.setBackgroundColor(bg);
        scroll.addView(root);

        addText(root, "AMONGUS TOOLKIT", 25, accent, true);
        addText(root, "GAME LAUNCHER • ROOT DIAGNOSTICS • COLLECTION TRACKER",
                11, 0xffaaaaaa, false);

        addCard(root, "AMONG US CONNECTION",
                "Detect and launch the official Among Us app on this device.",
                "OPEN AMONG US", v -> launchAmongUs());

        addCard(root, "ROOT DIAGNOSTICS",
                "Read-only root access and KernelSU path check.",
                "CHECK ROOT", v -> show(RootDiagnostics.check()));

        addText(root, "CREWMATE COLOR PREVIEW", 17, Color.WHITE, true);

        LinearLayout previewBox = new LinearLayout(this);
        previewBox.setGravity(Gravity.CENTER);
        previewBox.setOrientation(LinearLayout.VERTICAL);
        previewBox.setPadding(dp(16), dp(18), dp(16), dp(18));
        previewBox.setBackgroundColor(panel);
        root.addView(previewBox, params());

        preview = new TextView(this);
        preview.setText("●");
        preview.setTextSize(76);
        preview.setGravity(Gravity.CENTER);
        previewBox.addView(preview, new LinearLayout.LayoutParams(-1, dp(112)));

        selectedLabel = addText(previewBox, "Selected color: Red", 15,
                Color.WHITE, true);
        selectedLabel.setGravity(Gravity.CENTER);

        addText(root, "TAP A COLOR TO SWITCH THE PREVIEW", 12,
                0xffbbbbbb, true);

        LinearLayout colors = new LinearLayout(this);
        colors.setOrientation(LinearLayout.HORIZONTAL);
        swatches = new View[palette.length];

        for (int i = 0; i < palette.length; i++) {
            final int index = i;
            View swatch = new View(this);
            swatches[i] = swatch;
            LinearLayout.LayoutParams p =
                    new LinearLayout.LayoutParams(0, dp(48), 1);
            p.setMargins(dp(3), dp(8), dp(3), dp(8));
            colors.addView(swatch, p);
            swatch.setOnClickListener(v -> selectColor(index));
        }
        root.addView(colors);
        selectColor(0);

        addText(root, "MY COSMETIC COLLECTION", 17, Color.WHITE, true);
        addText(root,
                "Add cosmetics you own and mark them below. This is a private tracker; it does not unlock or equip items in Among Us.",
                12, 0xffbbbbbb, false);

        collectionRows = new LinearLayout(this);
        collectionRows.setOrientation(LinearLayout.VERTICAL);
        root.addView(collectionRows, params());

        Button addButton = new Button(this);
        addButton.setText("ADD COSMETIC");
        addButton.setTextColor(Color.WHITE);
        addButton.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(0xff8f2034));
        addButton.setOnClickListener(v -> showAddCosmeticDialog());
        root.addView(addButton, params());

        result = addText(root, "STATUS: READY", 13, 0xffcccccc, false);
        renderCollection();
        setContentView(scroll);
    }

    private void launchAmongUs() {
        try {
            Intent launch = getPackageManager().getLaunchIntentForPackage(GAME_PACKAGE);
            if (launch == null) {
                show("Among Us is not installed or has no launch activity. Install/update it from its official store.");
                return;
            }
            show("Launching Among Us...");
            startActivity(launch);
        } catch (Exception e) {
            show("Could not open Among Us: " + e.getClass().getSimpleName());
        }
    }

    private void showAddCosmeticDialog() {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(20), dp(8), dp(20), 0);

        Spinner categorySpinner = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(adapter);
        form.addView(categorySpinner, params());

        EditText nameInput = new EditText(this);
        nameInput.setSingleLine(true);
        nameInput.setHint("Cosmetic name");
        form.addView(nameInput, params());

        new AlertDialog.Builder(this)
                .setTitle("Add to collection")
                .setView(form)
                .setNegativeButton("CANCEL", null)
                .setPositiveButton("ADD", (dialog, which) -> {
                    String name = nameInput.getText().toString().trim();
                    if (name.isEmpty()) {
                        show("Enter a cosmetic name first.");
                        return;
                    }
                    String item = categories[categorySpinner.getSelectedItemPosition()]
                            + " — " + name;
                    Set<String> items = readSet(ITEMS_KEY);
                    items.add(item);
                    writeSet(ITEMS_KEY, items);
                    renderCollection();
                    show("Added " + item + " to your local tracker.");
                })
                .show();
    }

    private void renderCollection() {
        if (collectionRows == null) return;
        collectionRows.removeAllViews();

        ArrayList<String> items = new ArrayList<>(readSet(ITEMS_KEY));
        Collections.sort(items, String.CASE_INSENSITIVE_ORDER);

        if (items.isEmpty()) {
            TextView empty = addText(collectionRows, "No cosmetics added yet.",
                    13, 0xff999999, false);
            empty.setPadding(0, dp(10), 0, dp(10));
            return;
        }

        Set<String> owned = readSet(OWNED_KEY);
        for (String item : items) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(8), dp(4), dp(4), dp(4));
            row.setBackgroundColor(panel);
            LinearLayout.LayoutParams rp = params();
            rp.bottomMargin = dp(6);
            collectionRows.addView(row, rp);

            CheckBox check = new CheckBox(this);
            check.setText(item);
            check.setTextColor(Color.WHITE);
            check.setTextSize(13);
            check.setMaxWidth(dp(230));
            check.setButtonTintList(android.content.res.ColorStateList.valueOf(accent));
            check.setChecked(owned.contains(item));
            row.addView(check, new LinearLayout.LayoutParams(0, -2, 1));

            check.setOnCheckedChangeListener((button, checked) -> {
                Set<String> updated = readSet(OWNED_KEY);
                if (checked) updated.add(item);
                else updated.remove(item);
                writeSet(OWNED_KEY, updated);
                show((checked ? "Marked owned: " : "Marked not owned: ") + item);
            });

            Button remove = new Button(this);
            remove.setText("×");
            remove.setTextSize(18);
            remove.setMinWidth(dp(44));
            remove.setOnClickListener(v -> {
                Set<String> all = readSet(ITEMS_KEY);
                all.remove(item);
                writeSet(ITEMS_KEY, all);
                Set<String> ownedItems = readSet(OWNED_KEY);
                ownedItems.remove(item);
                writeSet(OWNED_KEY, ownedItems);
                renderCollection();
                show("Removed item from local tracker.");
            });
            row.addView(remove, new LinearLayout.LayoutParams(dp(52), dp(48)));
        }
    }

    private Set<String> readSet(String key) {
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        Set<String> value = prefs.getStringSet(key, null);
        return value == null ? new HashSet<>() : new HashSet<>(value);
    }

    private void writeSet(String key, Set<String> value) {
        getSharedPreferences(PREFS, MODE_PRIVATE)
                .edit().putStringSet(key, new HashSet<>(value)).apply();
    }

    private void selectColor(int index) {
        selectedIndex = index;
        preview.setTextColor(palette[index]);
        selectedLabel.setText("Selected color: " + colorNames[index]);

        for (int i = 0; i < swatches.length; i++) {
            GradientDrawable shape = new GradientDrawable();
            shape.setColor(palette[i]);
            shape.setCornerRadius(dp(8));
            shape.setStroke(dp(i == selectedIndex ? 3 : 1),
                    i == selectedIndex ? Color.WHITE : 0xff555555);
            swatches[i].setBackground(shape);
            swatches[i].setContentDescription(colorNames[i]);
        }
        show("Preview color changed to " + colorNames[index]
                + ". This is a local preview only.");
    }

    private void addCard(LinearLayout root, String title, String desc,
                         String label, View.OnClickListener click) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(16), dp(14), dp(16), dp(14));
        box.setBackgroundColor(panel);
        LinearLayout.LayoutParams bp = params();
        bp.setMargins(0, dp(16), 0, 0);
        root.addView(box, bp);

        addText(box, title, 16, accent, true);
        addText(box, desc, 13, 0xffcccccc, false);

        Button button = new Button(this);
        button.setText(label);
        button.setTextColor(Color.WHITE);
        button.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(0xff8f2034));
        button.setOnClickListener(click);
        box.addView(button);
    }

    private TextView addText(LinearLayout parent, String value,
                             int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        LinearLayout.LayoutParams p = params();
        p.bottomMargin = dp(8);
        parent.addView(t, p);
        return t;
    }

    private void show(String value) {
        if (result != null) result.setText("STATUS: " + value);
    }

    private LinearLayout.LayoutParams params() {
        return new LinearLayout.LayoutParams(-1, -2);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}