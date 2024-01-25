package com.example.myapplication.activities.models;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.myapplication.R;

import java.util.List;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.example.myapplication.R;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class BuyItemAdapter extends RecyclerView.Adapter<BuyItemAdapter.ViewHolder> {

    private List<SaleItem> saleItemList;

    public BuyItemAdapter(List<SaleItem> saleItemList) {
        this.saleItemList = saleItemList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.sale_buyerview, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        SaleItem saleItem = saleItemList.get(position);

        // Set data to the views in the ViewHolder
        holder.editTextProductName.setText(saleItem.getProductName());
        holder.editTextQuantity.setText("Quantity: " + saleItem.getQuantity());
        holder.editTextPrice.setText("Price: " + saleItem.getPrice());
        Glide.with(holder.itemView.getContext())
                .load(saleItem.getImageUrl())
                .into(holder.imageViewProduct);
    }

    @Override
    public int getItemCount() {
        return saleItemList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        private ImageView imageViewProduct;
        private EditText editTextProductName;
        private EditText editTextQuantity;
        private EditText editTextPrice;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imageViewProduct = itemView.findViewById(R.id.imageViewProduct);
            editTextProductName = itemView.findViewById(R.id.editTextProductName);
            editTextQuantity = itemView.findViewById(R.id.editTextQuantity);
            editTextPrice = itemView.findViewById(R.id.editTextPrice);
        }
    }
}