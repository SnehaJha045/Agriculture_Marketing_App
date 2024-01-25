package com.example.myapplication;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.activities.models.BuyItemAdapter;
import com.example.myapplication.activities.models.SaleItem;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class ItemForSaleFragment extends Fragment {
    private DatabaseReference itemForSaleReference;
    private List<SaleItem> saleItemList;
    private RecyclerView recyclerViewUserItems;
    private BuyItemAdapter buyItemAdapter;
    private DatabaseReference categoriesRef;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.item_for_sale, container, false);

        // Get categoryId from arguments
        Bundle bundle = getArguments();
        if (bundle != null) {
            String categoryId = bundle.getString("categoryId");
            if (categoryId != null && !categoryId.isEmpty()) {
                // Initialize Firebase references
                categoriesRef = FirebaseDatabase.getInstance().getReference().child("categories");
                itemForSaleReference = FirebaseDatabase.getInstance().getReference()
                        .child("categories").child(categoryId).child("products").child("ItemForSale");

                // Initialize RecyclerView
                recyclerViewUserItems = view.findViewById(R.id.recyclerViewUserItems);
                saleItemList = new ArrayList<>();
                buyItemAdapter = new BuyItemAdapter(saleItemList);
                LinearLayoutManager layoutManager = new LinearLayoutManager(getContext());
                recyclerViewUserItems.setLayoutManager(layoutManager);
                recyclerViewUserItems.setAdapter(buyItemAdapter);

                // Fetch items for sale from the selected category
                fetchItemsForSaleFromCategory(categoryId);

            } else {
                // Handle the case where categoryId is null or empty
                Toast.makeText(requireContext(), "Invalid category ID", Toast.LENGTH_SHORT).show();
            }
        }

        return view;
    }

    private void fetchItemsForSaleFromCategory(String categoryId) {
        // Clear the list before fetching new data
        saleItemList.clear();

        // Fetch ItemForSale from the selected category
        DatabaseReference categoryReference = categoriesRef.child(categoryId).child("products");
        categoryReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                for (DataSnapshot productSnapshot : dataSnapshot.getChildren()) {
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

                // Notify the adapter that the data has changed
                buyItemAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // Handle error
            }
        });
    }}