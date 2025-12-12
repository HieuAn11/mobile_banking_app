package com.example.a52300005_52300286.repository;

import androidx.annotation.NonNull;

import com.example.a52300005_52300286.models.Request;
import com.example.a52300005_52300286.models.User;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class RequestRepository {

    private FirebaseFirestore db = FirebaseFirestore.getInstance();

    public interface RequestCallback {
        void onSuccess(List<Request> list);
        void onFailure(String error);
    }

    // Lấy tất cả request
    public void getAllRequests(RequestCallback callback) {

        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // 1. Lấy toàn bộ request
        db.collection("requests")
                .orderBy("createAt")
                .get()
                .addOnSuccessListener(requestQuery -> {

                    List<Request> requestList = new ArrayList<>();

                    for (QueryDocumentSnapshot doc : requestQuery) {
                        Request req = doc.toObject(Request.class);
                        req.setId(doc.getId());
                        requestList.add(req);
                    }

                    // Nếu không có request -> trả về luôn
                    if (requestList.isEmpty()) {
                        callback.onSuccess(requestList);
                        return;
                    }

                    // 2. Lấy danh sách User tương ứng
                    db.collection("users")
                            .get()
                            .addOnSuccessListener(userQuery -> {

                                Map<String, String> userNameMap = new HashMap<>();
                                Map<String, String> userPhoneMap = new HashMap<>();
                                Map<String, String> userEmailMap = new HashMap<>();
                                Map<String, String> userIDMap = new HashMap<>();

                                for (QueryDocumentSnapshot userDoc : userQuery) {

                                    User user = userDoc.toObject(User.class);

                                    String uid = userDoc.getId();

                                    userNameMap.put(uid, user.getFullName());
                                    userPhoneMap.put(uid, user.getPhone());
                                    userEmailMap.put(uid, user.getEmail());
                                    userIDMap.put(uid, user.getCitizenID());
                                }


                                // 3. Gán thông tin khách hàng cho từng Request
                                for (Request req : requestList) {

                                    String uid = req.getUserId();

                                    req.setCustomerName(
                                            userNameMap.getOrDefault(uid, "Unknown")
                                    );

                                    req.setCustomerPhone(
                                            userPhoneMap.getOrDefault(uid, "N/A")
                                    );
                                    req.setCustomerEmail(userEmailMap.getOrDefault(uid, "N/A"));
                                    req.setCustomerCCCD(userIDMap.getOrDefault(uid, "N/A"));
                                }
                                // Sắp xếp sao cho pending lên đầu
                                Collections.sort(requestList, (r1, r2) -> {
                                    if ("pending".equals(r1.getStatus()) && !"pending".equals(r2.getStatus())) {
                                        return -1; // r1 lên trước
                                    } else if (!"pending".equals(r1.getStatus()) && "pending".equals(r2.getStatus())) {
                                        return 1;  // r2 lên trước
                                    } else {
                                        // Nếu cùng trạng thái, giữ nguyên thứ tự theo createAt
                                        return r1.getCreateAt().compareTo(r2.getCreateAt());
                                    }
                                });

                                callback.onSuccess(requestList);

                            })
                            .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
                })
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    // Tạo 1 request mới
    public void createRequest(String title, String description, String userId, RequestCallback callback) {

        Map<String, Object> map = new HashMap<>();
        map.put("title", title);
        map.put("description", description);
        map.put("status", "pending");
        map.put("userId", userId);
        map.put("createAt", com.google.firebase.firestore.FieldValue.serverTimestamp());

        db.collection("requests")
                .add(map)
                .addOnSuccessListener(doc -> {
                    List<Request> list = new ArrayList<>();
                    Request r = new Request();

                    r.setId(doc.getId());
                    r.setTitle(title);
                    r.setDescription(description);
                    r.setStatus("Pending");
                    r.setUserId(userId);

                    list.add(r);

                    callback.onSuccess(list);
                })
                .addOnFailureListener(e -> {
                    callback.onFailure(e.getMessage());
                });
    }

}
