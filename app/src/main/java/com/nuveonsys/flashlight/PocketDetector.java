package com.nuveonsys.flashlight;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;

public final class PocketDetector implements SensorEventListener {
    private final SensorManager sensorManager;
    private boolean near;
    private boolean dark;

    public PocketDetector(Context context) {
        sensorManager = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
        Sensor proximity = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY);
        Sensor light = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT);
        if (proximity != null) {
            sensorManager.registerListener(this, proximity, SensorManager.SENSOR_DELAY_NORMAL);
        }
        if (light != null) {
            sensorManager.registerListener(this, light, SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    public boolean isLikelyPocket() {
        return near && dark;
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_PROXIMITY) {
            near = event.values[0] < event.sensor.getMaximumRange();
        } else if (event.sensor.getType() == Sensor.TYPE_LIGHT) {
            dark = event.values[0] < 8f;
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }

    public void close() {
        sensorManager.unregisterListener(this);
    }
}
