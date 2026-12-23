package com.myalarm.app;

import android.content.Context;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

/** The phone's LED flashlight. No camera permission needed. */
public class Torch {
    private final CameraManager cm;
    private String camId;
    private final Handler h = new Handler(Looper.getMainLooper());
    private Runnable step;
    private boolean lit;

    public Torch(Context c) {
        cm = c.getSystemService(CameraManager.class);
        try {
            for (String id : cm.getCameraIdList()) {
                Boolean f = cm.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE);
                if (f != null && f) {
                    camId = id;
                    break;
                }
            }
        } catch (Exception e) {
            Log.e("MyAlarm", "No camera access", e);
        }
    }

    public boolean available() {
        return camId != null;
    }

    private void set(boolean on) {
        if (camId == null) return;
        try {
            cm.setTorchMode(camId, on);
            lit = on;
        } catch (Exception e) {
            Log.e("MyAlarm", "Torch busy", e);
        }
    }

    public void on() {
        cancelBlink();
        set(true);
    }

    public void blink(final int ms) {
        cancelBlink();
        step = new Runnable() {
            @Override
            public void run() {
                set(!lit);
                h.postDelayed(this, ms);
            }
        };
        h.post(step);
    }

    private void cancelBlink() {
        if (step != null) h.removeCallbacks(step);
        step = null;
    }

    /** Turns the light off, but only if this object was using it. */
    public void off() {
        boolean used = lit || step != null;
        cancelBlink();
        if (used) set(false);
    }
}
