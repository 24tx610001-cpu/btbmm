package com.example.btbmm;

import android.content.Context;
import android.content.Intent;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class BookAdapter extends RecyclerView.Adapter<BookAdapter.BookViewHolder> {

    private Context context;
    private List<Book> bookList;

    public BookAdapter(Context context, List<Book> bookList) {
        this.context = context;
        this.bookList = bookList;
    }

    @NonNull @Override
    public BookViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_book, parent, false);
        return new BookViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookViewHolder holder, int position) {
        Book book = bookList.get(position);
        holder.textViewTitle.setText(book.getTitle());
        NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
        holder.textViewSalePrice.setText(formatter.format(book.getSalePrice()));

        if (book.getPrice() > book.getSalePrice()) {
            holder.textViewPrice.setVisibility(View.VISIBLE);
            holder.textViewDiscount.setVisibility(View.VISIBLE);
            holder.textViewPrice.setText(formatter.format(book.getPrice()));
            holder.textViewPrice.setPaintFlags(holder.textViewPrice.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            long discountPercent = 100 - (book.getSalePrice() * 100 / book.getPrice());
            holder.textViewDiscount.setText("-" + discountPercent + "%");
        } else {
            holder.textViewPrice.setVisibility(View.GONE);
            holder.textViewDiscount.setVisibility(View.GONE);
        }
        Glide.with(context).load(book.getImageUrl()).into(holder.imageViewBook);
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, DetailActivity.class);
            intent.putExtra("BOOK_ID", book.getBookId());
            context.startActivity(intent);
        });
    }

    @Override public int getItemCount() { return bookList.size(); }

    public static class BookViewHolder extends RecyclerView.ViewHolder {
        ImageView imageViewBook;
        TextView textViewTitle, textViewSalePrice, textViewPrice, textViewDiscount;
        public BookViewHolder(@NonNull View itemView) {
            super(itemView);
            imageViewBook = itemView.findViewById(R.id.imageViewBook);
            textViewTitle = itemView.findViewById(R.id.textViewTitle);
            textViewSalePrice = itemView.findViewById(R.id.textViewSalePrice);
            textViewPrice = itemView.findViewById(R.id.textViewPrice);
            textViewDiscount = itemView.findViewById(R.id.textViewDiscount);
        }
    }
}