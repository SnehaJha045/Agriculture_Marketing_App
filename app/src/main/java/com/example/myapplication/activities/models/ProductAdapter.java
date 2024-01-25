package com.example.myapplication.activities.models;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;

import java.util.List;
import java.util.Map;
import java.util.ArrayList;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {
    private List<ProductItem> productList;

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView categoryNameTextView, productNameTextView;

        public ViewHolder(View itemView) {
            super(itemView);
            categoryNameTextView = itemView.findViewById(R.id.categoryNameTextView);
            productNameTextView = itemView.findViewById(R.id.productNameTextView);
        }
    }

    // Update the constructor to accept List<ProductItem>
    public ProductAdapter(List<ProductItem> productList) {
        this.productList = productList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ProductItem productItem = productList.get(position);
        holder.productNameTextView.setText(productItem.getProductName()); // Adjust the method
        // Set category name as bold
       // holder.categoryNameTextView.setText(productItem.getCategoryName());
        holder.categoryNameTextView.setTypeface(null, Typeface.BOLD);

        // Set product name
        holder.productNameTextView.setText(productItem.getProductName());
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }
}