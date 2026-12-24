package com.ceviri.test;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioPlaybackCaptureConfiguration;
import android.media.AudioRecord;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.os.IBinder;

public class CaptureService extends Service {
    static volatile String status = "Hazır";
    private volatile boolean running;
    private MediaProjection projection;

    @Override
    public int onStartCommand(Intent intent, int flags, int id) {
        if (running) return START_NOT_STICKY;
        NotificationManager nm = getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel(
                "c", "Dinleme", NotificationManager.IMPORTANCE_LOW));
        Notification n = new Notification.Builder(this, "c")
                .setContentTitle("CeviriTest dinliyor")
                .setSmallIcon(android.R.drawable.ic_btn_speak_now)
                .build();
        startForeground(1, n,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION);
        try {
            listen(intent);
        } catch (Exception e) {
            status = "Hata: " + e.getMessage();
            stopSelf();
        }
        return START_NOT_STICKY;
    }

    private void listen(Intent intent) {
        projection = getSystemService(MediaProjectionManager.class)
                .getMediaProjection(intent.getIntExtra("result", 0),
                        intent.getParcelableExtra("data"));
        AudioPlaybackCaptureConfiguration config =
                new AudioPlaybackCaptureConfiguration.Builder(projection)
                        .addMatchingUsage(AudioAttributes.USAGE_MEDIA)
                        .addMatchingUsage(AudioAttributes.USAGE_GAME)
                        .addMatchingUsage(AudioAttributes.USAGE_UNKNOWN)
                        .build();
        AudioRecord record = new AudioRecord.Builder()
                .setAudioFormat(new AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(16000)
                        .setChannelMask(AudioFormat.CHANNEL_IN_MONO)
                        .build())
                .setBufferSizeInBytes(64000)
                .setAudioPlaybackCaptureConfig(config)
                .build();
        record.startRecording();
        running = true;
        status = "Dinliyor... YouTube'da video aç";

        new Thread(() -> {
            short[] buffer = new short[1600];
            while (running) {
                int count = record.read(buffer, 0, buffer.length);
                for (int i = 0; i < count; i++) {
                    if (Math.abs(buffer[i]) > 500) {
                        status = "EVET! Ses duyuldu ✅";
                    }
                }
            }
            record.stop();
            record.release();
        }).start();
    }

    @Override
    public void onDestroy() {
        running = false;
        if (projection != null) projection.stop();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
