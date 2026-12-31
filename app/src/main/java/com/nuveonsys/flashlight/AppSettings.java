package com.nuveonsys.flashlight;

public final class AppSettings {
    public static final String PREFS_NAME = "choptorch_settings";
    public static final String KEY_GESTURES = "gestures";
    public static final String KEY_HAPTICS = "haptics";
    public static final String KEY_POCKET = "pocket";
    public static final String KEY_SENSITIVITY = "sensitivity";
    public static final String KEY_COOLDOWN = "cooldown";
    public static final float DEFAULT_SENSITIVITY = 0.65f;
    public static final long DEFAULT_COOLDOWN = 850L;

    private AppSettings() {
    }
}
