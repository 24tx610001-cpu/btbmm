package com.example.btbmm;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class VoucherAdapter extends RecyclerView.Adapter<VoucherAdapter.VoucherViewHolder> {

    public interface VoucherListener {
        void onDeleteClicked(Voucher voucher);
        void onEditClicked(Voucher voucher);
    }

    private Context context;
    private List<Voucher> voucherList;
    private VoucherListener listener;

    public VoucherAdapter(Context context, List<Voucher> voucherList, VoucherListener listener) {
        this.context = context;
        this.voucherList = voucherList;
        this.listener = listener;
    }

    @NonNull @Override
    public VoucherViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_voucher, parent, false);
        return new VoucherViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VoucherViewHolder holder, int position) {
        Voucher voucher = voucherList.get(position);
        holder.textViewCode.setText(voucher.getCode());
        holder.textViewPercentage.setText("Giảm " + voucher.getDiscountPercentage() + "%");

        if (voucher.getExpiryDate() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            holder.textViewExpiry.setText("Hết hạn: " + sdf.format(voucher.getExpiryDate()));
        } else {
            holder.textViewExpiry.setText("Không có ngày hết hạn");
        }

        holder.buttonDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDeleteClicked(voucher);
        });
        holder.buttonEdit.setOnClickListener(v -> {
            if (listener != null) listener.onEditClicked(voucher);
        });
    }

    @Override public int getItemCount() { return voucherList.size(); }

    public static class VoucherViewHolder extends RecyclerView.ViewHolder {
        TextView textViewCode, textViewPercentage, textViewExpiry;
        ImageButton buttonEdit, buttonDelete;
        public VoucherViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewCode = itemView.findViewById(R.id.textViewVoucherCode);
            textViewPercentage = itemView.findViewById(R.id.textViewVoucherPercentage);
            textViewExpiry = itemView.findViewById(R.id.textViewVoucherExpiry);
            buttonEdit = itemView.findViewById(R.id.buttonEditVoucher);
            buttonDelete = itemView.findViewById(R.id.buttonDeleteVoucher);
        }
    }
}