package com.example.myapplication.activities;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.example.myapplication.R;
import com.google.firebase.auth.FirebaseAuth;
import android.content.SharedPreferences;


public class MainActivity extends AppCompatActivity {
    ProgressBar progressBar;
    FirebaseAuth auth;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Check if the user is already logged in (stay logged in)
       SharedPreferences sharedPreferences = getSharedPreferences("my_prefs", MODE_PRIVATE);
        boolean isLoggedIn = sharedPreferences.getBoolean("is_logged_in", false);

        auth=FirebaseAuth.getInstance();

        progressBar=findViewById(R.id.progressBar3);
        progressBar.setVisibility(View.GONE);

        if (isLoggedIn) {
            // Navigate to the HomeActivity
           startActivity(new Intent(MainActivity.this, Homepage.class));
            finish(); // Finish the WelcomeActivity
        }

//     if(null != auth.getCurrentUser()){
//      progressBar.setVisibility(View.VISIBLE);
//        Toast.makeText(this, "please wait you are already logged in", Toast.LENGTH_SHORT).show();
//        startActivity(new Intent(MainActivity.this, Homepage.class));
//      finish(); // Finish the MainActivity
//        }
    }

    public void Login(View view) {
        startActivity(new Intent(MainActivity.this, Login.class));
    }

    public void Registration(View view) {
        startActivity(new Intent(MainActivity.this, Registration.class));
    }
}