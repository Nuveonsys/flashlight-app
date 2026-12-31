package com.nuveonsys.flashlight;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

public class MainActivity extends Activity {
    private TorchController torchController;
    private ImageButton torchButton;
    private View torchHalo;
    private TextView torchStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        torchController = new TorchController(this);
        torchButton = findViewById(R.id.torch_button);
        torchHalo = findViewById(R.id.torch_halo);
        torchStatus = findViewById(R.id.torch_status);
        torchController.setOnTorchStateChangedListener(this::updateTorchUi);
        torchButton.setOnClickListener(v -> torchController.toggle());
    }

    @Override
    protected void onStart() {
        super.onStart();
        torchController.turnOn();
    }

    @Override
    protected void onStop() {
        torchController.turnOff();
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        torchController.close();
        super.onDestroy();
    }

    private void updateTorchUi(boolean enabled, boolean available) {
        boolean on = enabled && available;
        torchButton.setEnabled(available);
        torchHalo.setVisibility(on ? View.VISIBLE : View.GONE);
        torchButton.setAlpha(on ? 1f : 0.45f);
        torchStatus.setText(on ? R.string.torch_on : R.string.torch_off);
    }
}
