package com.example.btbmm;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {

    public interface CategoryListener {
        void onEditClicked(Category category);
        void onDeleteClicked(Category category);
        void onCategoryClicked(Category category); // Thêm hàm này
    }

    private Context context;
    private List<Category> categoryList;
    private CategoryListener listener;

    public CategoryAdapter(Context context, List<Category> categoryList, CategoryListener listener) {
        this.context = context;
        this.categoryList = categoryList;
        this.listener = listener;
    }

    @NonNull @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_category, parent, false);
        return new CategoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        Category category = categoryList.get(position);
        holder.textViewName.setText(category.getName());

        holder.buttonEdit.setOnClickListener(v -> {
            if (listener != null) listener.onEditClicked(category);
        });
        holder.buttonDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDeleteClicked(category);
        });
        // Thêm sự kiện click cho cả item
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onCategoryClicked(category);
        });
    }

    @Override public int getItemCount() { return categoryList.size(); }

    public static class CategoryViewHolder extends RecyclerView.ViewHolder {
        TextView textViewName;
        ImageButton buttonEdit, buttonDelete;
        public CategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewName = itemView.findViewById(R.id.textViewCategoryName);
            buttonEdit = itemView.findViewById(R.id.buttonEditCategory);
            buttonDelete = itemView.findViewById(R.id.buttonDeleteCategory);
        }
    }
}