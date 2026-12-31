package com.nuveonsys.flashlight;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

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
        torchButton.setOnClickListener(v -> {
            if (!torchController.toggle()) {
                Toast.makeText(this, R.string.torch_error, Toast.LENGTH_SHORT).show();
            }
        });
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
        torchButton.setEnabled(available);
        torchHalo.setVisibility(enabled && available ? View.VISIBLE : View.GONE);
        torchButton.setAlpha(enabled && available ? 1f : 0.45f);
        if (!available) {
            torchStatus.setText(R.string.torch_unavailable);
        } else {
            torchStatus.setText(enabled ? R.string.torch_on : R.string.torch_off);
        }
    }
}
