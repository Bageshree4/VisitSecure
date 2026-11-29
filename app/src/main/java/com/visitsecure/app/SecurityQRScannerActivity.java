package com.visitsecure.app;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageProxy;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.content.ContextCompat;

import com.google.common.util.concurrent.ListenableFuture;
import com.google.mlkit.vision.barcode.BarcodeScanner;
import com.google.mlkit.vision.barcode.BarcodeScannerOptions;
import com.google.mlkit.vision.barcode.BarcodeScanning;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.common.InputImage;

import org.json.JSONObject;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

public class SecurityQRScannerActivity extends AppCompatActivity {

    private PreviewView cameraPreview;
    private TextView tvScannerStatus;

    private ExecutorService cameraExecutor;
    private BarcodeScanner barcodeScanner;

    private int userId;

    private final AtomicBoolean qrDetected = new AtomicBoolean(false);

    private final ActivityResultLauncher<String> cameraPermissionLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestPermission(),
                    isGranted -> {
                        if (isGranted) {
                            startCamera();
                        } else {
                            tvScannerStatus.setText(
                                    "Camera permission is required.");
                            Toast.makeText(this,
                                    "Camera permission denied.",
                                    Toast.LENGTH_LONG).show();
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_security_qr_scanner);

        userId = getIntent().getIntExtra("user_id", 0);

        cameraPreview = findViewById(R.id.securityCameraPreview);
        tvScannerStatus = findViewById(R.id.tvSecurityScannerStatus);

        findViewById(R.id.tvSecurityScannerBack)
                .setOnClickListener(v -> finish());

        if (userId <= 0) {
            Toast.makeText(this,
                    "Security login required.",
                    Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        cameraExecutor = Executors.newSingleThreadExecutor();

        BarcodeScannerOptions options =
                new BarcodeScannerOptions.Builder()
                        .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
                        .build();

        barcodeScanner = BarcodeScanning.getClient(options);

        checkCameraPermission();
    }

    private void checkCameraPermission() {
        if (ContextCompat.checkSelfPermission(
                this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            startCamera();
        } else {
            cameraPermissionLauncher.launch(
                    Manifest.permission.CAMERA);
        }
    }

    private void startCamera() {

        tvScannerStatus.setText("Starting camera...");

        ListenableFuture<ProcessCameraProvider> future =
                ProcessCameraProvider.getInstance(this);

        future.addListener(() -> {
            try {
                ProcessCameraProvider provider = future.get();

                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(
                        cameraPreview.getSurfaceProvider());

                ImageAnalysis analysis =
                        new ImageAnalysis.Builder()
                                .setBackpressureStrategy(
                                        ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                .build();

                analysis.setAnalyzer(
                        cameraExecutor, this::analyzeImage);

                provider.unbindAll();

                provider.bindToLifecycle(
                        this,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        analysis);

                runOnUiThread(() ->
                        tvScannerStatus.setText(
                                "Camera ready. Scan a VisitSecure QR pass."));

            } catch (Exception e) {
                runOnUiThread(() ->
                        tvScannerStatus.setText(
                                "Unable to start camera."));
            }
        }, ContextCompat.getMainExecutor(this));
    }

    private void analyzeImage(ImageProxy imageProxy) {

        if (qrDetected.get()) {
            imageProxy.close();
            return;
        }

        android.media.Image mediaImage = imageProxy.getImage();

        if (mediaImage == null) {
            imageProxy.close();
            return;
        }

        InputImage inputImage = InputImage.fromMediaImage(
                mediaImage,
                imageProxy.getImageInfo().getRotationDegrees());

        barcodeScanner.process(inputImage)
                .addOnSuccessListener(barcodes -> {
                    for (Barcode barcode : barcodes) {

                        String qrValue = barcode.getRawValue();

                        if (qrValue != null
                                && !qrValue.trim().isEmpty()
                                && qrDetected.compareAndSet(false, true)) {

                            runOnUiThread(() ->
                                    validateQrCode(qrValue.trim()));

                            break;
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    // Continue scanning.
                })
                .addOnCompleteListener(task ->
                        imageProxy.close());
    }

    private void validateQrCode(String qrValue) {

        tvScannerStatus.setText("Validating visitor QR code...");

        try {
            JSONObject request = new JSONObject();
            request.put("user_id", userId);
            request.put("qr_token", qrValue);

            ApiClient.postJson(
                    ApiConfig.SECURITY_SCAN_VISIT_URL,
                    request,
                    new ApiClient.ApiCallback() {

                        @Override
                        public void onSuccess(JSONObject response) {

                            if (response.optBoolean("success")) {

                                String action =
                                        response.optString("action");

                                String message =
                                        response.optString("message");

                                JSONObject visit =
                                        response.optJSONObject("visit");

                                String visitorName = visit != null
                                        ? visit.optString(
                                        "visitor_name",
                                        "Visitor")
                                        : "Visitor";

                                String result;

                                if ("check_in".equals(action)) {
                                    result = "ENTRY SUCCESSFUL";
                                } else if ("check_out".equals(action)) {
                                    result = "EXIT SUCCESSFUL";
                                } else {
                                    result = "SCAN SUCCESSFUL";
                                }

                                tvScannerStatus.setText(
                                        result + "\n" +
                                                visitorName + "\n" +
                                                message);

                                Toast.makeText(
                                        SecurityQRScannerActivity.this,
                                        message,
                                        Toast.LENGTH_LONG).show();

                            } else {
                                String message = response.optString(
                                        "message",
                                        "Invalid visitor QR code.");

                                tvScannerStatus.setText(
                                        "SCAN REJECTED\n" + message);

                                Toast.makeText(
                                        SecurityQRScannerActivity.this,
                                        message,
                                        Toast.LENGTH_LONG).show();
                            }
                        }

                        @Override
                        public void onError(String error) {
                            tvScannerStatus.setText(
                                    "VALIDATION ERROR\n" + error);

                            Toast.makeText(
                                    SecurityQRScannerActivity.this,
                                    "Unable to validate QR code.",
                                    Toast.LENGTH_LONG).show();
                        }
                    });

        } catch (Exception e) {
            tvScannerStatus.setText(
                    "Unable to process QR code.");
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (barcodeScanner != null) {
            barcodeScanner.close();
        }

        if (cameraExecutor != null) {
            cameraExecutor.shutdown();
        }
    }
}