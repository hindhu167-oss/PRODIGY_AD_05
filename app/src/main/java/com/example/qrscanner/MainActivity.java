package com.example.qrscanner;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.mlkit.vision.codescanner.GmsBarcodeScanner;
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning;

public class MainActivity extends AppCompatActivity {

    private TextView resultText;
    private Button openButton;
    private String result = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        resultText = findViewById(R.id.resultText);
        openButton = findViewById(R.id.openButton);
        Button scanButton = findViewById(R.id.scanButton);

        // Keep the result when the screen rotates
        if (savedInstanceState != null) {
            showResult(savedInstanceState.getString("result", ""));
        }

        GmsBarcodeScanner scanner = GmsBarcodeScanning.getClient(this);

        scanButton.setOnClickListener(v -> scanner.startScan()
                .addOnSuccessListener(code -> showResult(code.getRawValue()))
                .addOnFailureListener(e -> Toast.makeText(this,
                        "Scan failed: " + e.getMessage(), Toast.LENGTH_LONG).show()));

        openButton.setOnClickListener(v -> {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(result)));
            } catch (ActivityNotFoundException e) {
                Toast.makeText(this, "No app can open this link", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showResult(String value) {
        result = value == null ? "" : value;
        if (result.isEmpty()) return;

        resultText.setText(result);

        // Show "Open link" only for web addresses
        boolean isLink = (result.startsWith("http://") || result.startsWith("https://"))
                && Patterns.WEB_URL.matcher(result).matches();
        openButton.setVisibility(isLink ? View.VISIBLE : View.GONE);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("result", result);
    }
}