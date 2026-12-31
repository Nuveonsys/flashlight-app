package com.nuveonsys.flashlight;

import android.app.Service;
import android.content.Intent;
import android.content.SharedPreferences;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.IBinder;

public final class ChopTorchService extends Service implements SensorEventListener {
    public static final String ACTION_START = "com.nuveonsys.flashlight.START";
    public static final String ACTION_STOP = "com.nuveonsys.flashlight.STOP";
    public static volatile boolean running = false;

    private SensorManager sensors;
    private TorchController torch;
    private HapticController haptics;
    private PocketDetector pocket;
    private ChopDetector detector;
    private SharedPreferences preferences;
    private float gyro;
    private boolean gyroPresent;
    private boolean gestures = true;
    private boolean haptic = true;
    private boolean protectPocket = true;

    private final SharedPreferences.OnSharedPreferenceChangeListener settingsListener =
            (prefs, key) -> loadSettings();

    @Override
    public void onCreate() {
        super.onCreate();
        sensors = (SensorManager) getSystemService(SENSOR_SERVICE);
        torch = new TorchController(this);
        haptics = new HapticController(this);
        pocket = new PocketDetector(this);
        preferences = getSharedPreferences(AppSettings.PREFS_NAME, MODE_PRIVATE);
        loadSettings();
        preferences.registerOnSharedPreferenceChangeListener(settingsListener);
    }

    private void loadSettings() {
        gestures = preferences.getBoolean(AppSettings.KEY_GESTURES, true);
        haptic = preferences.getBoolean(AppSettings.KEY_HAPTICS, true);
        protectPocket = preferences.getBoolean(AppSettings.KEY_POCKET, true);
        float sensitivity = preferences.getFloat(AppSettings.KEY_SENSITIVITY, AppSettings.DEFAULT_SENSITIVITY);
        long cooldown = preferences.getLong(AppSettings.KEY_COOLDOWN, AppSettings.DEFAULT_COOLDOWN);
        if (detector == null) {
            detector = new ChopDetector(sensitivity, cooldown);
        } else {
            detector.configure(sensitivity, cooldown);
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && ACTION_STOP.equals(intent.getAction())) {
            stopSelf();
            return START_NOT_STICKY;
        }
        NotificationHelper.create(this);
        startForeground(NotificationHelper.ID, NotificationHelper.notification(this));
        if (!running) {
            running = true;
            Sensor accelerometer = sensors.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            if (accelerometer != null) {
                sensors.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_GAME);
            }
            Sensor gyroscope = sensors.getDefaultSensor(Sensor.TYPE_GYROSCOPE);
            gyroPresent = gyroscope != null;
            if (gyroPresent) {
                sensors.registerListener(this, gyroscope, SensorManager.SENSOR_DELAY_GAME);
            }
        }
        return START_NOT_STICKY;
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_GYROSCOPE) {
            gyro = Math.abs(event.values[0]) + Math.abs(event.values[1]);
            return;
        }
        if (event.sensor.getType() != Sensor.TYPE_ACCELEROMETER || !gestures) {
            return;
        }
        Float gyroValue = gyroPresent ? gyro : null;
        boolean chop = detector.onSample(
                event.values[0], event.values[1], event.values[2], gyroValue, System.currentTimeMillis());
        if (chop && (!protectPocket || !pocket.isLikelyPocket())) {
            if (torch.toggle() && haptic) {
                haptics.pulse(torch.isEnabled());
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }

    @Override
    public void onDestroy() {
        running = false;
        if (sensors != null) {
            sensors.unregisterListener(this);
        }
        if (preferences != null) {
            preferences.unregisterOnSharedPreferenceChangeListener(settingsListener);
        }
        if (pocket != null) {
            pocket.close();
        }
        if (torch != null) {
            torch.turnOff();
            torch.close();
        }
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
