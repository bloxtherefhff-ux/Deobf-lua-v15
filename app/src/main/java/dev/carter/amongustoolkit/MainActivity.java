package dev.carter.amongustoolkit;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.ArrayList;
import java.util.Random;

public class MainActivity extends Activity {
    private static final String GAME_PACKAGE = "com.innersloth.spacemafia";

    private TextView result;
    private TextView preview;
    private TextView selectedLabel;
    private LinearLayout catalogRows;
    private View[] swatches;
    private int selectedIndex = 0;
    private String activeCategory = "All";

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

    // Bundled sample labels for local preview only; these do not represent
    // an account inventory and are not written into the game.
    private final String[][] catalog = {
        {"Hats", "Beanie", "Top Hat", "Cap", "Party Hat", "Crown", "Flower", "Chef Hat", "Paper Hat", "Wizard Hat"},
        {"Skins", "Astronaut Suit", "Winter Coat", "Lab Coat", "Uniform", "Tuxedo", "Raincoat", "Jacket", " overalls"},
        {"Pets", "Mini Crewmate", "Robot Pet", "Dog Pet", "Hamster Pet", "Alien Pet"},
        {"Visors", "Clear Visor", "Dark Visor", "Tinted Visor", "Reflective Visor"},
        {"Nameplates", "Classic Plate", "Neon Plate", "Space Plate", "Crew Plate"}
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
        addText(root, "GAME LAUNCHER • ROOT DIAGNOSTICS • COSMETIC PREVIEW",
                11, 0xffaaaaaa, false);

        addCard(root, "AMONG US", "Open the official game installed on this device.",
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

        selectedLabel = addText(previewBox, "Selected color: Red",
                15, Color.WHITE, true);
        selectedLabel.setGravity(Gravity.CENTER);

        addText(root, "TAP A COLOR", 12, 0xffbbbbbb, true);
        LinearLayout colors = new LinearLayout(this);
        colors.setOrientation(LinearLayout.HORIZONTAL);
        swatches = new View[palette.length];
        for (int i = 0; i < palette.length; i++) {
            final int index = i;
            View swatch = new View(this);
            swatches[i] = swatch;
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(48), 1);
            p.setMargins(dp(3), dp(8), dp(3), dp(8));
            colors.addView(swatch, p);
            swatch.setOnClickListener(v -> selectColor(index));
        }
        root.addView(colors);
        selectColor(0);

        addText(root, "COSMETIC CATALOG", 19, Color.WHITE, true);
        addText(root,
                "Tap any preset to preview it here. PREVIEW ALL opens the full built-in sample list. These are local previews only; they do not unlock, grant, or equip items in your Among Us account.",
                12, 0xffbbbbbb, false);

        Button allButton = makeButton("PREVIEW ALL COSMETICS");
        allButton.setOnClickListener(v -> showAllCatalog());
        root.addView(allButton, params());

        Button randomButton = makeButton("RANDOM COSMETIC");
        randomButton.setOnClickListener(v -> previewRandom());
        root.addView(randomButton, params());

        LinearLayout filters = new LinearLayout(this);
        filters.setOrientation(LinearLayout.HORIZONTAL);
        filters.setGravity(Gravity.CENTER);
        filters.setPadding(0, dp(8), 0, dp(8));
        String[] filtersList = {"All", "Hats", "Skins", "Pets", "Visors", "Nameplates"};
        for (String category : filtersList) {
            Button filter = new Button(this);
            filter.setText(category);
            filter.setTextSize(10);
            filter.setMinWidth(0);
            filter.setPadding(dp(5), 0, dp(5), 0);
            filter.setOnClickListener(v -> {
                activeCategory = category;
                renderCatalog();
            });
            filters.addView(filter, new LinearLayout.LayoutParams(0, dp(44), 1));
        }
        root.addView(filters);

        catalogRows = new LinearLayout(this);
        catalogRows.setOrientation(LinearLayout.VERTICAL);
        root.addView(catalogRows, params());
        renderCatalog();

        result = addText(root, "STATUS: READY", 13, 0xffcccccc, false);
        setContentView(scroll);
    }

    private void launchAmongUs() {
        try {
            Intent launch = getPackageManager().getLaunchIntentForPackage(GAME_PACKAGE);
            if (launch == null) {
                show("Among Us is not installed or has no launch activity.");
                return;
            }
            startActivity(launch);
            show("Launching the official Among Us app.");
        } catch (Exception e) {
            show("Could not open Among Us: " + e.getClass().getSimpleName());
        }
    }

    private void renderCatalog() {
        if (catalogRows == null) return;
        catalogRows.removeAllViews();
        for (String[] group : catalog) {
            if (!activeCategory.equals("All") && !activeCategory.equals(group[0])) continue;
            TextView heading = addText(catalogRows, group[0].toUpperCase(),
                    14, accent, true);
            heading.setPadding(0, dp(10), 0, dp(2));
            for (int i = 1; i < group.length; i++) {
                final String item = group[i].trim();
                if (item.isEmpty()) continue;
                Button button = makeButton("PREVIEW  •  " + item);
                button.setGravity(Gravity.CENTER_VERTICAL);
                button.setOnClickListener(v -> previewItem(group[0], item));
                catalogRows.addView(button, params());
            }
        }
    }

    private ArrayList<String[]> allItems() {
        ArrayList<String[]> items = new ArrayList<>();
        for (String[] group : catalog) {
            for (int i = 1; i < group.length; i++) {
                String item = group[i].trim();
                if (!item.isEmpty()) items.add(new String[]{group[0], item});
            }
        }
        return items;
    }

    private void showAllCatalog() {
        ArrayList<String[]> items = allItems();
        String[] labels = new String[items.size()];
        for (int i = 0; i < items.size(); i++) {
            labels[i] = items.get(i)[0] + " — " + items.get(i)[1];
        }
        new AlertDialog.Builder(this)
                .setTitle("Cosmetic preview catalog")
                .setItems(labels, (dialog, which) ->
                        previewItem(items.get(which)[0], items.get(which)[1]))
                .setNegativeButton("CLOSE", null)
                .show();
    }

    private void previewRandom() {
        ArrayList<String[]> items = allItems();
        if (items.isEmpty()) return;
        String[] item = items.get(new Random().nextInt(items.size()));
        previewItem(item[0], item[1]);
    }

    private void previewItem(String category, String name) {
        selectedLabel.setText(category + ": " + name);
        preview.setText("●");
        show("Previewing " + name + " (" + category + "). Local preview only.");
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
        show("Preview color changed to " + colorNames[index] + ".");
    }

    private Button makeButton(String label) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextColor(Color.WHITE);
        button.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(0xff8f2034));
        return button;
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
        Button button = makeButton(label);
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