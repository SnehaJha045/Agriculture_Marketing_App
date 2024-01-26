package com.example.myapplication.activities;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.myapplication.R;
import com.example.myapplication.activities.models.Category;
import com.example.myapplication.activities.models.CustomArrayAdapter;
import com.example.myapplication.activities.models.Product;
import com.example.myapplication.activities.models.ProductAdapter;
import com.example.myapplication.activities.models.ProductItem;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.TaskCompletionSource;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class AddItems extends AppCompatActivity {
    private Spinner categorySpinner;
    private EditText productNameEditText;
    private Button addProductButton;
    // Firebase references
    private DatabaseReference categoriesRef;
    private DatabaseReference productsRef;
    private List<Category> categoryList;
    //private ArrayAdapter<String> categoryAdapter;
    private List<ProductItem> productList; // Declare productList

    private ProductAdapter productAdapter;

    private CustomArrayAdapter categoryAdapter;
    private Map<String, List<ProductItem>> categoryProductMap;

    private String categoryId;
    private String selectedCategoryId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_items);
        Category category = null;

        categorySpinner = findViewById(R.id.categorySpinner);
        productNameEditText = findViewById(R.id.ProductName);
        addProductButton = findViewById(R.id.addProductname);
        categoryList = new ArrayList<>();
        categoryAdapter = new CustomArrayAdapter(this, R.layout.spinner_dropdown_item, categoryList);
        categorySpinner.setAdapter(categoryAdapter);
        categoriesRef = FirebaseDatabase.getInstance().getReference().child("categories");
        productsRef = FirebaseDatabase.getInstance().getReference().child("products");
        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        recyclerView.setLayoutManager(layoutManager);
        productList = new ArrayList<>();
        categoryProductMap = new HashMap<>(); // Initialize categoryProductMap
        productAdapter = new ProductAdapter(productList);

        recyclerView.setAdapter(productAdapter);

        // Load categories into the spinner
        loadCategories();

        addProductButton.setOnClickListener(view -> addProduct());
    }
    private void loadCategories() {
        categoriesRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                categoryList.clear();
                Category category;
                for (DataSnapshot categorySnapshot : dataSnapshot.getChildren()) {
                    category = categorySnapshot.getValue(Category.class);
                    if (category != null) {
                        categoryList.add(category);
                        fetchProductsForCategory(category);
                    }
                }
                categoryAdapter.notifyDataSetChanged();

                categoryAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
                categorySpinner.setAdapter(categoryAdapter);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(AddItems.this, "Failed to load categories", Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void fetchProductsForCategory(Category category) {
        if (category == null || category.getCategoryId() == null) {
            // Log an error or handle the case where category or category ID is null
            Log.e("FetchProducts", "Category or Category ID is null");
            return;
        }
        String categoryId = category.getCategoryId();

        DatabaseReference productsReference = categoriesRef.child(categoryId).child("products");

        productsReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                List<ProductItem> products = new ArrayList<>();

                // Add category name as a header
                products.add(new ProductItem(category.getCategoryName()));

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
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(AddItems.this, "Failed to fetch products for category", Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void addProduct() {
        String selectedCategoryId = getSelectedCategoryId();
        productsRef = FirebaseDatabase.getInstance().getReference().child("products");

        if (selectedCategoryId != null) {
            // Get the product name from the EditText
            String productName = productNameEditText.getText().toString().trim();

            if (!productName.isEmpty()) {
                // Check if the product name already exists
                isProductNameExists(selectedCategoryId, productName).addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        boolean productExists = task.getResult();

                        if (!productExists) {
                            // Generate a unique key for the new product
                            String productId = productsRef.push().getKey();

                            if (productId != null) {
                                // Create a Product object with the necessary details
                                Product newProduct = new Product(productName);

                                // Save the new product under the selected category
                                categoriesRef.child(selectedCategoryId).child("products").child(productId).setValue(newProduct)
                                        .addOnSuccessListener(aVoid -> {
                                            // Handle successful save
                                            Toast.makeText(AddItems.this, "Product added successfully", Toast.LENGTH_SHORT).show();

                                            // Clear the input fields
                                            productNameEditText.setText("");
                                        })
                                        .addOnFailureListener(e -> {
                                            // Handle unsuccessful save
                                            Log.e("AddProduct", "Failed to save product details: " + e.getMessage());
                                            Toast.makeText(AddItems.this, "Failed to save product details", Toast.LENGTH_SHORT).show();
                                        });
                            } else {
                                Toast.makeText(this, "Failed to generate product ID", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(this, "Product with the same name already exists", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        // Handle query failure
                        Toast.makeText(AddItems.this, "Failed to check product existence", Toast.LENGTH_SHORT).show();
                    }
                });
            } else {
                Toast.makeText(this, "Please enter a product name", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "Please select a category", Toast.LENGTH_SHORT).show();
        }
    }
    // Utility method to check if the product name exists within a specific category
    private Task<Boolean> isProductNameExists(String categoryId, String productName) {
        // Check if the product name already exists in the database within the specified category
        DatabaseReference categoryProductsRef = categoriesRef.child(categoryId).child("products");

        Query query = categoryProductsRef.orderByChild("productName").equalTo(productName);

        TaskCompletionSource<Boolean> taskCompletionSource = new TaskCompletionSource<>();

        query.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                boolean exists = dataSnapshot.exists();
                taskCompletionSource.setResult(exists);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                taskCompletionSource.setException(databaseError.toException());
            }
        });

        return taskCompletionSource.getTask();
    }
    // Utility method to get the selected category ID from the Spinner
    private String getSelectedCategoryId() {
        int selectedPosition = categorySpinner.getSelectedItemPosition();
        if (selectedPosition >= 0 && selectedPosition < categoryList.size()) {
            Category selectedCategory = categoryList.get(selectedPosition);
            return selectedCategory.getCategoryId();
        } else {
            return null;
        }
    }

}
