package com.nuveonsys.flashlight;

import android.content.Context;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;

public final class TorchController {
    public interface OnTorchStateChangedListener {
        void onTorchStateChanged(boolean enabled, boolean available);
    }

    private final CameraManager cameraManager;
    private String cameraId;
    private boolean available;
    private boolean enabled;
    private OnTorchStateChangedListener listener;

    private final CameraManager.TorchCallback callback = new CameraManager.TorchCallback() {
        @Override
        public void onTorchModeChanged(String id, boolean on) {
            if (id.equals(cameraId)) {
                enabled = on;
                notifyState();
            }
        }

        @Override
        public void onTorchModeUnavailable(String id) {
            if (id.equals(cameraId)) {
                available = false;
                enabled = false;
                notifyState();
            }
        }
    };

    public TorchController(Context context) {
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
            available = cameraId != null;
            cameraManager.registerTorchCallback(callback, null);
        } catch (CameraAccessException | SecurityException e) {
            available = false;
        }
        notifyState();
    }

    public void setOnTorchStateChangedListener(OnTorchStateChangedListener listener) {
        this.listener = listener;
        notifyState();
    }

    private void notifyState() {
        if (listener != null) {
            listener.onTorchStateChanged(enabled, available);
        }
    }

    public boolean isEnabled() {
        return enabled;
    }

    public boolean isAvailable() {
        return available;
    }

    public boolean toggle() {
        if (!available || cameraId == null) {
            return false;
        }
        boolean next = !enabled;
        try {
            cameraManager.setTorchMode(cameraId, next);
            enabled = next;
            notifyState();
            return true;
        } catch (CameraAccessException | SecurityException | IllegalArgumentException e) {
            return false;
        }
    }

    public void turnOff() {
        if (cameraId == null) {
            return;
        }
        try {
            cameraManager.setTorchMode(cameraId, false);
            enabled = false;
            notifyState();
        } catch (CameraAccessException | SecurityException | IllegalArgumentException ignored) {
        }
    }

    public void close() {
        if (cameraManager != null) {
            try {
                cameraManager.unregisterTorchCallback(callback);
            } catch (IllegalArgumentException ignored) {
            }
        }
        listener = null;
    }
}
