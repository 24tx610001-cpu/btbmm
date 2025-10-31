package com.example.btbmm;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;

public class AdminHomeActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_home);

        Toolbar toolbar = findViewById(R.id.toolbar_admin);
        setSupportActionBar(toolbar);

        mAuth = FirebaseAuth.getInstance();

        Button buttonManageCategories = findViewById(R.id.buttonManageCategories);
        Button buttonManageOrders = findViewById(R.id.buttonManageOrders);
        Button buttonManageVouchers = findViewById(R.id.buttonManageVouchers);

        buttonManageCategories.setOnClickListener(v ->
                startActivity(new Intent(AdminHomeActivity.this, AdminManageCategoriesActivity.class)));

        buttonManageOrders.setOnClickListener(v ->
                startActivity(new Intent(AdminHomeActivity.this, AdminManageOrdersActivity.class)));

        buttonManageVouchers.setOnClickListener(v ->
                startActivity(new Intent(AdminHomeActivity.this, AdminManageVouchersActivity.class)));

        BottomNavigationView bottomNavigationView = findViewById(R.id.admin_bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.admin_nav_home);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.admin_nav_home) {
                return true;
            } else if (itemId == R.id.admin_nav_products) {
                startActivity(new Intent(getApplicationContext(), AdminManageCategoriesActivity.class));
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