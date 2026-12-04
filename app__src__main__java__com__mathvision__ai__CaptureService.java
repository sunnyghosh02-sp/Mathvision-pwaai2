package com.mathvision.ai;

import android.app.*;
import android.content.*;
import android.hardware.display.*;
import android.media.Image;
import android.media.ImageReader;
import android.media.projection.*;
import android.os.*;
import android.graphics.PixelFormat;

public class CaptureService extends Service {
    private MediaProjection projection;
    private VirtualDisplay display;
    private ImageReader reader;

    @Override public void onCreate() { super.onCreate(); createChannel(); }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent == null) { stopSelf(); return START_NOT_STICKY; }
        int resultCode = intent.getIntExtra("resultCode", Activity.RESULT_CANCELED);
        Intent data = intent.getParcelableExtra("data");
        Notification notification = new Notification.Builder(this, "mathvision_capture")
            .setContentTitle("MATHVISION AI is sharing your screen")
            .setContentText("Screen capture is active. Stop it from the app or notification.")
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .setOngoing(true).build();
        startForeground(7, notification);
        MediaProjectionManager mgr = (MediaProjectionManager)getSystemService(MEDIA_PROJECTION_SERVICE);
        projection = mgr.getMediaProjection(resultCode, data);
        if (projection == null) { stopSelf(); return START_NOT_STICKY; }

        DisplayMetricsHolder metrics = DisplayMetricsHolder.from(this);
        reader = ImageReader.newInstance(metrics.width, metrics.height, PixelFormat.RGBA_8888, 2);
        display = projection.createVirtualDisplay("MathVisionCapture", metrics.width, metrics.height,
            metrics.density, DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            reader.getSurface(), null, null);

        // TODO: Add ImageReader listener, frame throttling, ML Kit TextRecognizer,
        // mathematical expression extraction, safe local calculation and overlay updates.
        projection.registerCallback(new MediaProjection.Callback() {
            @Override public void onStop() { stopSelf(); }
        }, null);
        return START_NOT_STICKY;
    }

    private void createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel c = new NotificationChannel("mathvision_capture",
                "Screen capture", NotificationManager.IMPORTANCE_LOW);
            ((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(c);
        }
    }
    @Override public void onDestroy() {
        if (display != null) display.release();
        if (reader != null) reader.close();
        if (projection != null) projection.stop();
        super.onDestroy();
    }
    @Override public android.os.IBinder onBind(Intent i) { return null; }
}
