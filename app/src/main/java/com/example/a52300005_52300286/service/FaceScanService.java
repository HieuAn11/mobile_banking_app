package com.example.a52300005_52300286.service;


import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;


import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;


import com.example.a52300005_52300286.utils.FaceEmbeddingExtractor;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.face.Face;
import com.google.mlkit.vision.face.FaceDetection;
import com.google.mlkit.vision.face.FaceDetector;
import com.google.mlkit.vision.face.FaceDetectorOptions;

import androidx.annotation.NonNull;
import androidx.annotation.OptIn;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ExperimentalGetImage;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageCapture;
import androidx.camera.core.ImageCaptureException;
import androidx.camera.core.ImageProxy;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.LifecycleOwner;

import com.example.a52300005_52300286.view.FaceOverlayView;
import com.google.common.util.concurrent.ListenableFuture;


public class FaceScanService {

    /* ================= CAMERA ================= */

    private ImageCapture imageCapture;
    private final FaceDetector realtimeDetector;

    private long firstValidTime = 0;
    private long lastInvalidTime = 0;

    private boolean lastValid = false;

    private static final long HOLD_TIME = 1500;      // giữ mặt 1.5s
    private static final long INVALID_GRACE = 300;   // cho rung 300ms


    /* ================= FACE ================= */

    private final FaceDetector faceDetector;
    private final FaceEmbeddingExtractor embeddingExtractor;
    private final ExecutorService analysisExecutor;
    public FaceScanService(Context context) throws IOException {

        FaceDetectorOptions realtimeOpt =
                new FaceDetectorOptions.Builder()
                        .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
                        .enableTracking()
                        .build();

        realtimeDetector = FaceDetection.getClient(realtimeOpt);

        FaceDetectorOptions accurateOpt =
                new FaceDetectorOptions.Builder()
                        .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
                        .build();

        faceDetector = FaceDetection.getClient(accurateOpt);

        embeddingExtractor =
                new FaceEmbeddingExtractor(context.getApplicationContext());
        analysisExecutor =
                Executors.newSingleThreadExecutor();

    }

    /* ================= START CAMERA ================= */

    @OptIn(markerClass = ExperimentalGetImage.class)
    public void startCamera(
            Context context,
            LifecycleOwner owner,
            PreviewView previewView,
            FaceOverlayView overlay,
            Consumer<Boolean> onHoldEnough
    ) {

        ListenableFuture<ProcessCameraProvider> future =
                ProcessCameraProvider.getInstance(context);

        future.addListener(() -> {
            try {
                ProcessCameraProvider provider = future.get();

                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(previewView.getSurfaceProvider());

                imageCapture = new ImageCapture.Builder().build();

                ImageAnalysis analysis =
                        new ImageAnalysis.Builder()
                                .setBackpressureStrategy(
                                        ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                .build();

                analysis.setAnalyzer(
                        analysisExecutor,
                        image -> analyze(image, previewView, overlay, onHoldEnough)
                );

                provider.unbindAll();
                provider.bindToLifecycle(
                        owner,
                        CameraSelector.DEFAULT_FRONT_CAMERA,
                        preview,
                        imageCapture,
                        analysis
                );

            } catch (Exception e) {
                e.printStackTrace();
            }
        }, ContextCompat.getMainExecutor(context));
    }

    /* ================= ANALYZE ================= */

    @ExperimentalGetImage
    private void analyze(
            ImageProxy image,
            PreviewView previewView,
            FaceOverlayView overlay,
            Consumer<Boolean> callback
    ) {
        if (image.getImage() == null) {
            image.close();
            return;
        }

        InputImage input =
                InputImage.fromMediaImage(
                        image.getImage(),
                        image.getImageInfo().getRotationDegrees()
                );

        realtimeDetector.process(input)
                .addOnSuccessListener(faces -> {

                    boolean valid = false;

                    if (!faces.isEmpty()) {
                        {
                            Face face = faces.get(0);
                            Rect mappedFace = mapFaceRectToView(face.getBoundingBox(),
                                    image.getWidth(), image.getHeight(), previewView);
                            Rect frameRect = overlay.getFrameRect();

                            float yaw = face.getHeadEulerAngleY();
                            float pitch = face.getHeadEulerAngleX();

                            valid = frameRect.contains(mappedFace.left, mappedFace.top) &&
                                    frameRect.contains(mappedFace.right, mappedFace.top) &&
                                    frameRect.contains(mappedFace.left, mappedFace.bottom) &&
                                    frameRect.contains(mappedFace.right, mappedFace.bottom) &&
                                    mappedFace.width() > frameRect.width() * 0.5f &&
                                    Math.abs(yaw) < 10 && Math.abs(pitch) < 10;
                        }
                    }

                    overlay.setFrameValid(valid);
                    long now = System.currentTimeMillis();
                    boolean holdEnough = false;

                    if (valid) {
                        // lần đầu valid → bắt đầu tính giờ
                        if (!lastValid) {
                            firstValidTime = now;
                        }

                        lastValid = true;
                        lastInvalidTime = 0;

                        if (now - firstValidTime >= HOLD_TIME) {
                            holdEnough = true;
                        }

                    } else {
                        if (lastValid) {
                            // mới invalid → ghi nhận thời điểm
                            if (lastInvalidTime == 0) {
                                lastInvalidTime = now;
                            }

                            // invalid quá lâu → reset hoàn toàn
                            if (now - lastInvalidTime > INVALID_GRACE) {
                                lastValid = false;
                                firstValidTime = 0;
                                lastInvalidTime = 0;
                            }
                        }
                    }

                    boolean finalHold = holdEnough;
                    boolean frameValid = valid;

                    new Handler(Looper.getMainLooper()).post(() -> {
                        overlay.setFrameValid(frameValid);   // đổi màu khung
                        callback.accept(finalHold);           // enable nút scan
                    });

                })
                .addOnCompleteListener(task -> {
                    image.close();
                });    }

    /* ================= CAPTURE ================= */

    public void capture(
            Context context,
            Consumer<Bitmap> onSuccess,
            Consumer<String> onError
    ) {
        if (imageCapture == null) {
            onError.accept("Camera not ready");
            return;
        }

        File file = new File(
                context.getCacheDir(),
                "face_" + System.currentTimeMillis() + ".jpg"
        );

        ImageCapture.OutputFileOptions options =
                new ImageCapture.OutputFileOptions.Builder(file).build();

        imageCapture.takePicture(
                options,
                ContextCompat.getMainExecutor(context),
                new ImageCapture.OnImageSavedCallback() {

                    @Override
                    public void onImageSaved(
                            @NonNull ImageCapture.OutputFileResults output) {

                        Bitmap bitmap =
                                android.graphics.BitmapFactory
                                        .decodeFile(file.getAbsolutePath());

                        onSuccess.accept(bitmap);
                    }

                    @Override
                    public void onError(
                            @NonNull ImageCaptureException exception) {
                        onError.accept("Capture failed");
                    }
                }
        );
    }


    /* ================= REGISTER ================= */

    public void registerFace(
            Bitmap bitmap,
            String uid,
            Runnable onSuccess,
            Consumer<String> onError
    ) {
        detectAndExtract(bitmap, embedding ->
                        FirebaseFirestore.getInstance()
                                .collection("users")
                                .document(uid)
                                .update("faceEmbedding", toList(embedding))
                                .addOnSuccessListener(v -> onSuccess.run())
                                .addOnFailureListener(e ->
                                        onError.accept("Save face failed")),
                onError
        );
    }

    /* ================= VERIFY ================= */

    public void verifyFace(
            Bitmap bitmap,
            String uid,
            Runnable onSuccess,
            Consumer<String> onError
    ) {
        detectAndExtract(bitmap, current ->
                        FirebaseFirestore.getInstance()
                                .collection("users")
                                .document(uid)
                                .get()
                                .addOnSuccessListener(doc -> {
                                    List<Double> stored =
                                            (List<Double>) doc.get("faceEmbedding");

                                    if (stored == null) {
                                        onError.accept("Face not registered");
                                        return;
                                    }

                                    float sim =
                                            cosineSimilarity(toArray(stored), current);

                                    if (sim >= 0.75f)
                                        onSuccess.run();
                                    else
                                        onError.accept("Face not match");
                                }),
                onError
        );
    }

    /* ================= CORE ================= */

    private void detectAndExtract(
            Bitmap bitmap,
            Consumer<float[]> onSuccess,
            Consumer<String> onError
    ) {
        InputImage image = InputImage.fromBitmap(bitmap, 0);

        faceDetector.process(image)
                .addOnSuccessListener(faces -> {
                    if (faces.isEmpty()) {
                        onError.accept("No face detected");
                        return;
                    }

                    Bitmap crop = crop(bitmap, faces.get(0));
                    onSuccess.accept(
                            embeddingExtractor.extract(crop)
                    );
                })
                .addOnFailureListener(e ->
                        onError.accept("Face detection failed"));
    }

    /* ================= UTILS ================= */

    private Rect mapFaceRectToView(
            Rect faceBox,
            int imageWidth,
            int imageHeight,
            PreviewView previewView
    ) {
        float scaleX =
                (float) previewView.getWidth() / imageHeight; // xoay 90°
        float scaleY =
                (float) previewView.getHeight() / imageWidth;

        return new Rect(
                (int) (faceBox.left * scaleX),
                (int) (faceBox.top * scaleY),
                (int) (faceBox.right * scaleX),
                (int) (faceBox.bottom * scaleY)
        );
    }


    private Bitmap crop(Bitmap src, Face face) {
        Rect r = face.getBoundingBox();
        int x = Math.max(r.left, 0);
        int y = Math.max(r.top, 0);
        int w = Math.min(r.width(), src.getWidth() - x);
        int h = Math.min(r.height(), src.getHeight() - y);
        return Bitmap.createBitmap(src, x, y, w, h);
    }

    private List<Float> toList(float[] arr) {
        List<Float> list = new ArrayList<>();
        for (float f : arr) list.add(f);
        return list;
    }

    private float[] toArray(List<Double> list) {
        float[] arr = new float[list.size()];
        for (int i = 0; i < list.size(); i++)
            arr[i] = list.get(i).floatValue();
        return arr;
    }

    private float cosineSimilarity(float[] a, float[] b) {
        float dot = 0, na = 0, nb = 0;
        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
            na += a[i] * a[i];
            nb += b[i] * b[i];
        }
        return (float) (dot / (Math.sqrt(na) * Math.sqrt(nb)));
    }
}
