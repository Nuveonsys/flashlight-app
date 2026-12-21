package com.nuveonsys.flashlight;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Toast;

public class MainActivity extends Activity {
    private TorchController torchController;
    private IntensitySlider slider;
    private boolean errorShown;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        slider = findViewById(R.id.intensity_slider);
        torchController = new TorchController(this);
        if (!torchController.isAvailable()) {
            slider.setEnabled(false);
            Toast.makeText(this, R.string.torch_unavailable, Toast.LENGTH_LONG).show();
        }
        slider.setOnPositionChangedListener(position -> {
            if (torchController.setBrightness(position)) {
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
