package com.example.btbmm;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    public interface CartInteractionListener {
        void onItemDeleted(CartItem item);
        void onQuantityChanged(CartItem item, int newQuantity);
    }
    private Context context;
    private List<CartItem> cartItemList;
    private CartInteractionListener listener;

    public CartAdapter(Context context, List<CartItem> cartItemList, CartInteractionListener listener) {
        this.context = context;
        this.cartItemList = cartItemList;
        this.listener = listener;
    }

    @NonNull @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        CartItem item = cartItemList.get(position);
        holder.cartTextViewTitle.setText(item.getTitle());
        NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
        holder.cartTextViewPrice.setText(formatter.format(item.getSalePrice()));
        holder.cartTextViewQuantity.setText(String.valueOf(item.getQuantity()));
        Glide.with(context).load(item.getImageUrl()).into(holder.cartImageViewBook);

        holder.buttonDelete.setOnClickListener(v -> { if (listener != null) listener.onItemDeleted(item); });
        holder.buttonIncrease.setOnClickListener(v -> { if (listener != null) listener.onQuantityChanged(item, (int) (item.getQuantity() + 1)); });
        holder.buttonDecrease.setOnClickListener(v -> { if (listener != null && item.getQuantity() > 1) listener.onQuantityChanged(item, (int) (item.getQuantity() - 1)); });
    }

    @Override public int getItemCount() { return cartItemList.size(); }

    public static class CartViewHolder extends RecyclerView.ViewHolder {
        ImageView cartImageViewBook;
        TextView cartTextViewTitle, cartTextViewPrice, cartTextViewQuantity;
        Button buttonIncrease, buttonDecrease;
        ImageButton buttonDelete;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);
            cartImageViewBook = itemView.findViewById(R.id.cartImageViewBook);
            cartTextViewTitle = itemView.findViewById(R.id.cartTextViewTitle);
            cartTextViewPrice = itemView.findViewById(R.id.cartTextViewPrice);
            cartTextViewQuantity = itemView.findViewById(R.id.cartTextViewQuantity);
            buttonIncrease = itemView.findViewById(R.id.buttonIncrease);
            buttonDecrease = itemView.findViewById(R.id.buttonDecrease);
            buttonDelete = itemView.findViewById(R.id.buttonDelete);
        }
    }
}