package com.example.myapplication.activities;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.myapplication.R;
import com.example.myapplication.activities.models.User;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;
public class NamelistActivity extends AppCompatActivity implements UserAdapter.OnItemClickListener {
    private SwipeRefreshLayout swipeRefreshLayout;
    private RecyclerView recyclerView;
    private UserAdapter userAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_namelist);

        recyclerView = findViewById(R.id.recyclerView);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);


        // Initialize Firebase
        try {
            FirebaseOptions options = new FirebaseOptions.Builder()
                    .setApplicationId("agriculture-marketing-app")
                    .setApiKey("AIzaSyA1jjWxmpiIssazrPtMOWu_WXMJS0uPaOM ")
                    .setDatabaseUrl("https://agriculture-marketing-app-default-rtdb.firebaseio.com/")
                    .build();
            FirebaseApp.initializeApp(this, options);
        } catch (Exception e) {
            e.printStackTrace();
        }

        userAdapter = new UserAdapter(this, new ArrayList<>(), this); // Initialize userAdapter
        recyclerView.setAdapter(userAdapter);
        fetchDataFromFirebase();
        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                fetchDataFromFirebase();
            }
        });
    }



    private void fetchDataFromFirebase() {
        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("AdminVerificationRequests");
        databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                List<User> userList = new ArrayList<>();

                for (DataSnapshot userSnapshot : dataSnapshot.getChildren()) {
                    String name = userSnapshot.child("name").getValue(String.class);
                    String uid = userSnapshot.child("uid").getValue(String.class);
                    String citizenshipNumber = userSnapshot.child("citizenshipNumber").getValue(String.class);
                    String imageUrlBack = userSnapshot.child("imageUrlBack").getValue(String.class);
                    String imageUrlFront = userSnapshot.child("imageUrlFront").getValue(String.class);
                    String selectedScale = userSnapshot.child("selectedScale").getValue(String.class);

                    User user = new User(name, uid, citizenshipNumber, imageUrlBack, imageUrlFront, selectedScale);
                    userList.add(user);
                }

                userAdapter.updateData(userList);
                swipeRefreshLayout.setRefreshing(false);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // Handle onCancelled if needed
            }
        });
    }

    @Override
    public void onItemClick(User user) {
        Intent intent = new Intent(this, AdminVerificationRequestsActivity.class);
        intent.putExtra("user", user);
        startActivity(intent);
    }
}