package com.example.btbmm;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class AdminOrdersPagerAdapter extends FragmentStateAdapter {

    private static final int NUM_TABS = 6; // Đã cập nhật lên 6 tab

    public AdminOrdersPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0: // Tab "Chờ xác nhận"
                return AdminOrderListFragment.newInstance("Chờ xác nhận");
            case 1: // Tab "Chờ lấy hàng"
                return AdminOrderListFragment.newInstance("Đang chuẩn bị");
            case 2: // Tab "Đang giao"
                return AdminOrderListFragment.newInstance("Đang giao hàng");
            case 3: // Tab "Đã giao"
                return AdminOrderListFragment.newInstance("Đã giao");
            case 4: // Tab "Đã huỷ"
                return AdminOrderListFragment.newInstance("Đã huỷ");
            case 5: // Tab "Giao thất bại"
                return AdminOrderListFragment.newInstance("Giao thất bại");
            default:
                return AdminOrderListFragment.newInstance(null); // Tránh bị crash
        }
    }

    @Override
    public int getItemCount() {
        return NUM_TABS;
    }
}