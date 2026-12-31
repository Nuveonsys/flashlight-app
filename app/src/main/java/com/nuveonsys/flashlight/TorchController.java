package com.nuveonsys.flashlight;

import android.content.Context;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;

final class TorchController {
    private final CameraManager cameraManager;
    private String cameraId;
    private boolean available;
    private boolean strengthSupported;
    private int minStrength = 1;
    private int maxStrength = 1;
    private int appliedStrength = -1;
    private boolean torchOn;
    private boolean released;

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
            if (maximum != null && maximum > 1) {
                strengthSupported = true;
                maxStrength = maximum;
                minStrength = defaultLevel == null ? 1 : defaultLevel;
                if (minStrength < 1 || minStrength >= maxStrength) {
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

    boolean isStrengthSupported() {
        return strengthSupported;
    }

    boolean setBrightness(float fraction) {
        if (!available || released) {
            return false;
        }
        fraction = Math.max(0f, Math.min(1f, fraction));
        if (!strengthSupported) {
            return setContinuousTorch();
        }
        int strength = minStrength + Math.round(fraction * (maxStrength - minStrength));
        if (torchOn && strength == appliedStrength) {
            return true;
        }
        try {
            cameraManager.turnOnTorchWithStrengthLevel(cameraId, strength);
            torchOn = true;
            appliedStrength = strength;
            return true;
        } catch (CameraAccessException | SecurityException | IllegalArgumentException e) {
            turnOff();
            return false;
        }
    }

    private boolean setContinuousTorch() {
        if (torchOn) {
            return true;
        }
        try {
            cameraManager.setTorchMode(cameraId, true);
            torchOn = true;
            return true;
        } catch (CameraAccessException | SecurityException | IllegalArgumentException e) {
            turnOff();
            return false;
        }
    }

    void turnOff() {
        torchOn = false;
        appliedStrength = -1;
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
