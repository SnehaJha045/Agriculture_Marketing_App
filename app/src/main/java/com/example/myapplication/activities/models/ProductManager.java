package com.example.myapplication.activities.models;

import android.content.Context;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class ProductManager {

    private DatabaseReference categoriesRef;
    private ArrayAdapter<ProductItem> productAdapter;


    private Context context;

    public ProductManager(Context context) {
        this.context = context;
        this.categoriesRef = FirebaseDatabase.getInstance().getReference().child("your_categories_path");
        this.productAdapter = new ArrayAdapter<>(context, android.R.layout.simple_dropdown_item_1line);
    }


    public void fetchProductsForCategory(Category category, final ArrayAdapter<String> productNameAdapter) {
        String categoryId = category.getCategoryId();

        DatabaseReference productsReference = categoriesRef.child(categoryId).child("products");
        categoriesRef = FirebaseDatabase.getInstance().getReference().child("your_categories_path");
         List<ProductItem> productList = new ArrayList<>();
        productAdapter = new ArrayAdapter<>(context, android.R.layout.simple_dropdown_item_1line);

        productsReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                List<ProductItem> products = new ArrayList<>();

                // Add category name as a header
                products.add(new ProductItem(category.getCategoryName())); // Use the appropriate method to get the category name

                for (DataSnapshot productSnapshot : dataSnapshot.getChildren()) {
                    String productName = productSnapshot.child("productName").getValue(String.class);
                    if (productName != null) {
                        ProductItem productItem = new ProductItem(productName);
                        products.add(productItem);
                    }
                }

                // Update the productList and notify the adapter
                productList.addAll(products);
                productAdapter.notifyDataSetChanged();

                // Fetch product names and update the adapter
                List<String> productNames = getProductNamesFromProductList(products);
                productNameAdapter.clear();
                productNameAdapter.addAll(productNames);
                productNameAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // Handle cancellation
            }
        });
    }

    private List<String> getProductNamesFromProductList(List<ProductItem> products) {
        List<String> productNames = new ArrayList<>();
        for (ProductItem productItem : products) {
            // Assuming ProductItem has a method to get the product name
            productNames.add(productItem.getProductName());
        }
        return productNames;
    }

    // ... existing code ...
}