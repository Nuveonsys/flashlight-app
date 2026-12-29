package com.nuveonsys.flashlight;

import android.content.Context;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.os.Handler;
import android.os.Looper;

final class TorchController {
    private static final long PULSE_PERIOD_MS = 200L;

    private final CameraManager cameraManager;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private String cameraId;
    private boolean available;
    private boolean strengthSupported;
    private int minStrength = 1;
    private int maxStrength = 1;
    private int appliedStrength = -1;
    private float appliedFraction = -1f;
    private boolean torchOn;
    private boolean pulsing;
    private boolean pulseVisible;
    private long pulseOnDuration;
    private boolean released;

    private final Runnable pulseTask = new Runnable() {
        @Override
        public void run() {
            if (!pulsing || released) {
                return;
            }
            pulseVisible = !pulseVisible;
            try {
                cameraManager.setTorchMode(cameraId, pulseVisible);
                torchOn = pulseVisible;
                handler.postDelayed(this, pulseVisible ? pulseOnDuration : PULSE_PERIOD_MS - pulseOnDuration);
            } catch (CameraAccessException | SecurityException e) {
                pulsing = false;
                torchOn = false;
            }
        }
    };

    TorchController(Context context) {
        cameraManager = (CameraManager) context.getSystemService(Context.CAMERA_SERVICE);
        initialize();
    }

    private void initialize() {
        if (cameraManager == null) {
            return;
        }
        try {
            String fallbackId = null;
            for (String id : cameraManager.getCameraIdList()) {
                CameraCharacteristics characteristics = cameraManager.getCameraCharacteristics(id);
                Boolean flash = characteristics.get(CameraCharacteristics.FLASH_INFO_AVAILABLE);
                if (flash == null || !flash) {
                    continue;
                }
                if (fallbackId == null) {
                    fallbackId = id;
                }
                Integer facing = characteristics.get(CameraCharacteristics.LENS_FACING);
                if (facing != null && facing == CameraCharacteristics.LENS_FACING_BACK) {
                    cameraId = id;
                    break;
                }
            }
            if (cameraId == null) {
                cameraId = fallbackId;
            }
            if (cameraId == null) {
                return;
            }
            CameraCharacteristics characteristics = cameraManager.getCameraCharacteristics(cameraId);
            Integer maximum = characteristics.get(CameraCharacteristics.FLASH_INFO_STRENGTH_MAXIMUM_LEVEL);
            Integer defaultLevel = characteristics.get(CameraCharacteristics.FLASH_INFO_STRENGTH_DEFAULT_LEVEL);
            if (maximum != null && maximum >= 3) {
                strengthSupported = true;
                maxStrength = maximum;
                minStrength = defaultLevel == null ? 1 : defaultLevel;
                if (minStrength < 1 || maxStrength - minStrength < 2) {
                    minStrength = 1;
                }
            }
            available = true;
        } catch (CameraAccessException | SecurityException e) {
            available = false;
        }
    }

    boolean isAvailable() {
        return available;
    }

    boolean setBrightness(float fraction) {
        if (!available || released) {
            return false;
        }
        fraction = Math.max(0f, Math.min(1f, fraction));
        if (strengthSupported) {
            return setStrength(fraction);
        }
        return setPulse(fraction);
    }

    private boolean setStrength(float fraction) {
        int strength = minStrength + Math.round(fraction * (maxStrength - minStrength));
        if (torchOn && !pulsing && strength == appliedStrength) {
            return true;
        }
        try {
            handler.removeCallbacks(pulseTask);
            pulsing = false;
            cameraManager.turnOnTorchWithStrengthLevel(cameraId, strength);
            torchOn = true;
            appliedStrength = strength;
            appliedFraction = fraction;
            return true;
        } catch (CameraAccessException | SecurityException | IllegalArgumentException e) {
            turnOff();
            return false;
        }
    }

    private boolean setPulse(float fraction) {
        if (torchOn && pulsing && Math.abs(fraction - appliedFraction) < 0.05f) {
            return true;
        }
        if (torchOn && !pulsing && fraction >= 0.99f && appliedFraction >= 0.99f) {
            return true;
        }
        try {
            handler.removeCallbacks(pulseTask);
            pulsing = false;
            float duty = 0.1f + 0.9f * fraction;
            if (duty >= 0.995f) {
                cameraManager.setTorchMode(cameraId, true);
                torchOn = true;
                pulseVisible = true;
                appliedFraction = fraction;
                return true;
            }
            pulseOnDuration = Math.max(10L, Math.round(PULSE_PERIOD_MS * duty));
            pulsing = true;
            pulseVisible = true;
            torchOn = true;
            cameraManager.setTorchMode(cameraId, true);
            appliedFraction = fraction;
            handler.postDelayed(pulseTask, pulseOnDuration);
            return true;
        } catch (CameraAccessException | SecurityException | IllegalArgumentException e) {
            turnOff();
            return false;
        }
    }

    void turnOff() {
        pulsing = false;
        handler.removeCallbacks(pulseTask);
        pulseVisible = false;
        torchOn = false;
        appliedStrength = -1;
        appliedFraction = -1f;
        if (cameraId == null) {
            return;
        }
        try {
            cameraManager.setTorchMode(cameraId, false);
        } catch (CameraAccessException | SecurityException | IllegalArgumentException ignored) {
        }
    }

    void release() {
        released = true;
        turnOff();
    }
}
