package com.nuveonsys.flashlight;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private TorchController torchController;
    private SharedPreferences preferences;
    private TextView torchStatus;
    private TextView monitoringStatus;
    private Button toggleMonitoring;
    private CheckBox gestures;
    private CheckBox haptics;
    private CheckBox pocket;
    private SeekBar sensitivity;
    private SeekBar cooldown;
    private TextView sensitivityLabel;
    private TextView cooldownLabel;
    private boolean loadingControls;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        preferences = getSharedPreferences(AppSettings.PREFS_NAME, MODE_PRIVATE);
        torchController = new TorchController(this);
        torchStatus = findViewById(R.id.torch_status);
        monitoringStatus = findViewById(R.id.monitoring_status);
        toggleMonitoring = findViewById(R.id.toggle_monitoring);
        Button toggleTorch = findViewById(R.id.toggle_torch);
        gestures = findViewById(R.id.gestures);
        haptics = findViewById(R.id.haptics);
        pocket = findViewById(R.id.pocket);
        sensitivity = findViewById(R.id.sensitivity);
        cooldown = findViewById(R.id.cooldown);
        sensitivityLabel = findViewById(R.id.sensitivity_label);
        cooldownLabel = findViewById(R.id.cooldown_label);

        torchController.setOnTorchStateChangedListener((enabled, available) -> {
            toggleTorch.setEnabled(available);
            if (!available) {
                torchStatus.setText(R.string.torch_unavailable);
            } else {
                torchStatus.setText(enabled ? R.string.torch_on : R.string.torch_off);
            }
        });
        toggleTorch.setOnClickListener(v -> {
            if (!torchController.toggle()) {
                Toast.makeText(this, R.string.torch_error, Toast.LENGTH_SHORT).show();
            }
        });
        toggleMonitoring.setOnClickListener(v -> toggleMonitoring());
        loadControls();
        bindSettings();
        updateMonitoringStatus();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateMonitoringStatus();
    }

    private void toggleMonitoring() {
        if (ChopTorchService.running) {
            stopService(new Intent(this, ChopTorchService.class));
        } else {
            startForegroundService(new Intent(this, ChopTorchService.class)
                    .setAction(ChopTorchService.ACTION_START));
        }
        toggleMonitoring.postDelayed(this::updateMonitoringStatus, 500);
    }

    private void updateMonitoringStatus() {
        boolean running = ChopTorchService.running;
        monitoringStatus.setText(running ? R.string.monitoring_active : R.string.monitoring_paused);
        toggleMonitoring.setText(running ? R.string.stop_monitoring : R.string.start_monitoring);
    }

    private void loadControls() {
        loadingControls = true;
        gestures.setChecked(preferences.getBoolean(AppSettings.KEY_GESTURES, true));
        haptics.setChecked(preferences.getBoolean(AppSettings.KEY_HAPTICS, true));
        pocket.setChecked(preferences.getBoolean(AppSettings.KEY_POCKET, true));
        float sensitivityValue = preferences.getFloat(
                AppSettings.KEY_SENSITIVITY, AppSettings.DEFAULT_SENSITIVITY);
        long cooldownValue = preferences.getLong(
                AppSettings.KEY_COOLDOWN, AppSettings.DEFAULT_COOLDOWN);
        sensitivity.setProgress(Math.round((sensitivityValue - 0.2f) / 0.8f * 100));
        cooldown.setProgress((int) (cooldownValue - 500));
        updateSensitivityLabel(sensitivityValue);
        updateCooldownLabel(cooldownValue);
        loadingControls = false;
    }

    private void bindSettings() {
        gestures.setOnCheckedChangeListener((button, checked) -> {
            if (!loadingControls) {
                preferences.edit().putBoolean(AppSettings.KEY_GESTURES, checked).apply();
            }
        });
        haptics.setOnCheckedChangeListener((button, checked) -> {
            if (!loadingControls) {
                preferences.edit().putBoolean(AppSettings.KEY_HAPTICS, checked).apply();
            }
        });
        pocket.setOnCheckedChangeListener((button, checked) -> {
            if (!loadingControls) {
                preferences.edit().putBoolean(AppSettings.KEY_POCKET, checked).apply();
            }
        });
        sensitivity.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && !loadingControls) {
                    float value = 0.2f + progress / 100f * 0.8f;
                    preferences.edit().putFloat(AppSettings.KEY_SENSITIVITY, value).apply();
                    updateSensitivityLabel(value);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
        cooldown.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && !loadingControls) {
                    long value = 500 + progress;
                    preferences.edit().putLong(AppSettings.KEY_COOLDOWN, value).apply();
                    updateCooldownLabel(value);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
    }

    private void updateSensitivityLabel(float value) {
        sensitivityLabel.setText(getString(R.string.sensitivity_value, Math.round(value * 100)));
    }

    private void updateCooldownLabel(long value) {
        cooldownLabel.setText(getString(R.string.cooldown_value, value));
    }

    @Override
    protected void onDestroy() {
        torchController.close();
        super.onDestroy();
    }
}
