package com.chaimaa.glowupai_rami;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.TranslateAnimation;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.Camera;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageCapture;
import androidx.camera.core.ImageCaptureException;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.common.util.concurrent.ListenableFuture;

import java.io.File;
import java.util.concurrent.ExecutionException;

public class CameraActivity extends AppCompatActivity {

    private PreviewView   cameraPreview;
    private ImageView     btnRetour;
    private ImageView     btnFlash;
    private ImageView     btnGalerie;
    private MaterialButton btnCapture;
    private ImageView     btnFlipCamera;
    private View          scanLine;
    private TextView      tvGuide;

    private ProcessCameraProvider cameraProvider;
    private ImageCapture          imageCapture;
    private Camera                camera;
    private int                   lensFacing = CameraSelector.LENS_FACING_FRONT;
    private boolean               flashOn    = false;

    private final ActivityResultLauncher<String> galleryLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) lancerResultat(uri);
            });

    private final ActivityResultLauncher<String> permissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) demarrerCamera();
                else Toast.makeText(this, "Permission camera requise", Toast.LENGTH_LONG).show();
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_camera);

        initViews();
        setupBoutons();
        verifierPermission();
    }

    private void initViews() {
        cameraPreview = findViewById(R.id.camera_preview);
        btnRetour     = findViewById(R.id.btn_retour);
        btnFlash      = findViewById(R.id.btn_flash);
        btnGalerie    = findViewById(R.id.btn_galerie);
        btnCapture    = findViewById(R.id.btn_capture);
        btnFlipCamera = findViewById(R.id.btn_flip_camera);
        scanLine      = findViewById(R.id.scan_line);
        tvGuide       = findViewById(R.id.tv_guide);
    }

    private void setupBoutons() {
        btnRetour.setOnClickListener(v -> finish());
        btnFlash.setOnClickListener(v -> toggleFlash());
        btnGalerie.setOnClickListener(v -> galleryLauncher.launch("image/*"));
        btnCapture.setOnClickListener(v -> prendrePhoto());
        btnFlipCamera.setOnClickListener(v -> {
            lensFacing = (lensFacing == CameraSelector.LENS_FACING_FRONT)
                    ? CameraSelector.LENS_FACING_BACK
                    : CameraSelector.LENS_FACING_FRONT;
            demarrerCamera();
        });
    }

    private void verifierPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            demarrerCamera();
        } else {
            permissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void demarrerCamera() {
        ListenableFuture<ProcessCameraProvider> future =
                ProcessCameraProvider.getInstance(this);

        future.addListener(() -> {
            try {
                cameraProvider = future.get();
                bindCamera();
            } catch (ExecutionException | InterruptedException e) {
                Toast.makeText(this, "Erreur camera", Toast.LENGTH_SHORT).show();
            }
        }, ContextCompat.getMainExecutor(this));
    }

    private void bindCamera() {
        cameraProvider.unbindAll();
        CameraSelector selector = new CameraSelector.Builder().requireLensFacing(lensFacing).build();
        Preview preview = new Preview.Builder().build();
        preview.setSurfaceProvider(cameraPreview.getSurfaceProvider());
        imageCapture = new ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                .build();
        camera = cameraProvider.bindToLifecycle(this, selector, preview, imageCapture);
    }

    private void toggleFlash() {
        if (camera == null) return;
        flashOn = !flashOn;
        camera.getCameraControl().enableTorch(flashOn);
        btnFlash.setImageResource(flashOn ? R.drawable.ic_flash_off : R.drawable.ic_flash_off);
        btnFlash.setColorFilter(flashOn ? android.graphics.Color.YELLOW : android.graphics.Color.WHITE);
    }

    private void prendrePhoto() {
        if (imageCapture == null) return;
        afficherScanLine();
        File fichier = new File(getCacheDir(), "glowup_" + System.currentTimeMillis() + ".jpg");
        ImageCapture.OutputFileOptions options = new ImageCapture.OutputFileOptions.Builder(fichier).build();

        imageCapture.takePicture(options, ContextCompat.getMainExecutor(this),
                new ImageCapture.OnImageSavedCallback() {
                    @Override
                    public void onImageSaved(@NonNull ImageCapture.OutputFileResults output) {
                        arreterScanLine();
                        lancerResultat(Uri.fromFile(fichier));
                    }
                    @Override
                    public void onError(@NonNull ImageCaptureException exception) {
                        arreterScanLine();
                        Toast.makeText(CameraActivity.this, "Erreur capture", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void afficherScanLine() {
        scanLine.setVisibility(View.VISIBLE);
        TranslateAnimation anim = new TranslateAnimation(0, 0, 0, 400);
        anim.setDuration(1000);
        anim.setRepeatCount(Animation.INFINITE);
        anim.setRepeatMode(Animation.REVERSE);
        scanLine.startAnimation(anim);
    }

    private void arreterScanLine() {
        scanLine.clearAnimation();
        scanLine.setVisibility(View.GONE);
    }

    private void lancerResultat(Uri photoUri) {
        String[] makeups = {
            "Teint porcelaine et lèvres rouges mats.",
            "Smoky-eye léger et gloss nude.",
            "Trait d'eyeliner graphique et blush pêche.",
            "Makeup naturel 'no-makeup look' avec sourcils structurés."
        };
        String monMakeup = makeups[(int)(Math.random() * makeups.length)];

        Intent intent = new Intent(this, ResultActivity.class);
        intent.putExtra("photo_uri", photoUri.toString());
        intent.putExtra("analyse_forme", "Ovale");
        intent.putExtra("analyse_teint", "Doré");
        intent.putExtra("analyse_conseil", monMakeup);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (cameraProvider != null) cameraProvider.unbindAll();
    }
}
