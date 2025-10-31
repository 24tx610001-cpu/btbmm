package com.example.btbmm;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class AdminOrderAdapter extends RecyclerView.Adapter<AdminOrderAdapter.OrderViewHolder> {
    private Context context;
    private List<Order> orderList;

    public AdminOrderAdapter(Context context, List<Order> orderList) {
        this.context = context;
        this.orderList = orderList;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_admin_order, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order order = orderList.get(position);
        holder.adminTextViewOrderId.setText("Mã đơn: " + order.getOrderId());

        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        if (order.getOrderDate() != null) {
            holder.adminTextViewOrderDate.setText("Ngày đặt: " + dateFormat.format(order.getOrderDate()));
        } else {
            holder.adminTextViewOrderDate.setText("Ngày đặt: Không có");
        }


        NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
        holder.adminTextViewOrderTotal.setText("Tổng tiền: " + formatter.format(order.getTotalAmount()));
        holder.adminTextViewShippingAddress.setText("Địa chỉ: " + order.getShippingAddress());

        // Reset visibility before checking status
        holder.adminTextViewFailureReason.setVisibility(View.GONE);

        if (order.getStatus() != null && !order.getStatus().isEmpty()) {
            holder.adminTextViewOrderStatus.setText("Trạng thái: " + order.getStatus());
            switch (order.getStatus()) {
                case "Đã giao":
                    holder.adminTextViewOrderStatus.setTextColor(Color.parseColor("#4CAF50")); // Green
                    break;
                case "Đã huỷ":
                case "Giao thất bại":
                    holder.adminTextViewOrderStatus.setTextColor(Color.RED);
                    // --- KIỂM TRA VÀ HIỂN THỊ LÝ DO ---
                    if (order.getFailureReason() != null && !order.getFailureReason().isEmpty()) {
                        holder.adminTextViewFailureReason.setText("Lý do: " + order.getFailureReason());
                        holder.adminTextViewFailureReason.setVisibility(View.VISIBLE);
                    }
                    // --- KẾT THÚC KIỂM TRA ---
                    break;
                case "Đang giao hàng":
                    holder.adminTextViewOrderStatus.setTextColor(Color.BLUE);
                    break;
                default: // Chờ xác nhận, Đang chuẩn bị
                    holder.adminTextViewOrderStatus.setTextColor(Color.parseColor("#FF9800")); // Orange
                    break;
            }
        } else {
            holder.adminTextViewOrderStatus.setText("Trạng thái: Chưa có");
            holder.adminTextViewOrderStatus.setTextColor(Color.GRAY);
        }

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, AdminOrderDetailActivity.class);
            intent.putExtra("ORDER_ID", order.getOrderId());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    public static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView adminTextViewOrderId, adminTextViewOrderDate, adminTextViewOrderTotal, adminTextViewShippingAddress, adminTextViewOrderStatus, adminTextViewFailureReason;
        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            adminTextViewOrderId = itemView.findViewById(R.id.adminTextViewOrderId);
            adminTextViewOrderDate = itemView.findViewById(R.id.adminTextViewOrderDate);
            adminTextViewOrderTotal = itemView.findViewById(R.id.adminTextViewOrderTotal);
            adminTextViewShippingAddress = itemView.findViewById(R.id.adminTextViewShippingAddress);
            adminTextViewOrderStatus = itemView.findViewById(R.id.adminTextViewOrderStatus);
            adminTextViewFailureReason = itemView.findViewById(R.id.adminTextViewFailureReason);
        }
    }
}