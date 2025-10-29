package com.example.btbmm;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class AdminOrdersPagerAdapter extends FragmentStateAdapter {

    private static final int NUM_TABS = 5; // Tăng lên 5 tab

    public AdminOrdersPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0: // Tab mới: Đơn hàng mới (chưa có status)
                // Chúng ta sẽ truyền một giá trị đặc biệt hoặc null để Fragment biết cách lọc
                return AdminOrderListFragment.newInstance(null); // Hoặc bạn có thể dùng một chuỗi đặc biệt như "NEW"
            case 1: // Tab "Chờ lấy hàng" (status "Đang chuẩn bị")
                return AdminOrderListFragment.newInstance("Đang chuẩn bị");
            case 2: // Tab "Đang giao"
                return AdminOrderListFragment.newInstance("Đang giao hàng");
            case 3: // Tab "Đã giao"
                return AdminOrderListFragment.newInstance("Giao hàng thành công");
            case 4: // Tab "Đã huỷ"
                return AdminOrderListFragment.newInstance("Đã huỷ"); // Giả sử bạn đã thêm status "Đã huỷ"
            default:
                return null;
        }
    }

    @Override
    public int getItemCount() {
        return NUM_TABS;
    }
}