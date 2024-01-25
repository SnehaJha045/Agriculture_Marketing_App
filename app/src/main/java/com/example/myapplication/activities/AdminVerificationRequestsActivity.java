package com.example.myapplication.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.myapplication.ProfileFragment;
import com.example.myapplication.R;
import com.example.myapplication.activities.models.User;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

public class AdminVerificationRequestsActivity extends AppCompatActivity {

   ImageView imageViewNationalCardFront;
     ImageView imageViewNationalCardBack;
     EditText editTextNationalCard;
     RadioGroup radioGroupScale;
     RadioButton radioSmallScale;
     RadioButton radioLargeScale;
     Button btnReject,btnVerify;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_verification_requests);

        imageViewNationalCardFront = findViewById(R.id.imageViewNationalCardFront);
        imageViewNationalCardBack = findViewById(R.id.imageViewNationalCardBack);
        editTextNationalCard = findViewById(R.id.editTextNationalCard);
        radioGroupScale = findViewById(R.id.radioGroupScale);
        radioSmallScale = findViewById(R.id.radioSmallScale);
        radioLargeScale = findViewById(R.id.radioLargeScale);
        btnReject = findViewById(R.id.btnReject);
        btnVerify = findViewById(R.id.btnVerify);


        Intent intent = getIntent();
        if (intent != null) {
            User user = (User) intent.getSerializableExtra("user");

            if (user != null) {
                // Populate UI elements with user data
                Glide.with(this).load(user.getImageUrlFront()).into(imageViewNationalCardFront);
                Glide.with(this).load(user.getImageUrlBack()).into(imageViewNationalCardBack);
                editTextNationalCard.setText(user.getCitizenshipNumber());

                if ("सानो मात्रा ( 3000 सम्ममा मात्र प्रतिमासिक आम्दान )".equals(user.getSelectedScale())) {
                    radioSmallScale.setChecked(true);
                } else if ("ठुलो मात्रा".equals(user.getSelectedScale())) {
                    radioLargeScale.setChecked(true);
                }
            }
        }

        btnReject.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                deleteUser();
            }
        });
        btnVerify.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Get the UID of the user
                String uid = getIntent().getStringExtra("uid");

                // Update the profile type to "farmer" in the users node
                DatabaseReference usersReference = FirebaseDatabase.getInstance().getReference("users");
                Query userQuery = usersReference.orderByChild("uid").equalTo(uid);

                userQuery.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                        for (DataSnapshot userSnapshot : dataSnapshot.getChildren()) {
                            // Update the profileType to "farmer"
                            userSnapshot.getRef().child("profileType").setValue("Farmer");
                        }

                        finish();
                        deleteUser();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError databaseError) {
                        // Handle the error if needed
                    }
                });
            }
        });
    }

    private void deleteUser() {
        Intent intent = getIntent();
        if (intent != null) {
            User user = (User) intent.getSerializableExtra("user");

            if (user != null) {
                DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("AdminVerificationRequests");

                Query query = databaseReference.orderByChild("name").equalTo(user.getName());

                query.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                        for (DataSnapshot userSnapshot : dataSnapshot.getChildren()) {
                            userSnapshot.getRef().removeValue();
                        }
                        finish();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError databaseError) {
                        // Handle the error if needed
                    }
                });
            }
        }
    }
}