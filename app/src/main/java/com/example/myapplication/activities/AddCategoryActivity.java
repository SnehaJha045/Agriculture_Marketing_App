package com.example.myapplication.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.myapplication.R;
import com.example.myapplication.activities.models.Category;
import com.example.myapplication.activities.models.CategoryAdapter;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.ArrayList;
import java.util.List;

public class AddCategoryActivity extends AppCompatActivity {

    private EditText categoryNameEditText;
    private ImageView categoryImageView;
    private Button addCategoryButton;

    private DatabaseReference categoriesRef;
    private StorageReference storageRef;
    private static final int PICK_IMAGE_REQUEST = 1;
    private Uri selectedImageUri;
    private RecyclerView categoryRecyclerView;
    private CategoryAdapter categoryAdapter;
    private List<Category> categoryList;
    private SwipeRefreshLayout swipeRefreshLayout;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_category);

        // Initialize views
        categoryNameEditText = findViewById(R.id.categoryNameEditText);
        categoryImageView = findViewById(R.id.categoryImageView);
        addCategoryButton = findViewById(R.id.addCategoryButton);
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);


        // Initialize Firebase Database and Storage references
        categoriesRef = FirebaseDatabase.getInstance().getReference().child("categories");
        storageRef = FirebaseStorage.getInstance().getReference().child("category_images");

        // Set click listener for selecting an image
        categoryImageView.setOnClickListener(view -> openGallery());
        addCategoryButton.setOnClickListener(view -> addCategory());
        // Set up refresh listener that triggers a refresh on swipe
        swipeRefreshLayout.setOnRefreshListener(() -> {
            // Perform data reload when the user swipes to refresh
            loadCategories();
        });


        // Initialize RecyclerView
        categoryRecyclerView = findViewById(R.id.categoryRecyclerView);
        categoryList = new ArrayList<>();
        categoryAdapter = new CategoryAdapter(categoryList);
        GridLayoutManager layoutManager = new GridLayoutManager(this, 2, GridLayoutManager.VERTICAL, false);
        //LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        categoryRecyclerView.setLayoutManager(layoutManager);
        categoryRecyclerView.setAdapter(categoryAdapter);
        // Load categories from Firebase and update the adapter
        loadCategories();
    }

    private void openGallery() {
        Intent galleryIntent = new Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(galleryIntent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null) {
             selectedImageUri = data.getData();

            // Set the selected image to the ImageView
            categoryImageView.setImageURI(selectedImageUri);
        }
    }

    private void addCategory() {
        String categoryName = categoryNameEditText.getText().toString().trim();
        if (!categoryName.isEmpty() && selectedImageUri != null) {
            // Generate a unique key for the new category
            String categoryId = categoriesRef.push().getKey();

            // Check if categoryId is not null before proceeding
            if (categoryId != null) {
                // Create a reference to the Firebase Storage location where you want to store the image
                StorageReference imageRef = storageRef.child(categoryId + ".jpg");

                // Upload the image to Firebase Storage
                imageRef.putFile(selectedImageUri)
                        .addOnSuccessListener(taskSnapshot -> {
                            // Image uploaded successfully, now get the download URL
                            imageRef.getDownloadUrl().addOnSuccessListener(uri -> {
                                saveImageUrlToDatabase(categoryId, categoryName, uri.toString());

                                // Reset input fields and show a success message
                                categoryNameEditText.setText("");
                                categoryImageView.setImageResource(R.drawable.baseline_add_24); // Set a default image or clear the image
                                // Reset the selectedImageUri to avoid saving the same image multiple times
                                selectedImageUri = null;
                            });
                        })
                        .addOnFailureListener(e -> {
                            // Handle unsuccessful uploads
                            Toast.makeText(AddCategoryActivity.this, "Image upload failed", Toast.LENGTH_SHORT).show();
                        });
            } else {
                Toast.makeText(this, "Failed to generate category ID", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "Please enter a category name and select an image", Toast.LENGTH_SHORT).show();
        }
    }
    private void saveImageUrlToDatabase(String categoryId, String categoryName, String imageUrl) {
        // Reference to the "categories" node in the Realtime Database
        DatabaseReference categoriesRef = FirebaseDatabase.getInstance().getReference().child("categories");

        // Create a Category object with the necessary details
        Category newCategory = new Category(categoryId, categoryName, imageUrl);

        // Save the new category in the "categories" node
        categoriesRef.child(categoryId).setValue(newCategory)
                .addOnSuccessListener(aVoid -> {
                    // Handle successful save
                    Toast.makeText(AddCategoryActivity.this, "Category added successfully", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    // Handle unsuccessful save
                    Log.e("SaveCategory", "Failed to save category details: " + e.getMessage());
                    Toast.makeText(AddCategoryActivity.this, "Failed to save category details", Toast.LENGTH_SHORT).show();
                });
    }
    private void loadCategories() {
        // Clear existing data in the categoryList
        categoryList.clear();

        swipeRefreshLayout.setRefreshing(false);

        // Add a ValueEventListener to retrieve data from Firebase
        categoriesRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                // Iterate through the dataSnapshot to get categories
                for (DataSnapshot categorySnapshot : dataSnapshot.getChildren()) {
                    // Extract category data
                    Category category = categorySnapshot.getValue(Category.class);
                    if (category != null) {
                        // Add the category to the list
                        categoryList.add(category);
                    }
                }

                // Notify the adapter of the data change
                categoryAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // Handle errors, if any
                Log.e("LoadCategories", "Failed to load categories: " + databaseError.getMessage());
            }
        });
    }
}