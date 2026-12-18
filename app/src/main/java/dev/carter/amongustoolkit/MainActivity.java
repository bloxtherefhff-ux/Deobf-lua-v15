package dev.carter.amongustoolkit;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

public class MainActivity extends Activity {
    private TextView result;
    private TextView preview;
    private TextView selectedLabel;
    private View[] swatches;
    private int selectedIndex = 0;

    private final int bg = 0xff0a0a0e;
    private final int panel = 0xff191116;
    private final int accent = 0xffff4155;
    private final int[] palette = {
        0xffe53935, 0xff1e88e5, 0xff43a047,
        0xffffc107, 0xff8e24aa, 0xffeeeeee
    };
    private final String[] names = {
        "Red", "Blue", "Green", "Yellow", "Purple", "White"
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
        addText(root, "ANDROID • ROOT DIAGNOSTICS • COSMETIC PREVIEW",
                11, 0xffaaaaaa, false);

        addCard(root, "GAME DETECTION",
                "Check whether the official Among Us app is installed.",
                "CHECK GAME", v -> show("Among Us: "
                        + (GameDetector.isInstalled(this) ? "installed" : "not detected")
                        + "\nPackage: com.innersloth.spacemafia"));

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

        result = addText(root, "STATUS: READY", 13, 0xffcccccc, false);
        setContentView(scroll);
    }

    private void selectColor(int index) {
        selectedIndex = index;
        preview.setTextColor(palette[index]);
        selectedLabel.setText("Selected color: " + names[index]);

        for (int i = 0; i < swatches.length; i++) {
            GradientDrawable shape = new GradientDrawable();
            shape.setColor(palette[i]);
            shape.setCornerRadius(dp(8));
            shape.setStroke(dp(i == selectedIndex ? 3 : 1),
                    i == selectedIndex ? Color.WHITE : 0xff555555);
            swatches[i].setBackground(shape);
            swatches[i].setContentDescription(names[i]);
        }
        show("Preview color changed to " + names[index]
                + ". This is a local preview only; it does not change Among Us.");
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