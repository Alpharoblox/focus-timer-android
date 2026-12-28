package com.nexus.ai;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.media.projection.MediaProjectionManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private static final int REQUEST_CAPTURE = 4101;
    private TextView status;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(0xFF050505);
        getWindow().setNavigationBarColor(0xFF050505);
        buildUi();
    }

    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(28, 48, 28, 28);
        root.setBackgroundColor(0xFF050505);

        TextView brand = new TextView(this);
        brand.setText("NEXUS AI");
        brand.setTextColor(0xFFFFFFFF);
        brand.setTextSize(30);
        brand.setGravity(Gravity.CENTER);
        brand.setPadding(0, 12, 0, 8);
        root.addView(brand);

        TextView subtitle = new TextView(this);
        subtitle.setText("ROBLOX COMPANION  •  LOCAL SCREEN BRIDGE");
        subtitle.setTextColor(0xFF888888);
        subtitle.setTextSize(11);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 0, 0, 32);
        root.addView(subtitle);

        status = new TextView(this);
        status.setText("Screen sharing is off");
        status.setTextColor(0xFFBDBDBD);
        status.setTextSize(15);
        status.setGravity(Gravity.CENTER);
        status.setPadding(12, 24, 12, 24);
        root.addView(status);

        Button start = new Button(this);
        start.setText("START SCREEN CAPTURE");
        start.setOnClickListener(v -> requestCapture());
        root.addView(start);

        Button stop = new Button(this);
        stop.setText("STOP CAPTURE");
        stop.setOnClickListener(v -> {
            Intent i = new Intent(this, ScreenCaptureService.class);
            i.setAction(ScreenCaptureService.ACTION_STOP);
            startService(i);
            status.setText("Screen sharing stopped");
        });
        root.addView(stop);

        TextView note = new TextView(this);
        note.setText("Android will show a system permission prompt. Capture only starts after you approve it. This build checks screen capture locally; AI streaming and game controls are not connected yet.");
        note.setTextColor(0xFF777777);
        note.setTextSize(12);
        note.setPadding(4, 28, 4, 0);
        root.addView(note);

        setContentView(root);
    }

    private void requestCapture() {
        MediaProjectionManager manager =
            (MediaProjectionManager) getSystemService(Context.MEDIA_PROJECTION_SERVICE);
        startActivityForResult(manager.createScreenCaptureIntent(), REQUEST_CAPTURE);
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CAPTURE && resultCode == RESULT_OK && data != null) {
            Intent service = new Intent(this, ScreenCaptureService.class);
            service.putExtra(ScreenCaptureService.EXTRA_RESULT_CODE, resultCode);
            service.putExtra(ScreenCaptureService.EXTRA_DATA, data);
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(service);
            else startService(service);
            status.setText("Screen capture is active");
        } else if (requestCode == REQUEST_CAPTURE) {
            status.setText("Permission was not granted");
        }
    }
}
