package com.example.btbmm;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.Transaction;
import com.google.firebase.firestore.WriteBatch;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class CheckoutActivity extends AppCompatActivity {

    private Spinner spinnerAddresses;
    private Button buttonConfirmOrder, buttonApplyVoucher;
    private EditText editTextVoucher;
    private TextView textAddNewAddress, textViewSubtotal, textViewDiscount, textViewTotal;
    private List<Address> addressList;
    private ArrayAdapter<String> addressAdapter;
    private List<String> addressStrings;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    private long subtotal = 0;
    private long discountAmount = 0;
    private long finalTotal = 0;
    private String appliedVoucherCode = null;
    private String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        Toolbar toolbar = findViewById(R.id.toolbar_checkout);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            toolbar.getNavigationIcon().setTint(getResources().getColor(android.R.color.white));
        }

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if(currentUser != null) {
            currentUserId = currentUser.getUid();
        }

        spinnerAddresses = findViewById(R.id.spinnerAddresses);
        buttonConfirmOrder = findViewById(R.id.buttonConfirmOrder);
        textAddNewAddress = findViewById(R.id.text_add_new_address);
        buttonApplyVoucher = findViewById(R.id.buttonApplyVoucher);
        editTextVoucher = findViewById(R.id.editTextVoucher);
        textViewSubtotal = findViewById(R.id.textViewSubtotal);
        textViewDiscount = findViewById(R.id.textViewDiscount);
        textViewTotal = findViewById(R.id.textViewTotal);

        addressList = new ArrayList<>();
        addressStrings = new ArrayList<>();
        addressAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, addressStrings);
        addressAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerAddresses.setAdapter(addressAdapter);

        calculateSubtotal();

        buttonApplyVoucher.setOnClickListener(v -> applyVoucher());
        buttonConfirmOrder.setOnClickListener(v -> {
            if (spinnerAddresses.getSelectedItem() != null) {
                placeOrder(spinnerAddresses.getSelectedItem().toString());
            } else {
                Toast.makeText(this, "Vui lòng thêm hoặc chọn địa chỉ giao hàng.", Toast.LENGTH_SHORT).show();
            }
        });

        textAddNewAddress.setOnClickListener(v -> {
            startActivity(new Intent(CheckoutActivity.this, AddressBookActivity.class));
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAddresses();
    }

    private void loadAddresses() {
        if (currentUserId == null) return;
        db.collection("users").document(currentUserId).collection("addresses")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        addressList.clear();
                        addressStrings.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Address address = document.toObject(Address.class);
                            address.setAddressId(document.getId());
                            addressList.add(address);
                            addressStrings.add(address.getName() + " - " + address.getAddress());
                        }
                        addressAdapter.notifyDataSetChanged();
                    }
                });
    }

    private void calculateSubtotal() {
        if (currentUserId == null) return;
        db.collection("users").document(currentUserId).collection("cart").get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    subtotal = 0;
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        CartItem item = doc.toObject(CartItem.class);
                        subtotal += item.getSalePrice() * item.getQuantity();
                    }
                    updatePriceUI();
                });
    }

    private void applyVoucher() {
        String code = editTextVoucher.getText().toString().toUpperCase().trim();
        if (code.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập mã voucher", Toast.LENGTH_SHORT).show();
            return;
        }

        db.collection("vouchers").document(code).get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {
                Voucher voucher = documentSnapshot.toObject(Voucher.class);
                if (voucher != null) {
                    // Kiểm tra ngày hết hạn (nếu cần)
                    // if (voucher.getExpiryDate() != null && voucher.getExpiryDate().before(new Date())) { ... }

                    discountAmount = (subtotal * voucher.getDiscountPercentage()) / 100;
                    appliedVoucherCode = voucher.getCode();
                    updatePriceUI();
                    Toast.makeText(this, "Áp dụng voucher thành công!", Toast.LENGTH_SHORT).show();
                }
            } else {
                discountAmount = 0;
                appliedVoucherCode = null;
                updatePriceUI();
                Toast.makeText(this, "Mã voucher không hợp lệ", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updatePriceUI() {
        NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
        textViewSubtotal.setText("Tạm tính: " + formatter.format(subtotal));

        if (discountAmount > 0) {
            textViewDiscount.setVisibility(View.VISIBLE);
            textViewDiscount.setText("Giảm giá: -" + formatter.format(discountAmount));
        } else {
            textViewDiscount.setVisibility(View.GONE);
        }

        finalTotal = subtotal - discountAmount;
        textViewTotal.setText("Tổng cộng: " + formatter.format(finalTotal));
    }

    private void placeOrder(String selectedAddress) {
        if (currentUserId == null) return;

        CollectionReference cartRef = db.collection("users").document(currentUserId).collection("cart");
        cartRef.get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && !task.getResult().isEmpty()) {
                List<CartItem> items = new ArrayList<>();
                for (QueryDocumentSnapshot document : task.getResult()) {
                    CartItem item = document.toObject(CartItem.class);
                    items.add(item);
                }

                Map<String, Object> order = new HashMap<>();
                order.put("userId", currentUserId);
                order.put("orderDate", new Date());
                order.put("totalAmount", finalTotal);
                order.put("subtotal", subtotal);
                order.put("discountAmount", discountAmount);
                order.put("voucherCode", appliedVoucherCode);
                order.put("shippingAddress", selectedAddress);
                order.put("items", items);
                order.put("status", "Chờ xác nhận"); // --- THÊM TRẠNG THÁI MẶC ĐỊNH ---
                order.put("reviewed", false); // Thêm trạng thái đánh giá mặc định

                db.collection("orders").add(order).addOnSuccessListener(documentReference -> {
                    clearCartAndUpdateLoyalty(cartRef, task.getResult());
                });
            } else {
                Toast.makeText(this, "Giỏ hàng của bạn đang trống.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void clearCartAndUpdateLoyalty(CollectionReference cartRef, QuerySnapshot cartSnapshot) {
        WriteBatch batch = db.batch();
        for (QueryDocumentSnapshot doc : cartSnapshot) {
            batch.delete(doc.getReference());
        }
        batch.commit().addOnSuccessListener(aVoid -> {
            updateLoyaltyStatus(currentUserId, finalTotal);
            Intent intent = new Intent(CheckoutActivity.this, OrderSuccessActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }

    private void updateLoyaltyStatus(String userId, long orderTotal) {
        if (userId == null) return;

        DocumentReference userRef = db.collection("users").document(userId);

        db.runTransaction((Transaction.Function<Void>) transaction -> {
            DocumentSnapshot snapshot = transaction.get(userRef);
            long currentTotalSpent = 0;
            if (snapshot.exists() && snapshot.contains("totalSpent")) { // Kiểm tra document tồn tại
                currentTotalSpent = snapshot.getLong("totalSpent");
            }
            long newTotalSpent = currentTotalSpent + orderTotal;
            String newTier;
            if (newTotalSpent >= 5000000) newTier = "Vàng";
            else if (newTotalSpent >= 2000000) newTier = "Bạc";
            else newTier = "Đồng";

            // Dùng merge để tạo document nếu chưa có
            Map<String, Object> updates = new HashMap<>();
            updates.put("totalSpent", newTotalSpent);
            updates.put("loyaltyTier", newTier);
            transaction.set(userRef, updates, com.google.firebase.firestore.SetOptions.merge());

            return null;
        }).addOnSuccessListener(aVoid -> {
            Log.d("LoyaltyUpdate", "Cập nhật hạng thành viên thành công!");
        }).addOnFailureListener(e -> {
            Log.w("LoyaltyUpdate", "Cập nhật hạng thành viên thất bại", e);
        });
    }
}