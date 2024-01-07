package com.example.myapplication;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

public class UpgradeSellerFragment extends Fragment {

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_upgrade_seller, container, false);
        Button submitButton = view.findViewById(R.id.btnSubmit);

        // Set an OnClickListener for the button
        submitButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Additems addItemsFragment = new Additems();

                // Replace the current fragment with the AddItemsFragment
                FragmentTransaction transaction = requireActivity().getSupportFragmentManager().beginTransaction();
                transaction.replace(R.id.fragment_container, addItemsFragment); // R.id.fragment_container is the ID of the FrameLayout in your activity's layout
                transaction.addToBackStack(null); // Optional: add the transaction to the back stack
                transaction.commit();
            }
        });


        return view;
    }

}