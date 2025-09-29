// TFLiteImageClassifier.java
package com.example.waste_recycling_system;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;

import org.tensorflow.lite.DataType;
import org.tensorflow.lite.Interpreter;
import org.tensorflow.lite.support.common.FileUtil;
import org.tensorflow.lite.support.tensorbuffer.TensorBuffer;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.List;

public class TFLiteImageClassifier {

    private static final String MODEL_NAME = "model_unquant.tflite"; // Place this in assets/
    private static final int IMAGE_SIZE = 224;
    private static final int NUM_CLASSES = 6;

    private final Interpreter interpreter;
    private final List<String> labels;

    public TFLiteImageClassifier(Context context) throws IOException {
        // Load the model and label list
        interpreter = new Interpreter(FileUtil.loadMappedFile(context, MODEL_NAME));
        labels = FileUtil.loadLabels(context, "labels.txt");
    }

    // Prediction result holder
    public static class Prediction {
        public final String label;
        public final float confidence;

        public Prediction(String label, float confidence) {
            this.label = label;
            this.confidence = confidence;
        }
    }

    // Classify a bitmap image and return the top prediction
    public Prediction classifyWithConfidence(Bitmap bitmap) {
        ByteBuffer inputBuffer = convertBitmapToByteBuffer(bitmap);
        inputBuffer.rewind(); // Always reset buffer position before running

        TensorBuffer outputBuffer = TensorBuffer.createFixedSize(new int[]{1, NUM_CLASSES}, DataType.FLOAT32);
        interpreter.run(inputBuffer, outputBuffer.getBuffer().rewind());

        float[] confidences = outputBuffer.getFloatArray();

        int maxIdx = 0;
        for (int i = 1; i < confidences.length; i++) {
            if (confidences[i] > confidences[maxIdx]) {
                maxIdx = i;
            }
        }

        String rawLabel = labels.get(maxIdx); // Ex: "3 paper"
        String cleanLabel = rawLabel.replaceAll("^\\d+\\s*", ""); // Remove "3 " if exists

        return new Prediction(cleanLabel, confidences[maxIdx]);
    }

    // Convert image to model-compatible ByteBuffer
    private ByteBuffer convertBitmapToByteBuffer(Bitmap bitmap) {
        Bitmap resized = Bitmap.createScaledBitmap(bitmap, IMAGE_SIZE, IMAGE_SIZE, true);

        ByteBuffer byteBuffer = ByteBuffer.allocateDirect(IMAGE_SIZE * IMAGE_SIZE * 3 * 4);// 3 channels × 4 bytes (float)
        byteBuffer.order(ByteOrder.nativeOrder());

        int[] pixels = new int[IMAGE_SIZE * IMAGE_SIZE];
        resized.getPixels(pixels, 0, IMAGE_SIZE, 0, 0, IMAGE_SIZE, IMAGE_SIZE);

        for (int pixel : pixels) {
            int r = Color.red(pixel);
            int g = Color.green(pixel);
            int b = Color.blue(pixel);
            byteBuffer.putFloat(r / 255.0f);
            byteBuffer.putFloat(g / 255.0f);
            byteBuffer.putFloat(b / 255.0f);
        }

        return byteBuffer;
    }

    // Clean up interpreter
    public void close() {
        if (interpreter != null) {
            interpreter.close();
        }
    }
}
