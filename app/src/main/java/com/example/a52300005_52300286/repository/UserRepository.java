package com.example.a52300005_52300286.repository;

import android.content.Context;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ExperimentalGetImage;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageCapture;
import androidx.camera.core.ImageCaptureException;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.a52300005_52300286.models.User;
import com.example.a52300005_52300286.utils.FaceEmbeddingExtractor;
import com.example.a52300005_52300286.view.FaceOverlayView;
import com.example.a52300005_52300286.viewmodel.UserViewModel;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import com.google.common.util.concurrent.ListenableFuture;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;


import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.face.Face;
import com.google.mlkit.vision.face.FaceDetection;
import com.google.mlkit.vision.face.FaceDetector;
import com.google.mlkit.vision.face.FaceDetectorOptions;



public class UserRepository {

    private FirebaseFirestore db = FirebaseFirestore.getInstance();
    private FirebaseAuth auth = FirebaseAuth.getInstance();

    public void login(String phone, String password, OnLoginResultListener listener) {
        // Bước 1: tìm user theo số điện thoại trong Firestore
        db.collection("users")
                .whereEqualTo("phone", phone)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    if (querySnapshot.isEmpty()) {
                        listener.onFailure("Unregistered users");
                        return;
                    }

                    DocumentSnapshot doc = querySnapshot.getDocuments().get(0);

                    String uid = doc.getId();
                    String email = doc.getString("email");
                    String role = doc.getString("role");
                    String fullName = doc.getString("fullName");
                    String cccd = doc.getString("citizenID");

                    // Email giả dùng để login Auth
                    String authEmail = phone + "@coralbank.com";

                    // Bước 2: Đăng nhập FirebaseAuth
                    auth.signInWithEmailAndPassword(authEmail, password)
                            .addOnSuccessListener(authResult -> {
                                // Tạo User object để trả về ViewModel
                                User user = new User(uid, fullName, phone, email, cccd, role);
                                listener.onSuccess(user);
                            })
                            .addOnFailureListener(e -> {
                                // Nếu Firebase báo sai mật khẩu
                                if (e.getMessage() != null && e.getMessage().contains("password")) {
                                    listener.onFailure("Wrong password");
                                } else {
                                    listener.onFailure("Login failed: " + e.getMessage());
                                }
                            });

                })
                .addOnFailureListener(e -> listener.onFailure("Error: " + e.getMessage()));
    }


    public interface OnLoginResultListener {
        void onSuccess(User user);
        void onFailure(String message);
    }

    // Load tất cả user từ Firestore
    public void getAllUsers(MutableLiveData<List<User>> userLiveData) {
        db.collection("users")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<User> users = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : querySnapshot) {
                        User user = doc.toObject(User.class);
                        user.setUid(doc.getId()); // dùng document ID làm UID
                        if (!"bankofficer".equals(user.getRole())) {
                            users.add(user);
                        }
                    }
                    userLiveData.setValue(users);
                })
                .addOnFailureListener(e -> {
                    // Trả về list rỗng nếu có lỗi
                    userLiveData.setValue(new ArrayList<>());
                });
    }

    // Re-authenticate và đổi mật khẩu
    public LiveData<Boolean> changePassword(String oldPassword, String newPassword) {
        MutableLiveData<Boolean> result = new MutableLiveData<>();

        FirebaseUser user = auth.getCurrentUser();
        if (user == null || user.getPhoneNumber() == null) {
            result.setValue(false);
            return result;
        }

        String authEmail = user.getPhoneNumber() + "@coralbank.com";

        AuthCredential credential =
                EmailAuthProvider.getCredential(authEmail, oldPassword);

        // Bước 1: Re-authenticate
        user.reauthenticate(credential)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {

                        // Bước 2: Đổi mật khẩu
                        user.updatePassword(newPassword)
                                .addOnCompleteListener(updateTask -> {
                                    result.setValue(updateTask.isSuccessful());
                                });

                    } else {
                        // Sai mật khẩu cũ
                        result.setValue(false);
                    }
                });

        return result;
    }

    public void updateEmail(String newEmail, OnEmailChangeListener listener) {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        FirebaseFirestore.getInstance()
                .collection("users")
                .document(uid)
                .update("email", newEmail)
                .addOnSuccessListener(unused -> listener.onSuccess())
                .addOnFailureListener(e -> listener.onFailure(e.getMessage()));
    }

    public interface OnEmailChangeListener {
        void onSuccess();
        void onFailure(String message);
    }


    public interface PinCallback {
        void onResult(boolean success, String message);
    }

    // Kiểm tra PIN trên Firestore
    public void checkAndUpdatePin(String uid, String oldPin, String newPin, PinCallback callback) {
        db.collection("users").document(uid).get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        DocumentSnapshot doc = task.getResult();
                        if (doc.exists()) {
                            String storedPinHash = doc.getString("pinHash");
                            String oldPinHash = oldPin;

                            if (!oldPinHash.equals(storedPinHash)) {
                                callback.onResult(false, "Old PIN is incorrect");
                                return;
                            }

                            // Lưu PIN mới (hash)
                            String newPinHash = newPin;
                            db.collection("users").document(uid)
                                    .update("pinHash", newPinHash)
                                    .addOnCompleteListener(updateTask -> {
                                        if (updateTask.isSuccessful()) {
                                            callback.onResult(true, "PIN changed successfully");
                                        } else {
                                            callback.onResult(false, "Failed to update PIN");
                                        }
                                    });

                        } else {
                            callback.onResult(false, "User not found");
                        }
                    } else {
                        callback.onResult(false, "Failed to read Firestore");
                    }
                });
    }

    public void checkPin(String uid, String inputPin, PinCallback callback) {
        db.collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener(doc -> {
                    if (!doc.exists()) {
                        callback.onResult(false, "User not found");
                        return;
                    }

                    String storedPinHash = doc.getString("pinHash");

                    if (storedPinHash == null) {
                        callback.onResult(false, "PIN not set");
                        return;
                    }

                    if (inputPin.equals(storedPinHash)) {
                        callback.onResult(true, "PIN correct");
                    } else {
                        callback.onResult(false, "PIN incorrect");
                    }
                })
                .addOnFailureListener(e ->
                        callback.onResult(false, "Firestore error")
                );
    }

    // Hàm hash PIN bằng SHA-256
    private String hashPin(String pin) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(pin.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return pin; // fallback (không nên dùng trong production)
        }
    }

//    private ImageCapture imageCapture;
//    private static final long HOLD_TIME = 1500; // 1.5s
//    private long firstValidTime = 0;
//    private boolean lastFrameValid = false;
//
//    @ExperimentalGetImage
//    public void startCamera(
//            Context context,
//            LifecycleOwner owner,
//            PreviewView previewView,
//            FaceOverlayView overlayView,
//            UserViewModel viewModel
//    ) {
//        ListenableFuture<ProcessCameraProvider> cameraProviderFuture =
//                ProcessCameraProvider.getInstance(context);
//
//        cameraProviderFuture.addListener(() -> {
//            try {
//                ProcessCameraProvider cameraProvider =
//                        cameraProviderFuture.get();
//
//                // Preview
//                Preview preview = new Preview.Builder().build();
//                preview.setSurfaceProvider(previewView.getSurfaceProvider());
//
//                // Capture
//                imageCapture = new ImageCapture.Builder().build();
//
//                // ImageAnalysis
//                ImageAnalysis imageAnalysis =
//                        new ImageAnalysis.Builder()
//                                .setBackpressureStrategy(
//                                        ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST
//                                )
//                                .build();
//
//                // Face detector
//                FaceDetectorOptions options =
//                        new FaceDetectorOptions.Builder()
//                                .setPerformanceMode(
//                                        FaceDetectorOptions.PERFORMANCE_MODE_FAST
//                                )
//                                .build();
//
//                FaceDetector faceDetector =
//                        FaceDetection.getClient(options);
//
//                imageAnalysis.setAnalyzer(
//                        ContextCompat.getMainExecutor(context),
//                        imageProxy -> {
//
//                            if (imageProxy.getImage() == null) {
//                                imageProxy.close();
//                                return;
//                            }
//
//                            InputImage image =
//                                    InputImage.fromMediaImage(
//                                            imageProxy.getImage(),
//                                            imageProxy.getImageInfo()
//                                                    .getRotationDegrees()
//                                    );
//
//                            faceDetector.process(image)
//                                    .addOnSuccessListener(faces -> {
//                                        boolean isValid = false;
//
//                                        if (!faces.isEmpty()) {
//                                            Face face = faces.get(0);
//                                            Rect mappedFace = mapFaceRectToView(face.getBoundingBox(),
//                                                    image.getWidth(), image.getHeight(), previewView);
//                                            Rect frameRect = overlayView.getFrameRect();
//
//                                            float yaw = face.getHeadEulerAngleY();
//                                            float pitch = face.getHeadEulerAngleX();
//
//                                            isValid = frameRect.contains(mappedFace.left, mappedFace.top) &&
//                                                    frameRect.contains(mappedFace.right, mappedFace.top) &&
//                                                    frameRect.contains(mappedFace.left, mappedFace.bottom) &&
//                                                    frameRect.contains(mappedFace.right, mappedFace.bottom) &&
//                                                    mappedFace.width() > frameRect.width() * 0.5f &&
//                                                    Math.abs(yaw) < 10 && Math.abs(pitch) < 10;
//                                        }
//
//                                        overlayView.setFrameValid(isValid);
//
//                                        long now = System.currentTimeMillis();
//
//                                        if (isValid) {
//                                            if (!lastFrameValid) firstValidTime = now; // chỉ reset khi frame trước invalid
//                                            lastFrameValid = true;
//
//                                            if (now - firstValidTime >= 1500) {
//                                                viewModel.setFaceInFrame(true);
//                                            } else {
//                                                viewModel.setFaceInFrame(false);
//                                            }
//
//                                        } else {
//                                            lastFrameValid = false;
//                                            firstValidTime = 0;
//                                            viewModel.setFaceInFrame(false);
//                                        }
//
//                                    })
//                                    .addOnCompleteListener(t -> imageProxy.close());
//
//                        }
//                );
//
//                cameraProvider.unbindAll();
//                cameraProvider.bindToLifecycle(
//                        owner,
//                        CameraSelector.DEFAULT_FRONT_CAMERA,
//                        preview,
//                        imageCapture,
//                        imageAnalysis
//                );
//
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        }, ContextCompat.getMainExecutor(context));
//    }
//
//
//    private Rect mapFaceRectToView(
//            Rect faceBox,
//            int imageWidth,
//            int imageHeight,
//            PreviewView previewView
//    ) {
//        float scaleX =
//                (float) previewView.getWidth() / imageHeight; // xoay 90°
//        float scaleY =
//                (float) previewView.getHeight() / imageWidth;
//
//        return new Rect(
//                (int) (faceBox.left * scaleX),
//                (int) (faceBox.top * scaleY),
//                (int) (faceBox.right * scaleX),
//                (int) (faceBox.bottom * scaleY)
//        );
//    }
//
//
//    public void captureAndUpload(
//            Context context,
//            String uid,
//            Runnable onSuccess,
//            Consumer<String> onError) {
//        File file = new File(
//                context.getCacheDir(),
//                "face_" + System.currentTimeMillis() + ".jpg"
//        );
//
//        ImageCapture.OutputFileOptions options =
//                new ImageCapture.OutputFileOptions
//                        .Builder(file).build();
//
//        imageCapture.takePicture(
//                options,
//                ContextCompat.getMainExecutor(context),
//                new ImageCapture.OnImageSavedCallback() {
//
//                    @Override
//                    public void onImageSaved(
//                            @NonNull ImageCapture.OutputFileResults output) {
//
//                        Bitmap bitmap = BitmapFactory.decodeFile(file.getAbsolutePath());
//                        detectFace(context, bitmap, uid, onSuccess, onError);
//                    }
//
//
//                    @Override
//                    public void onError(
//                            @NonNull ImageCaptureException exception) {
//                        onError.accept("Capture failed");
//                    }
//                }
//        );
//    }
//
//    private FaceDetector faceDetector;
//
//    private void initFaceDetector() {
//        if (faceDetector != null) return;
//
//        FaceDetectorOptions options =
//                new FaceDetectorOptions.Builder()
//                        .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
//                        .enableTracking()
//                        .build();
//
//        faceDetector = FaceDetection.getClient(options);
//
////        ImageAnalysis imageAnalysis =
////                new ImageAnalysis.Builder()
////                        .setBackpressureStrategy(
////                                ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST
////                        )
////                        .build();
//
//    }
//    private void detectFace(
//            Context context,
//            Bitmap bitmap,
//            String uid,
//            Runnable onSuccess,
//            Consumer<String> onError)
//    {
//        initFaceDetector();
//        InputImage image = InputImage.fromBitmap(bitmap, 0);
//
//        faceDetector.process(image)
//                .addOnSuccessListener(faces -> {
//
//                    if (faces.isEmpty()) {
//                        onError.accept("No face detected");
//                        return;
//                    }
//
//                    // Lấy khuôn mặt đầu tiên
//                    Face face = faces.get(0);
//                    Bitmap faceBitmap = cropFace(bitmap, face);
//
////                    uploadFaceBitmap(uid, faceBitmap, onSuccess, onError);
//                    saveFaceEmbedding(context, uid, faceBitmap, onSuccess, onError);
//
//                })
//                .addOnFailureListener(e ->
//                        onError.accept("Face detection failed"));
//    }
//    private Bitmap cropFace(Bitmap bitmap, Face face) {
//        Rect box = face.getBoundingBox();
//
//        int x = Math.max(box.left, 0);
//        int y = Math.max(box.top, 0);
//        int width = Math.min(box.width(), bitmap.getWidth() - x);
//        int height = Math.min(box.height(), bitmap.getHeight() - y);
//
//        return Bitmap.createBitmap(bitmap, x, y, width, height);
//    }
////    private void uploadFaceBitmap(
////            String uid,
////            Bitmap faceBitmap,
////            Runnable onSuccess,
////            Consumer<String> onError
////    ) {
////        ByteArrayOutputStream baos = new ByteArrayOutputStream();
////        faceBitmap.compress(Bitmap.CompressFormat.JPEG, 90, baos);
////        byte[] data = baos.toByteArray();
////
////        StorageReference ref =
////                FirebaseStorage.getInstance()
////                        .getReference("faces/" + uid + "_face.jpg");
////
////        ref.putBytes(data)
////                .continueWithTask(task -> ref.getDownloadUrl())
////                .addOnSuccessListener(uri ->
////                        saveToFirestore(uid, uri.toString(), onSuccess))
////                .addOnFailureListener(e ->
////                        onError.accept("Upload face failed"));
////    }
//    private FaceEmbeddingExtractor embeddingExtractor;
//
//    public void saveFaceEmbedding(
//            Context context,
//            String uid,
//            Bitmap faceBitmap,
//            Runnable onSuccess,
//            Consumer<String> onError
//    ) {
//        Executor executor = Executors.newSingleThreadExecutor();
//        Handler mainHandler = new Handler(Looper.getMainLooper());
//
//        executor.execute(() -> {
//            try {
//                if (faceBitmap == null || faceBitmap.getWidth() == 0) {
//                    mainHandler.post(() ->
//                            onError.accept("Invalid face image"));
//                    return;
//                }
//
//                if (embeddingExtractor == null) {
//                    embeddingExtractor =
//                            new FaceEmbeddingExtractor(
//                                    context.getApplicationContext()
//                            );
//                }
//
//                float[] embedding =
//                        embeddingExtractor.extract(faceBitmap);
//
//                List<Float> embeddingList = new ArrayList<>();
//                for (float f : embedding) {
//                    embeddingList.add(f);
//                }
//
//                FirebaseFirestore.getInstance()
//                        .collection("users")
//                        .document(uid)
//                        .update("faceEmbedding", embeddingList)
//                        .addOnSuccessListener(v ->
//                                mainHandler.post(onSuccess))
//                        .addOnFailureListener(e ->
//                                mainHandler.post(() ->
//                                        onError.accept("Save embedding failed")));
//
//            } catch (Exception e) {
//                e.printStackTrace();
//                mainHandler.post(() ->
//                        onError.accept(e.getMessage()));
//            }
//        });
//    }
//
//
//    //Verify
//    public void captureAndVerifyFace(
//            Context context,
//            String uid,
//            Runnable onSuccess,
//            Consumer<String> onError
//    ) {
//        File file = new File(
//                context.getCacheDir(),
//                "face_verify_" + System.currentTimeMillis() + ".jpg"
//        );
//
//        ImageCapture.OutputFileOptions options =
//                new ImageCapture.OutputFileOptions.Builder(file).build();
//
//        imageCapture.takePicture(
//                options,
//                ContextCompat.getMainExecutor(context),
//                new ImageCapture.OnImageSavedCallback() {
//
//                    @Override
//                    public void onImageSaved(
//                            @NonNull ImageCapture.OutputFileResults output) {
//
//                        Bitmap bitmap =
//                                BitmapFactory.decodeFile(file.getAbsolutePath());
//
//                        detectFaceForVerify(
//                                context,
//                                bitmap,
//                                uid,
//                                onSuccess,
//                                onError
//                        );
//                    }
//
//                    @Override
//                    public void onError(
//                            @NonNull ImageCaptureException exception) {
//                        onError.accept("Capture failed");
//                    }
//                }
//        );
//    }
//
//    private void detectFaceForVerify(
//            Context context,
//            Bitmap bitmap,
//            String uid,
//            Runnable onSuccess,
//            Consumer<String> onError
//    ) {
//        initFaceDetector();
//        InputImage image = InputImage.fromBitmap(bitmap, 0);
//
//        faceDetector.process(image)
//                .addOnSuccessListener(faces -> {
//
//                    if (faces.isEmpty()) {
//                        onError.accept("No face detected");
//                        return;
//                    }
//
//                    Bitmap faceBitmap =
//                            cropFace(bitmap, faces.get(0));
//
//                    verifyFaceEmbedding(
//                            context,
//                            uid,
//                            faceBitmap,
//                            onSuccess,
//                            onError
//                    );
//                })
//                .addOnFailureListener(e ->
//                        onError.accept("Face detection failed"));
//    }
//
//    private void verifyFaceEmbedding(
//            Context context,
//            String uid,
//            Bitmap faceBitmap,
//            Runnable onSuccess,
//            Consumer<String> onError
//    ) {
//        Executors.newSingleThreadExecutor().execute(() -> {
//            try {
//                if (embeddingExtractor == null) {
//                    embeddingExtractor =
//                            new FaceEmbeddingExtractor(
//                                    context.getApplicationContext()
//                            );
//                }
//
//                float[] currentEmbedding =
//                        embeddingExtractor.extract(faceBitmap);
//
//                FirebaseFirestore.getInstance()
//                        .collection("users")
//                        .document(uid)
//                        .get()
//                        .addOnSuccessListener(doc -> {
//
//                            List<Double> storedList =
//                                    (List<Double>) doc.get("faceEmbedding");
//
//                            if (storedList == null) {
//                                onError.accept("No face registered");
//                                return;
//                            }
//
//                            float[] storedEmbedding =
//                                    new float[storedList.size()];
//                            for (int i = 0; i < storedList.size(); i++) {
//                                storedEmbedding[i] =
//                                        storedList.get(i).floatValue();
//                            }
//
//                            float similarity =
//                                    cosineSimilarity(
//                                            storedEmbedding,
//                                            currentEmbedding
//                                    );
//
//                            if (similarity >= 0.75f) {
//                                onSuccess.run();
//                            } else {
//                                onError.accept("Face verification failed");
//                            }
//                        });
//
//            } catch (Exception e) {
//                onError.accept("Verify failed");
//            }
//        });
//    }
//
//    private float cosineSimilarity(float[] v1, float[] v2) {
//        float dot = 0, norm1 = 0, norm2 = 0;
//        for (int i = 0; i < v1.length; i++) {
//            dot += v1[i] * v2[i];
//            norm1 += v1[i] * v1[i];
//            norm2 += v2[i] * v2[i];
//        }
//        return (float)
//                (dot / (Math.sqrt(norm1) * Math.sqrt(norm2)));
//    }

}
