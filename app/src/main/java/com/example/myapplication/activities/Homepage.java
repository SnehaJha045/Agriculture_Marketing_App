package com.example.myapplication.activities;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import android.os.Bundle;

import com.example.myapplication.BookingFragment;
import com.example.myapplication.HomeFragment;
import com.example.myapplication.PostFragment;
import com.example.myapplication.ProfileFragment;
import com.example.myapplication.R;
import com.example.myapplication.databinding.ActivityHomepageBinding;

public class Homepage extends AppCompatActivity {
    ActivityHomepageBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
                binding = ActivityHomepageBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        replaceFragment(new HomeFragment());
        binding.bottomNavigationView.setBackground(null);

        binding.bottomNavigationView.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.Booked) {
                replaceFragment(new BookingFragment());
            } else if (item.getItemId() == R.id.Post) {
                replaceFragment(new PostFragment());
            } else if (item.getItemId() == R.id.Profile) {
                replaceFragment(new ProfileFragment());
            }
            else if (item.getItemId()==R.id.Home) {
                replaceFragment(new HomeFragment());
            }


            return true;
        });
        if (getIntent().getBooleanExtra("navigateToProfile", false)) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new ProfileFragment())
                    .commit();
            // Update the selected item in the BottomNavigationView
            binding.bottomNavigationView.setSelectedItemId(R.id.Profile);
        }
    }

    private void replaceFragment(Fragment fragment) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.replace(R.id.fragment_container, fragment);
        fragmentTransaction.commit();
    }
}