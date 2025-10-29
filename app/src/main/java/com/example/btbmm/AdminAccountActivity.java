package com.example.btbmm;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class AdminAccountActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_account);

        mAuth = FirebaseAuth.getInstance();
        TextView textViewAdminEmail = findViewById(R.id.textViewAdminEmail);
        Button buttonAdminLogout = findViewById(R.id.buttonAdminLogout);

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            textViewAdminEmail.setText(currentUser.getEmail());
        }

        buttonAdminLogout.setOnClickListener(v -> {
            mAuth.signOut();
            Intent intent = new Intent(AdminAccountActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        BottomNavigationView bottomNavigationView = findViewById(R.id.admin_bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.admin_nav_products);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.admin_nav_home) {
                startActivity(new Intent(getApplicationContext(), AdminHomeActivity.class));
                return true;
            } else if (itemId == R.id.admin_nav_products) {
                return true;
            } else if (itemId == R.id.admin_nav_orders) {
                startActivity(new Intent(getApplicationContext(), AdminManageOrdersActivity.class));
                return true;
            } else if (itemId == R.id.admin_nav_vouchers) {
                startActivity(new Intent(getApplicationContext(), AdminManageVouchersActivity.class));
                return true;
            } else if (itemId == R.id.admin_nav_account) {
                startActivity(new Intent(getApplicationContext(), AdminAccountActivity.class));
                return true;
            }
            return false;
        });
    }
}