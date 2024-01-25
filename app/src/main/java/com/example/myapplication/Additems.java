package com.example.myapplication;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.activities.models.SaleItem;
import com.example.myapplication.activities.models.SaleItemAdapter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;


public class Additems extends Fragment {
    private DatabaseReference categoriesRef;
    private DatabaseReference saleref;
    private FirebaseUser currentUser;
    private DatabaseReference productsReference;
    private RecyclerView recyclerViewUserItems;
    private SaleItemAdapter saleItemAdapter;
    private List<SaleItem> saleItemList;
    private DatabaseReference itemForSaleReference;
    private FirebaseAuth auth;

    String displayName;
    private DatabaseReference databaseReference;
    public Additems() {
        // Required empty public constructor
    }
    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);

        auth = FirebaseAuth.getInstance();
        currentUser = auth.getCurrentUser();

        currentUser = auth.getCurrentUser();

        if (currentUser != null) {
            displayName = currentUser.getDisplayName();

            if (displayName != null) {
                Log.d("FetchUserItemForSale", "User details: " + displayName);
                fetchUserItemForSale(displayName);
            } else {
                Log.e("FetchUserItemForSale", "User details (displayName) are null");
            }
        } else {
            Log.e("FetchUserItemForSale", "Current user is null (user not signed in)");
        }
    }
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_additems, container, false);
        CardView cardView = view.findViewById(R.id.cardView);
        currentUser = FirebaseAuth.getInstance().getCurrentUser();
        // Initialize RecyclerView for user items
        recyclerViewUserItems = view.findViewById(R.id.recyclerViewUserItems);
        saleItemList = new ArrayList<>();
        saleItemAdapter = new SaleItemAdapter(saleItemList);
        recyclerViewUserItems.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerViewUserItems.setAdapter(saleItemAdapter);

        // Firebase References
        categoriesRef = FirebaseDatabase.getInstance().getReference().child("categories");
        productsReference = FirebaseDatabase.getInstance().getReference().child("products");
        itemForSaleReference = FirebaseDatabase.getInstance().getReference().child("itemForSale");
        //fetchAllItemForSale();
        cardView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                navigateToAddProduct();
            }

            private void navigateToAddProduct() {
                if (isAdded()) {
                    FragmentTransaction transaction = requireActivity().getSupportFragmentManager().beginTransaction();
                    transaction.replace(R.id.fragment_container, new AddproductsDetails());
                    transaction.addToBackStack(null);
                    transaction.commit();
                }
            }
        });

        return view;
    }
    private void fetchUserItemForSale(String displayName) {
        // Clear the list before fetching new data
        saleItemList.clear();

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Log.e("FetchUserItemForSale", "Current user is null");
            return;
        }

        DatabaseReference itemForSaleRef = FirebaseDatabase.getInstance().getReference().child("categories");

        itemForSaleRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                for (DataSnapshot categorySnapshot : dataSnapshot.getChildren()) {
                    for (DataSnapshot productSnapshot : categorySnapshot.child("products").getChildren()) {
                        for (DataSnapshot itemForSaleSnapshot : productSnapshot.child("ItemForSale").getChildren()) {
                            // Get data for ItemForSale
                            String itemName = itemForSaleSnapshot.child("productName").getValue(String.class);
                            String farmerName = itemForSaleSnapshot.child("farmerName").getValue(String.class);
                            String itemPrice = itemForSaleSnapshot.child("price").getValue(String.class);
                            String itemQuantity = itemForSaleSnapshot.child("quantity").getValue(String.class);
                            String itemDescription = itemForSaleSnapshot.child("description").getValue(String.class);
                            String itemLocation = itemForSaleSnapshot.child("location").getValue(String.class);
                            String itemImageUrl = itemForSaleSnapshot.child("imageUrl").getValue(String.class);
                            String farmerPhoneNumber = itemForSaleSnapshot.child("farmerPhoneNumber").getValue(String.class);

                            Log.d("FetchUserItemForSale", "Checking item: " + itemName + " Farmer: " + farmerName);

                            // Check if the item belongs to the current user
                            if (farmerName != null && farmerName.equals(displayName)) {
                                SaleItem saleItem = new SaleItem(itemName, itemPrice, itemQuantity, itemDescription, itemLocation, itemImageUrl, farmerName, farmerPhoneNumber);
                                saleItemList.add(saleItem);
                                Log.d("FetchUserItemForSale", "Added item: " + itemName);
                            }
                        }
                    }
                }

                // Notify the adapter that the data has changed
                saleItemAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // Handle error
                Log.e("FetchUserItemForSale", "Failed to fetch user items: " + databaseError.getMessage());
            }
        });
    }
    }