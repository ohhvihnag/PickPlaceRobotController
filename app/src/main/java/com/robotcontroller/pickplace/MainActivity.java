package com.robotcontroller.pickplace;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.*;
import android.text.InputType;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
    private EditText tokenInput;
    private TextView status;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final String[] servoNames = {"Base", "Shoulder", "Elbow", "Gripper"};
    private final String[] servoPins = {"V5", "V6", "V7", "V8"};
    private final String[] directions = {"Forward", "Left", "Right", "Backward"};
    private final String[] directionPins = {"V1", "V2", "V3", "V4"};
    private int blue = Color.rgb(27, 103, 210);
    private int dark = Color.rgb(18, 34, 57);
    private String activeDirection = null;
    private Button[] directionButtons = new Button[4];

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(dark);
        getWindow().setNavigationBarColor(dark);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(18), dp(18), dp(28));
        root.setBackgroundColor(Color.rgb(242, 246, 252));
        scroll.addView(root);

        TextView title = new TextView(this);
        title.setText("PICK & PLACE ROBOT");
        title.setTextSize(23);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setTextColor(dark);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("ESP32  •  Blynk Wi-Fi Controller");
        subtitle.setTextSize(13);
        subtitle.setTextColor(Color.DKGRAY);
        subtitle.setPadding(0, dp(4), 0, dp(16));
        root.addView(subtitle);

        addLabel(root, "BLYNK DEVICE AUTH TOKEN");
        tokenInput = new EditText(this);
        tokenInput.setSingleLine(true);
        tokenInput.setTextSize(14);
        tokenInput.setHint("Paste your Blynk Auth Token");
        tokenInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        tokenInput.setPadding(dp(12), 0, dp(12), 0);
        tokenInput.setBackground(rounded(Color.WHITE, Color.rgb(205, 215, 230), 10));
        String saved = getPreferences(MODE_PRIVATE).getString("token", "");
        tokenInput.setText(saved);
        root.addView(tokenInput, new LinearLayout.LayoutParams(-1, dp(52)));

        Button save = new Button(this);
        save.setText("SAVE TOKEN");
        styleButton(save, blue);
        LinearLayout.LayoutParams saveLp = new LinearLayout.LayoutParams(-1, dp(48));
        saveLp.topMargin = dp(8);
        root.addView(save, saveLp);
        save.setOnClickListener(v -> {
            getPreferences(MODE_PRIVATE).edit().putString("token", tokenInput.getText().toString().trim()).apply();
            setStatus("Token saved on this phone.");
        });

        addLabel(root, "MOVEMENT CONTROL");
        TextView hint = new TextView(this);
        hint.setText("Tap a direction to switch it ON; tap it again to stop.");
        hint.setTextColor(Color.DKGRAY);
        hint.setTextSize(12);
        root.addView(hint);

        String[][] grid = {{"", "Forward", ""}, {"Left", "", "Right"}, {"", "Backward", ""}};
        for (String[] row : grid) {
            LinearLayout line = new LinearLayout(this);
            line.setGravity(Gravity.CENTER);
            for (String name : row) {
                if (name.isEmpty()) {
                    View spacer = new View(this);
                    line.addView(spacer, new LinearLayout.LayoutParams(0, dp(62), 1));
                } else {
                    Button b = new Button(this);
                    b.setText(name.toUpperCase());
                    styleButton(b, blue);
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(62), 1);
                    lp.setMargins(dp(4), dp(4), dp(4), dp(4));
                    line.addView(b, lp);
                    int idx = indexOf(directions, name);
                    directionButtons[idx] = b;
                    attachToggle(b, idx);
                }
            }
            root.addView(line);
        }

        addLabel(root, "ROBOTIC ARM — SERVO CONTROL");
        TextView sliderHint = new TextView(this);
        sliderHint.setText("Move each slider, then release to send its angle (0°–180°).");
        sliderHint.setTextColor(Color.DKGRAY);
        sliderHint.setTextSize(12);
        root.addView(sliderHint);

        for (int i = 0; i < servoNames.length; i++) addServo(root, servoNames[i], servoPins[i]);

        status = new TextView(this);
        status.setText("Status: Enter your Blynk Auth Token to connect.");
        status.setTextColor(dark);
        status.setTextSize(13);
        status.setPadding(dp(12), dp(12), dp(12), dp(12));
        status.setBackground(rounded(Color.WHITE, Color.rgb(205, 215, 230), 10));
        LinearLayout.LayoutParams statusLp = new LinearLayout.LayoutParams(-1, -2);
        statusLp.topMargin = dp(18);
        root.addView(status, statusLp);

        TextView note = new TextView(this);
        note.setText("Uses the Blynk Cloud API and the V1–V8 datastreams from your project guide. Keep your Auth Token private.");
        note.setTextColor(Color.GRAY);
        note.setTextSize(11);
        note.setPadding(0, dp(12), 0, 0);
        root.addView(note);

        setContentView(scroll);
    }

    private void addServo(LinearLayout root, String name, String pin) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(12), dp(8), dp(12), dp(8));
        card.setBackground(rounded(Color.WHITE, Color.rgb(220, 228, 239), 12));
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(-1, -2);
        cardLp.topMargin = dp(9);
        root.addView(card, cardLp);

        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        TextView label = new TextView(this);
        label.setText(name + "  (" + pin + ")");
        label.setTextColor(dark);
        label.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        label.setTextSize(15);
        row.addView(label, new LinearLayout.LayoutParams(0, -2, 1));
        TextView value = new TextView(this);
        value.setText("90°");
        value.setTextColor(blue);
        value.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        row.addView(value);
        card.addView(row);

        SeekBar seek = new SeekBar(this);
        seek.setMax(180);
        seek.setProgress(90);
        card.addView(seek);
        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            int current = 90;
            public void onProgressChanged(SeekBar s, int p, boolean user) {
                current = p;
                value.setText(p + "°");
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {
                send(pin, current);
            }
        });
    }

    private void attachToggle(Button button, int index) {
        button.setOnClickListener(v -> {
            String pin = directionPins[index];
            if (pin.equals(activeDirection)) {
                send(pin, 0);
                activeDirection = null;
                button.setBackground(rounded(blue, blue, 12));
                setStatus("Robot stop command sent.");
            } else {
                if (activeDirection != null) {
                    send(activeDirection, 0);
                    for (int i = 0; i < directionPins.length; i++) {
                        if (directionPins[i].equals(activeDirection) && directionButtons[i] != null) {
                            directionButtons[i].setBackground(rounded(blue, blue, 12));
                        }
                    }
                }
                activeDirection = pin;
                send(pin, 1);
                button.setBackground(rounded(Color.rgb(15, 145, 95), Color.rgb(15, 145, 95), 12));
            }
        });
    }

    private void send(String pin, int value) {
        String token = tokenInput.getText().toString().trim();
        if (token.isEmpty()) {
            setStatus("Please paste and save your Blynk Auth Token first.");
            return;
        }
        executor.execute(() -> {
            HttpURLConnection connection = null;
            try {
                String query = "token=" + URLEncoder.encode(token, "UTF-8")
                        + "&" + pin + "=" + value;
                URL url = new URL("https://blynk.cloud/external/api/update?" + query);
                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(7000);
                connection.setReadTimeout(7000);
                int code = connection.getResponseCode();
                runOnUiThread(() -> setStatus(code >= 200 && code < 300
                        ? "Command sent: " + pin + " = " + value
                        : "Blynk response: HTTP " + code + ". Check token/device."));
            } catch (Exception e) {
                runOnUiThread(() -> setStatus("Connection error. Check internet and Blynk device."));
            } finally {
                if (connection != null) connection.disconnect();
            }
        });
    }

    private void setStatus(String message) {
        if (status != null) status.setText("Status: " + message);
    }

    private void addLabel(LinearLayout root, String text) {
        TextView label = new TextView(this);
        label.setText(text);
        label.setTextColor(dark);
        label.setTextSize(14);
        label.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        label.setPadding(0, dp(22), 0, dp(7));
        root.addView(label);
    }

    private void styleButton(Button b, int color) {
        b.setTextColor(Color.WHITE);
        b.setTextSize(12);
        b.setAllCaps(false);
        b.setBackground(rounded(color, color, 12));
        b.setPadding(dp(4), 0, dp(4), 0);
    }

    private GradientDrawable rounded(int color, int stroke, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        d.setStroke(dp(1), stroke);
        return d;
    }

    private int indexOf(String[] values, String value) {
        for (int i = 0; i < values.length; i++) if (values[i].equals(value)) return i;
        return -1;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
