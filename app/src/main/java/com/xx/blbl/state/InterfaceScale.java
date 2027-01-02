package com.xx.blbl.state;

import android.content.Context;

public enum InterfaceScale {
    STANDARD(100),
    LARGE(115),
    EXTRA_LARGE(130);

    private static final String KEY = "interfaceScale";
    private final int percent;

    InterfaceScale(int percent) {
        this.percent = percent;
    }

    public static InterfaceScale read(Context context) {
        int saved = context.getSharedPreferences("BLBL", Context.MODE_PRIVATE).getInt(KEY, 100);
        for (InterfaceScale scale : values()) {
            if (scale.percent == saved) return scale;
        }
        return STANDARD;
    }

    public void save(Context context) {
        context.getSharedPreferences("BLBL", Context.MODE_PRIVATE).edit().putInt(KEY, percent).apply();
    }

    public String label() {
        return percent + "%";
    }

    public float factor() {
        return percent / 100f;
    }

    public int gridColumns(int standardColumns) {
        return Math.max(1, standardColumns * 100 / percent);
    }
}
