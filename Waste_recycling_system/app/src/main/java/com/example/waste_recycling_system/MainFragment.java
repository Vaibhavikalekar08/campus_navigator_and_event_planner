package com.example.waste_recycling_system;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.Manifest;
import android.content.pm.PackageManager;
import android.widget.Toast;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

public class MainFragment extends Fragment {

    private static final int REQUEST_IMAGE_CAPTURE = 1;
    private ImageView previewImage;
    private TextView classificationResult, recyclingInfo;
    private Button captureBtn, findCenterBtn;
    private ProgressBar progressBar;
    private TFLiteImageClassifier classifier;

    @SuppressLint("MissingInflatedId")
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_main, container, false);

        // Request camera permission
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(requireActivity(),
                    new String[]{Manifest.permission.CAMERA}, 101);
        }

        // Initialize views
        captureBtn = view.findViewById(R.id.captureBtn);
        previewImage = view.findViewById(R.id.previewImage);
        classificationResult = view.findViewById(R.id.classificationResult);
        recyclingInfo = view.findViewById(R.id.recyclingInfo);
        findCenterBtn = view.findViewById(R.id.findCenterBtn);
        progressBar = view.findViewById(R.id.progressBar);

        try {
            classifier = new TFLiteImageClassifier(requireContext());
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(getContext(), "Model loading failed!", Toast.LENGTH_SHORT).show();
        }

        captureBtn.setOnClickListener(v -> openCamera());
        findCenterBtn.setOnClickListener(v -> openRecyclingCentersMap());

        return view;
    }

    private void openCamera() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(requireActivity().getPackageManager()) != null) {
            startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE);
        } else {
            Toast.makeText(getContext(), "Camera not available", Toast.LENGTH_SHORT).show();
        }
    }

    private void openRecyclingCentersMap() {
        try {
            Uri uri = Uri.parse("https://www.google.com/maps/search/?api=1&query=Recycling+Center");
            Intent intent = new Intent(Intent.ACTION_VIEW, uri);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

            // Don't force Chrome, allow any browser or map app to handle it
            startActivity(Intent.createChooser(intent, "Open with"));
        } catch (Exception e) {
            Toast.makeText(getContext(), "Could not open maps: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }





    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_IMAGE_CAPTURE && resultCode == Activity.RESULT_OK && data != null) {
            Bundle extras = data.getExtras();
            Bitmap imageBitmap = (Bitmap) extras.get("data");
            previewImage.setImageBitmap(imageBitmap);

            progressBar.setVisibility(View.VISIBLE);
            classificationResult.setText("Predicting...");
            recyclingInfo.setText("");

            try {
                TFLiteImageClassifier.Prediction prediction = classifier.classifyWithConfidence(imageBitmap);

                classificationResult.setText("Prediction: " + prediction.label + " - " +
                        String.format("%.2f", prediction.confidence * 100) + "%");

                recyclingInfo.setText("Recycling Info: " + getRecyclingInfo(prediction.label));
            } catch (Exception e) {
                classificationResult.setText("Error: " + e.getMessage());
            } finally {
                progressBar.setVisibility(View.GONE);
            }
        }
    }

    private String getRecyclingInfo(String label) {
        switch (label.toLowerCase()) {
            case "trash":
                return "🚮 Dispose in general waste. Not recyclable.";
            case "plastic":
                return "♻️ Rinse and place in plastic recycling. Used for bottles, fabrics, containers.";
            case "paper":
                return "📄 Recycle clean, dry paper only. Turns into newspapers, cartons.";
            case "metal":
                return "🛠️ Recycle in metal bin. Reused in cans, tools, frames.";
            case "glass":
                return "🍾 Recycle in glass bin. Handle with care. Reused in bottles, tiles.";
            case "cardboard":
                return "📦 Flatten and recycle. Made into boxes, packaging, egg trays.";
            default:
                return "ℹ️ No recycling info available.";
        }
    }
}
