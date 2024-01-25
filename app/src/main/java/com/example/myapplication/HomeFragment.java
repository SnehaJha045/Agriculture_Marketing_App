package com.example.myapplication;

import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.myapplication.activities.models.BuyItemAdapter;
import com.example.myapplication.activities.models.Category;
import com.example.myapplication.activities.models.CategoryAdapter;
import com.example.myapplication.activities.models.SaleItem;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.ArrayList;
import java.util.List;



public class HomeFragment extends Fragment {

    private DatabaseReference categoriesRef;
    private StorageReference storageRef;
    private Uri selectedImageUri;
    private DatabaseReference productsReference;
    private List<SaleItem> saleItemList;
    private RecyclerView categoryRecyclerView;
    private CategoryAdapter categoryAdapter;
    private List<Category> categoryList;
    private DatabaseReference itemForSaleReference;
    private RecyclerView recyclerViewUserItems;
    private BuyItemAdapter buyItemAdapter;
    private SwipeRefreshLayout swipeRefreshLayout;
    private FirebaseAuth auth;
    FirebaseUser currentUser;

    String displayName;
   String  phoneNumber;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_home, container, false);


        swipeRefreshLayout = view.findViewById(R.id.swipeRefreshLayout);
        categoriesRef = FirebaseDatabase.getInstance().getReference().child("categories");
        storageRef = FirebaseStorage.getInstance().getReference().child("category_images");

        // Set up refresh listener that triggers a refresh on swipe
        swipeRefreshLayout.setOnRefreshListener(() -> {
            // Perform data reload when the user swipes to refresh
            loadCategories();
        });


        // Initialize RecyclerView
        categoryRecyclerView = view.findViewById(R.id.categoryRecyclerView);
        categoryList = new ArrayList<>();
        categoryAdapter = new CategoryAdapter(categoryList);
        GridLayoutManager layoutManager = new GridLayoutManager(getContext(), 5, GridLayoutManager.VERTICAL, false);
        categoryRecyclerView.setLayoutManager(layoutManager);
        categoryRecyclerView.setAdapter(categoryAdapter);
        loadCategories();

        // Initialize RecyclerView for user items
        recyclerViewUserItems = view.findViewById(R.id.recyclerViewUserItems);
        saleItemList = new ArrayList<>();
        buyItemAdapter = new BuyItemAdapter(saleItemList);
        GridLayoutManager layoutManagerS = new GridLayoutManager(getContext(), 1, GridLayoutManager.VERTICAL, false);
        recyclerViewUserItems.setLayoutManager(layoutManagerS);
        recyclerViewUserItems.setAdapter(buyItemAdapter);
        // Firebase References
        categoriesRef = FirebaseDatabase.getInstance().getReference().child("categories");
        productsReference = FirebaseDatabase.getInstance().getReference().child("products");
        itemForSaleReference = FirebaseDatabase.getInstance().getReference().child("itemForSale");
        auth = FirebaseAuth.getInstance();
        currentUser = FirebaseAuth.getInstance().getCurrentUser();

        fetchAllItemForSale();
        // Set the click listener for category items
        categoryAdapter.setOnItemClickListener(new CategoryAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Category category) {
                // Handle category click
                String categoryId = category.getCategoryId();
                navigateToItemForSaleFragment(category);
            }
        });


        return view;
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
    private void fetchAllItemForSale() {
        // Clear the list before fetching new data
        saleItemList.clear();

        // Fetch ItemForSale from all products and categories
        categoriesRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot categorySnapshot) {
                for (DataSnapshot category : categorySnapshot.getChildren()) {
                    // Get category details
                    String categoryId = category.child("categoryId").getValue(String.class);
                    String categoryName = category.child("categoryName").getValue(String.class);
                    String imageUrl = category.child("imageUrl").getValue(String.class);

                    // Fetch ItemForSale under the current category
                    DataSnapshot productsSnapshot = category.child("products");
                    for (DataSnapshot productSnapshot : productsSnapshot.getChildren()) {
                        for (DataSnapshot itemForSaleSnapshot : productSnapshot.child("ItemForSale").getChildren()) {
                            // Get data for ItemForSale
                            String itemName = itemForSaleSnapshot.child("productName").getValue(String.class);
                            String itemPrice = itemForSaleSnapshot.child("price").getValue(String.class);
                            String itemQuantity = itemForSaleSnapshot.child("quantity").getValue(String.class);
                            String itemDescription = itemForSaleSnapshot.child("description").getValue(String.class);
                            String itemLocation = itemForSaleSnapshot.child("location").getValue(String.class);
                            String itemImageUrl = itemForSaleSnapshot.child("imageUrl").getValue(String.class);
                            String farmerName = itemForSaleSnapshot.child("farmerName").getValue(String.class);
                            String farmerPhoneNumber = itemForSaleSnapshot.child("farmerPhoneNumber").getValue(String.class);

                            // Create SaleItem object and add to the list
                            SaleItem saleItem = new SaleItem(itemName, itemPrice, itemQuantity, itemDescription, itemLocation, itemImageUrl, farmerName, farmerPhoneNumber);
                            saleItemList.add(saleItem);
                        }
                    }
                }

                // Notify the adapter that the data has changed
                buyItemAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // Handle error
            }
        });
    }
    private void navigateToItemForSaleFragment(Category selectedCategory) {

        ItemForSaleFragment itemForSaleFragment = new ItemForSaleFragment();
        Bundle bundle = new Bundle();
        bundle.putString("categoryId", selectedCategory.getCategoryId());
        bundle.putString("categoryName", selectedCategory.getCategoryName());
        itemForSaleFragment.setArguments(bundle);

        FragmentTransaction transaction = getParentFragmentManager().beginTransaction();
        transaction.replace(R.id.fragment_container, itemForSaleFragment);
        transaction.addToBackStack(null);
        transaction.commit();
    }
}