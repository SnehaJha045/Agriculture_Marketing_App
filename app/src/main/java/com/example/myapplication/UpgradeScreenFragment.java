package com.example.myapplication;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import com.example.myapplication.activities.models.UserModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class UpgradeScreenFragment extends Fragment {
    private final List<String> adminVerificationRequests = new ArrayList<>();
    private boolean navigationCompleted = false;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_upgrade_screen, container, false);

        // Fetch data from Firebase and initialize the adminVerificationRequests list
        fetchAdminVerificationRequests();
        Button btnUpgrade = view.findViewById(R.id.btnUpgrade);
        btnUpgrade.setOnClickListener(v -> checkAdminVerificationRequestsAndNavigate());
        return view;
    }
    private void fetchAdminVerificationRequests() {
        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("AdminVerificationRequests");
        databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                for (DataSnapshot userSnapshot : dataSnapshot.getChildren()) {
                    String name = userSnapshot.child("name").getValue(String.class);
                    // Add the retrieved name to the adminVerificationRequests list
                    adminVerificationRequests.add(name);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });
    }
    private void checkAdminVerificationRequestsAndNavigate() {
        FirebaseUser firebaseUser = FirebaseAuth.getInstance().getCurrentUser();
        if (firebaseUser != null) {
            String currentUserDisplayName = firebaseUser.getDisplayName();
            if (!navigationCompleted) {
                // Check if the current user's name is in the adminVerificationRequests list
                isAdminVerificationRequest(currentUserDisplayName);
            } else {
                // If navigation has already occurred, skip further checks
                navigateToUpgradeSellerFragment();
            }
        } else {

            Toast.makeText(requireContext(), "User not authenticated", Toast.LENGTH_SHORT).show();
        }
    }
    private void isAdminVerificationRequest(String userName) {
        DatabaseReference verificationRequestsRef = FirebaseDatabase.getInstance().getReference("AdminVerificationRequests");

        verificationRequestsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    for (DataSnapshot userSnapshot : dataSnapshot.getChildren()) {
                        String name = userSnapshot.child("name").getValue(String.class);
                        if (name != null && name.equalsIgnoreCase(userName)) {
                            // If the name is in the list, return true
                            navigateToFormSubmittedPage();
                            return;
                        }
                    }

                    navigateToUpgradeSellerFragment();
                } else {
                    navigateToUpgradeSellerFragment();
                    //  Toast.makeText(requireContext(), "No data in AdminVerificationRequests", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // Handle the error if there is any issue with database access
                Toast.makeText(requireContext(), "Database error: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

    }
    private void navigateToFormSubmittedPage() {
        navigationCompleted = true;
        // Replace this with your code to navigate to the "formsubmitted" page
        FragmentTransaction transaction = requireActivity().getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.fragment_container, new FormSumittedFragment());
        transaction.addToBackStack(null);
        transaction.commit();
    }

    private void navigateToUpgradeSellerFragment() {
            // Set the flag to true to indicate that navigation has occurred
            navigationCompleted = true;
            // Replace this with your code to navigate to the UpgradeSellerFragment
            FragmentTransaction transaction = requireActivity().getSupportFragmentManager().beginTransaction();
            transaction.replace(R.id.fragment_container, new UpgradeSellerFragment());
            transaction.addToBackStack(null);
            transaction.commit();
    }
}