package com.example.webviewstarter;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Settings screen where the user can view, change and save
 * the start URL used by the WebView.
 */
public class SettingsActivity extends Activity {

    private EditText urlInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        int padding = dp(20);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(padding, padding, padding, padding);
        layout.setGravity(Gravity.TOP);

        // Title
        TextView title = new TextView(this);
        title.setText("Settings");
        title.setTextSize(24);
        title.setTextColor(Color.BLACK);
        layout.addView(title,
                new LinearLayout.LayoutParams(-1, -2));

        // Spacer
        layout.addView(spacer(24));

        // Label
        TextView label = new TextView(this);
        label.setText("Start address (URL):");
        label.setTextSize(16);
        label.setTextColor(Color.BLACK);
        layout.addView(label,
                new LinearLayout.LayoutParams(-1, -2));

        layout.addView(spacer(8));

        // URL input field, prefilled with the saved URL
        urlInput = new EditText(this);
        urlInput.setText(UrlStore.getStartUrl(this));
        urlInput.setSelection(urlInput.getText().length());
        urlInput.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_VARIATION_URI);
        urlInput.setHint("https://example.com/");
        urlInput.setSingleLine(true);
        layout.addView(urlInput,
                new LinearLayout.LayoutParams(-1, -2));

        layout.addView(spacer(24));

        // Save button
        Button saveButton = new Button(this);
        saveButton.setText("Save & Load");
        saveButton.setOnClickListener(v -> save());
        layout.addView(saveButton,
                new LinearLayout.LayoutParams(-1, -2));

        layout.addView(spacer(12));

        // Reset to default button
        Button resetButton = new Button(this);
        resetButton.setText("Reset to default");
        resetButton.setOnClickListener(v -> {
            urlInput.setText(UrlStore.DEFAULT_START_URL);
            urlInput.setSelection(urlInput.getText().length());
            Toast.makeText(this, "Default address restored, tap Save",
                    Toast.LENGTH_SHORT).show();
        });
        layout.addView(resetButton,
                new LinearLayout.LayoutParams(-1, -2));

        setContentView(layout);
    }

    private void save() {
        String url = urlInput.getText().toString().trim();

        if (url.isEmpty()) {
            Toast.makeText(this, "Please enter an address",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (!url.startsWith("http://")
                && !url.startsWith("https://")) {
            url = "https://" + url;
        }

        UrlStore.setStartUrl(this, url);
        Toast.makeText(this, "Saved: " + url,
                Toast.LENGTH_SHORT).show();
        finish();
    }

    private View spacer(int heightDp) {
        View spacer = new View(this);
        spacer.setLayoutParams(
                new LinearLayout.LayoutParams(1, dp(heightDp)));
        return spacer;
    }

    private int dp(int value) {
        return (int) (value
                * getResources().getDisplayMetrics().density + 0.5f);
    }
}
