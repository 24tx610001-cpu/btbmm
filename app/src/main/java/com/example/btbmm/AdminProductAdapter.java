package com.example.btbmm;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class AdminProductAdapter extends RecyclerView.Adapter<AdminProductAdapter.ProductViewHolder> {

    public interface AdminProductListener {
        void onEditClicked(Book book);
        void onDeleteClicked(Book book);
    }

    private Context context;
    private List<Book> bookList;
    private AdminProductListener listener;

    public AdminProductAdapter(Context context, List<Book> bookList, AdminProductListener listener) {
        this.context = context;
        this.bookList = bookList;
        this.listener = listener;
    }

    @NonNull @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_admin_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Book book = bookList.get(position);
        holder.adminTextViewTitle.setText(book.getTitle());
        NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
        holder.adminTextViewPrice.setText(formatter.format(book.getSalePrice()));
        Glide.with(context).load(book.getImageUrl()).into(holder.adminImageViewBook);

        holder.buttonEditProduct.setOnClickListener(v -> listener.onEditClicked(book));
        holder.buttonDeleteProduct.setOnClickListener(v -> listener.onDeleteClicked(book));
    }

    @Override public int getItemCount() { return bookList.size(); }

    public static class ProductViewHolder extends RecyclerView.ViewHolder {
        ImageView adminImageViewBook;
        TextView adminTextViewTitle, adminTextViewPrice;
        ImageButton buttonEditProduct, buttonDeleteProduct;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            adminImageViewBook = itemView.findViewById(R.id.adminImageViewBook);
            adminTextViewTitle = itemView.findViewById(R.id.adminTextViewTitle);
            adminTextViewPrice = itemView.findViewById(R.id.adminTextViewPrice);
            buttonEditProduct = itemView.findViewById(R.id.buttonEditProduct);
            buttonDeleteProduct = itemView.findViewById(R.id.buttonDeleteProduct);
        }
    }
}