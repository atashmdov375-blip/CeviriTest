package com.ceviri.test;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.projection.MediaProjectionManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private TextView text;

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);

        text = new TextView(this);
        text.setTextSize(22);
        text.setGravity(Gravity.CENTER);

        Button start = new Button(this);
        start.setText("Başlat");
        start.setOnClickListener(v -> askPermissions());

        Button stop = new Button(this);
        stop.setText("Durdur");
        stop.setOnClickListener(v ->
                stopService(new Intent(this, CaptureService.class)));

        layout.addView(text);
        layout.addView(start);
        layout.addView(stop);
        setContentView(layout);

        handler.post(new Runnable() {
            public void run() {
                text.setText(CaptureService.status);
                handler.postDelayed(this, 500);
            }
        });
    }

    private void askPermissions() {
        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(new String[]{
                    Manifest.permission.RECORD_AUDIO,
                    Manifest.permission.POST_NOTIFICATIONS}, 1);
        } else {
            requestPermissions(new String[]{
                    Manifest.permission.RECORD_AUDIO}, 1);
        }
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] p, int[] r) {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                == PackageManager.PERMISSION_GRANTED) {
            MediaProjectionManager m =
                    getSystemService(MediaProjectionManager.class);
            startActivityForResult(m.createScreenCaptureIntent(), 2);
        }
    }

    @Override
    protected void onActivityResult(int code, int result, Intent data) {
        if (code == 2 && result == RESULT_OK) {
            Intent i = new Intent(this, CaptureService.class);
            i.putExtra("result", result);
            i.putExtra("data", data);
            startForegroundService(i);
        }
    }
}
