package com.nuveonsys.flashlight;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final String PREFS_NAME = "flashlight_preferences";
    private static final String KEY_SLIDER_POSITION = "slider_position";

    private TorchController torchController;
    private IntensitySlider slider;
    private SharedPreferences preferences;
    private boolean errorShown;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        slider = findViewById(R.id.intensity_slider);
        preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        slider.restorePosition(preferences.getFloat(KEY_SLIDER_POSITION, 0f));
        torchController = new TorchController(this);
        if (!torchController.isAvailable()) {
            slider.setEnabled(false);
            Toast.makeText(this, R.string.torch_unavailable, Toast.LENGTH_LONG).show();
        } else if (!torchController.isStrengthSupported()) {
            Toast.makeText(this, R.string.torch_continuous_only, Toast.LENGTH_LONG).show();
        }
        slider.setOnPositionChangedListener(position -> {
            if (position <= IntensitySlider.OFF_ZONE) {
                torchController.turnOff();
                errorShown = false;
                return;
            }
            float brightness = (position - IntensitySlider.OFF_ZONE) / (1f - IntensitySlider.OFF_ZONE);
            if (torchController.setBrightness(brightness)) {
                errorShown = false;
            } else {
                slider.setActive(false);
                if (!errorShown) {
                    errorShown = true;
                    Toast.makeText(this, R.string.torch_error, Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        slider.setActive(false);
    }

    @Override
    protected void onStop() {
        preferences.edit().putFloat(KEY_SLIDER_POSITION, slider.getPosition()).apply();
        torchController.turnOff();
        slider.setActive(false);
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        torchController.release();
        super.onDestroy();
    }
}
