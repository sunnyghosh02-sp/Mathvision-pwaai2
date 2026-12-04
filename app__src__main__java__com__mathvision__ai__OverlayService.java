package com.mathvision.ai;

import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.IBinder;
import android.view.*;
import android.widget.*;

public class OverlayService extends Service {
    private WindowManager wm;
    private View panel;
    @Override public void onCreate() {
        super.onCreate();
        if (!android.provider.Settings.canDrawOverlays(this)) { stopSelf(); return; }
        wm=(WindowManager)getSystemService(WINDOW_SERVICE);
        LinearLayout box=new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(18,12,18,12);
        box.setBackgroundColor(Color.rgb(8,22,37));
        TextView label=new TextView(this); label.setText("MATHVISION · LIVE"); label.setTextColor(Color.rgb(53,229,255)); label.setTextSize(11);
        TextView answer=new TextView(this); answer.setText("Waiting for calculation…"); answer.setTextColor(Color.WHITE); answer.setTextSize(17);
        box.addView(label); box.addView(answer);
        panel=box;
        int type=android.os.Build.VERSION.SDK_INT >= 26 ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY : WindowManager.LayoutParams.TYPE_PHONE;
        WindowManager.LayoutParams p=new WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
            type, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT);
        p.gravity=Gravity.TOP|Gravity.END; p.x=18; p.y=180;
        wm.addView(panel,p);
        // TODO: Connect OCR results from CaptureService and update answer TextView.
    }
    @Override public void onDestroy(){ if(wm!=null && panel!=null) wm.removeView(panel); super.onDestroy(); }
    @Override public IBinder onBind(Intent i){return null;}
}
