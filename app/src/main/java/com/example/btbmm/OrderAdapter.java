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

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {
    private Context context;
    private List<Order> orderList;

    public OrderAdapter(Context context, List<Order> orderList) {
        this.context = context;
        this.orderList = orderList;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_order, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order order = orderList.get(position);
        holder.textViewOrderId.setText("Mã đơn: #" + (position + 1));

        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        holder.textViewOrderDate.setText("Ngày đặt: " + dateFormat.format(order.getOrderDate()));

        NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
        holder.textViewOrderTotal.setText("Tổng tiền: " + formatter.format(order.getTotalAmount()));

        // --- CẬP NHẬT Ở ĐÂY ---
        if (order.getStatus() != null && !order.getStatus().isEmpty()) {
            holder.textViewOrderStatus.setText("Trạng thái: " + order.getStatus());
            switch (order.getStatus()) {
                case "Giao hàng thành công":
                    holder.textViewOrderStatus.setTextColor(Color.parseColor("#4CAF50")); // Green
                    break;
                case "Giao hàng thất bại":
                    holder.textViewOrderStatus.setTextColor(Color.RED);
                    break;
                default:
                    holder.textViewOrderStatus.setTextColor(Color.BLUE);
                    break;
            }
        } else {
            holder.textViewOrderStatus.setText("Trạng thái: Đang xử lý");
            holder.textViewOrderStatus.setTextColor(Color.GRAY);
        }

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, UserOrderDetailActivity.class);
            intent.putExtra("ORDER_ID", order.getOrderId());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    public static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView textViewOrderId, textViewOrderDate, textViewOrderTotal, textViewOrderStatus;
        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewOrderId = itemView.findViewById(R.id.textViewOrderId);
            textViewOrderDate = itemView.findViewById(R.id.textViewOrderDate);
            textViewOrderTotal = itemView.findViewById(R.id.textViewOrderTotal);
            textViewOrderStatus = itemView.findViewById(R.id.textViewOrderStatus);
        }
    }
}