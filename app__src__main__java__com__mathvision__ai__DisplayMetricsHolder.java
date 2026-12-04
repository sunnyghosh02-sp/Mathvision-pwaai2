package com.mathvision.ai;
import android.content.Context;
import android.util.DisplayMetrics;
import android.view.WindowManager;
import android.os.Build;
public class DisplayMetricsHolder {
    public int width,height,density;
    public static DisplayMetricsHolder from(Context c) {
        DisplayMetrics d = new DisplayMetrics();
        WindowManager wm=(WindowManager)c.getSystemService(Context.WINDOW_SERVICE);
        if (Build.VERSION.SDK_INT >= 30) {
            android.view.Display display=wm.getDefaultDisplay();
            display.getRealMetrics(d);
        } else wm.getDefaultDisplay().getRealMetrics(d);
        DisplayMetricsHolder h=new DisplayMetricsHolder();
        h.width=d.widthPixels; h.height=d.heightPixels; h.density=d.densityDpi;
        return h;
    }
}
