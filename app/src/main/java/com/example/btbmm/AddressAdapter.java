package com.example.btbmm;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class AddressAdapter extends RecyclerView.Adapter<AddressAdapter.AddressViewHolder> {

    public interface AddressInteractionListener {
        void onDeleteClicked(Address address);
        void onEditClicked(Address address);
    }

    private Context context;
    private List<Address> addressList;
    private AddressInteractionListener listener;

    public AddressAdapter(Context context, List<Address> addressList, AddressInteractionListener listener) {
        this.context = context;
        this.addressList = addressList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public AddressViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_address, parent, false);
        return new AddressViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AddressViewHolder holder, int position) {
        Address address = addressList.get(position);
        holder.textViewName.setText(address.getName());
        holder.textViewPhone.setText(address.getPhone());
        holder.textViewAddress.setText(address.getAddress());

        holder.buttonDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteClicked(address);
            }
        });

        holder.buttonEdit.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditClicked(address);
            }
        });
    }

    @Override
    public int getItemCount() {
        return addressList.size();
    }

    public static class AddressViewHolder extends RecyclerView.ViewHolder {
        TextView textViewName, textViewPhone, textViewAddress;
        Button buttonEdit, buttonDelete; // --- SỬA LẠI KIỂU DỮ LIỆU Ở ĐÂY ---

        public AddressViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewName = itemView.findViewById(R.id.textViewAddressName);
            textViewPhone = itemView.findViewById(R.id.textViewAddressPhone);
            textViewAddress = itemView.findViewById(R.id.textViewAddressDetails);
            buttonEdit = itemView.findViewById(R.id.buttonEditAddress); // Giờ sẽ tìm thấy Button
            buttonDelete = itemView.findViewById(R.id.buttonDeleteAddress); // Giờ sẽ tìm thấy Button
        }
    }
}