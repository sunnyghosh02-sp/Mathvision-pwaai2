package com.mathvision.ai;

import android.app.Activity;
import android.content.Intent;
import android.media.projection.MediaProjectionManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Color;
import android.view.Gravity;
import android.view.ViewGroup;

public class MainActivity extends Activity {
    private static final int REQUEST_CAPTURE = 4101;
    private MediaProjectionManager projectionManager;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(5,8,15));
        getWindow().setNavigationBarColor(Color.rgb(5,8,15));
        projectionManager = (MediaProjectionManager)getSystemService(MEDIA_PROJECTION_SERVICE);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(28,36,28,24);
        root.setBackgroundColor(Color.rgb(5,8,15));

        TextView title = new TextView(this);
        title.setText("MATHVISION AI");
        title.setTextColor(Color.rgb(53,229,255));
        title.setTextSize(25);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0,12,0,8);
        root.addView(title, new LinearLayout.LayoutParams(-1,-2));

        TextView info = new TextView(this);
        info.setText("LIVE MATHEMATICS READER\\n\\n1. Grant overlay permission.\\n2. Start screen sharing.\\n3. Android will show its screen-capture consent dialog.\\n4. A floating answer panel will appear when recognition is connected.");
        info.setTextColor(Color.LTGRAY);
        info.setTextSize(15);
        info.setPadding(0,24,0,28);
        root.addView(info);

        Button overlay = button("Grant floating-window permission");
        overlay.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
                startActivity(i);
            }
        });
        root.addView(overlay, params());

        Button start = button("Start screen sharing");
        start.setOnClickListener(v -> startActivityForResult(projectionManager.createScreenCaptureIntent(), REQUEST_CAPTURE));
        root.addView(start, params());

        Button stop = button("Stop sharing");
        stop.setOnClickListener(v -> stopService(new Intent(this, CaptureService.class)));
        root.addView(stop, params());

        TextView note = new TextView(this);
        note.setText("\\nPrototype shell: capture consent and overlay plumbing are implemented. OCR-to-answer integration and a signed APK build are still pending.");
        note.setTextColor(Color.rgb(255,195,110));
        note.setTextSize(12);
        root.addView(note);
        setContentView(root);
    }

    private Button button(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(Color.WHITE);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(16,65,91)));
        return b;
    }
    private LinearLayout.LayoutParams params() {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1,-2);
        p.bottomMargin = 14;
        return p;
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode,resultCode,data);
        if (requestCode == REQUEST_CAPTURE && resultCode == RESULT_OK && data != null) {
            Intent service = new Intent(this, CaptureService.class);
            service.putExtra("resultCode", resultCode);
            service.putExtra("data", data);
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(service); else startService(service);
            if (Settings.canDrawOverlays(this)) startService(new Intent(this, OverlayService.class));
        }
    }
}
