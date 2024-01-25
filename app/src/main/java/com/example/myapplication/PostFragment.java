package com.example.myapplication;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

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
public class PostFragment extends Fragment {

    // Replace this with your actual list of names to be verified
    private boolean navigationCompleted = false;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_post, container, false);
        Toast.makeText(requireContext(), "Please wait a sec", Toast.LENGTH_SHORT).show();
        checkUserProfileType();
        return view;
    }


    private void navigateToUpgradeScreenFragment() {
        if (isAdded()) {
            // Set the flag to true to indicate that navigation has occurred
            navigationCompleted = true;
            // Replace this with your code to navigate to the UpgradeSellerFragment
            FragmentTransaction transaction = requireActivity().getSupportFragmentManager().beginTransaction();
            transaction.replace(R.id.fragment_container, new UpgradeScreenFragment());
            transaction.addToBackStack(null);
            transaction.commit();
        }
    }
    private void navigateToAddItemsFragment() {
            // Set the flag to true to indicate that navigation has occurred
            navigationCompleted = true;
            // Replace this with your code to navigate to the AddItemsFragment
            FragmentTransaction transaction = requireActivity().getSupportFragmentManager().beginTransaction();
            transaction.replace(R.id.fragment_container, new Additems());
            transaction.addToBackStack(null);
            transaction.commit();
    }
    private void checkUserProfileType() {
        FirebaseUser firebaseUser = FirebaseAuth.getInstance().getCurrentUser();
        if (firebaseUser != null) {
            DatabaseReference userRef = FirebaseDatabase.getInstance().getReference()
                    .child("users")
                    .child(firebaseUser.getUid());

            userRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    if (dataSnapshot.exists()) {
                        UserModel user = dataSnapshot.getValue(UserModel.class);
                        if (user != null) {
                            String userProfileType = user.getProfileType();
                            if ("farmer".equalsIgnoreCase(userProfileType)) {

                                navigateToAddItemsFragment();
                            } else {
                                // If the user is not a farmer, navigate to FormSubmittedPage
                                navigateToUpgradeScreenFragment();
                            }
                        }
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {
                    // Handle onCancelled if needed
                }
            });
        }
    }


}