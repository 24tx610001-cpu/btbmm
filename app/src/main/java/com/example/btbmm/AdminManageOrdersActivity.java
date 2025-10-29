package com.example.btbmm;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.viewpager2.widget.ViewPager2; // Import ViewPager2
import android.content.Intent;
import android.os.Bundle;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.tabs.TabLayout; // Import TabLayout
import com.google.android.material.tabs.TabLayoutMediator; // Import TabLayoutMediator
import com.google.firebase.auth.FirebaseAuth;

public class AdminManageOrdersActivity extends AppCompatActivity {

    private TabLayout tabLayout;
    private ViewPager2 viewPager;
    private AdminOrdersPagerAdapter pagerAdapter;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_manage_orders);

        mAuth = FirebaseAuth.getInstance();

        // --- Toolbar Setup ---
        Toolbar toolbar = findViewById(R.id.toolbar_manage_orders);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            toolbar.getNavigationIcon().setTint(getResources().getColor(android.R.color.white));
        }
        // --- End Toolbar Setup ---

        tabLayout = findViewById(R.id.tabLayoutOrders);
        viewPager = findViewById(R.id.viewPagerOrders);
        pagerAdapter = new AdminOrdersPagerAdapter(this);
        viewPager.setAdapter(pagerAdapter);

        // Kết nối TabLayout với ViewPager2
        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            switch (position) {
                case 0: tab.setText("Đơn hàng mới"); break;
                case 1: tab.setText("Chờ lấy hàng"); break;
                case 2: tab.setText("Đang giao"); break;
                case 3: tab.setText("Đã giao"); break;
                case 4: tab.setText("Đã huỷ"); break;
            }
        }).attach();


        BottomNavigationView bottomNavigationView = findViewById(R.id.admin_bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.admin_nav_orders);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.admin_nav_home) {
                startActivity(new Intent(getApplicationContext(), AdminHomeActivity.class));
                return true;
            } else if (itemId == R.id.admin_nav_products) {
                startActivity(new Intent(getApplicationContext(), AdminManageProductsActivity.class));
                return true;
            } else if (itemId == R.id.admin_nav_orders) {
                return true; // Đang ở trang này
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

    // Xử lý nút quay lại trên Toolbar
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}