package com.nuveonsys.flashlight;

public final class ChopDetector {
    private float sensitivity;
    private long cooldownMs;
    private long firstAt;
    private int firstSign;
    private long lastTrigger;

    public ChopDetector(float sensitivity, long cooldownMs) {
        configure(sensitivity, cooldownMs);
    }

    public void configure(float sensitivity, long cooldownMs) {
        this.sensitivity = sensitivity;
        this.cooldownMs = cooldownMs;
        reset();
    }

    public void reset() {
        firstAt = 0L;
        firstSign = 0;
    }

    public boolean onSample(float x, float y, float z, Float gyro, long timeMs) {
        float horizontal = (float) Math.sqrt(x * x + y * y);
        float threshold = 8.5f + (1f - sensitivity) * 11f;
        if (horizontal < threshold || Math.abs(z) > 15f || (gyro != null && gyro < 0.15f)) {
            return false;
        }
        int sign = (y + x * 0.20f) >= 0 ? 1 : -1;
        if (firstAt == 0L || timeMs - firstAt > 700 || sign == firstSign) {
            firstAt = timeMs;
            firstSign = sign;
            return false;
        }
        boolean hit = lastTrigger == 0L || timeMs - lastTrigger > cooldownMs;
        firstAt = 0L;
        firstSign = 0;
        if (hit) {
            lastTrigger = timeMs;
        }
        return hit;
    }
}
