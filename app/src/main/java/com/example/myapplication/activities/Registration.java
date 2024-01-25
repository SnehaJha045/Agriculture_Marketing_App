package com.example.myapplication.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import com.google.firebase.database.DatabaseReference;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;
import com.example.myapplication.activities.models.UserModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.Objects;

public class Registration extends AppCompatActivity {
    Button Register;
    EditText Name, Email, Password;
    TextView log_in;
    FirebaseAuth auth;
    FirebaseDatabase database;
    ProgressBar progressBar;
    StorageReference storage;
    ImageView ShowHidePwd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registration);

        Register = findViewById(R.id.Register);
        Name = findViewById(R.id.Name);
        Email = findViewById(R.id.Email);
        Password = findViewById(R.id.Password);
        auth = FirebaseAuth.getInstance();

        ShowHidePwd = findViewById(R.id.show_hide_pwd);
        ShowHidePwd.setImageResource(R.drawable.eyeclose);
        ShowHidePwd.setOnClickListener(view -> {
            int selectionStart = Password.getSelectionStart();
            int selectionEnd = Password.getSelectionEnd();

            if (Password.getTransformationMethod().equals(HideReturnsTransformationMethod.getInstance())) {
                //If password is visible then hide it
                Password.setTransformationMethod(PasswordTransformationMethod.getInstance());
                //change Icon
                ShowHidePwd.setImageResource(R.drawable.eyeclose);
            } else {
                Password.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                ShowHidePwd.setImageResource(R.drawable.eyeopen);
            }
            // Restore cursor position
            Password.setSelection(selectionStart, selectionEnd);
        });


        log_in = findViewById(R.id.login_btn);
        auth = FirebaseAuth.getInstance();
        database = FirebaseDatabase.getInstance();
        storage = FirebaseStorage.getInstance().getReference();
        progressBar = findViewById(R.id.progressBar);
        progressBar.setVisibility(View.GONE);


    }

    public void Login(View view) {
        startActivity(new Intent(Registration.this, Login.class));
    }

    public void Register(View view) {
        createUser();
        progressBar.setVisibility(View.VISIBLE);
    }

    private void createUser() {
        String userName = Name.getText().toString();
        String userEmail = Email.getText().toString();
        String userPassword = Password.getText().toString();
        if (TextUtils.isEmpty(userName)) {
            Toast.makeText(this, "Name is Empty!", Toast.LENGTH_SHORT).show();
            return;
        }
        if (TextUtils.isEmpty(userEmail)) {
            Toast.makeText(this, "Phonenumber is Empty!", Toast.LENGTH_SHORT).show();
            return;
        }
        if (TextUtils.isEmpty(userPassword)) {
            Toast.makeText(this, "Password is Empty!", Toast.LENGTH_SHORT).show();
            return;
        }

        //Create User
        auth.createUserWithEmailAndPassword(userEmail, userPassword)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
                        if (user != null) {
                            // Attempt to send email verification
                            user.sendEmailVerification()
                                    .addOnCompleteListener(emailTask -> {
                                        if (emailTask.isSuccessful()) {
                                            // Email verification successful
                                            UserModel userModel = new UserModel(userName, userEmail);
                                            //userModel.setProfileType("user");
                                            String uid = user.getUid();
                                            DatabaseReference userRef = database.getReference().child("users").child(uid);
                                            userRef.setValue(userModel);

                                            progressBar.setVisibility(View.GONE);
                                            Toast.makeText(Registration.this, "Registration successful! Please verify your email.", Toast.LENGTH_SHORT).show();

                                            // Update the user's profile with the new display name
                                            UserProfileChangeRequest profileUpdates = new UserProfileChangeRequest.Builder()
                                                    .setDisplayName(userName)
                                                    .build();

                                            user.updateProfile(profileUpdates)
                                                    .addOnCompleteListener(profileTask -> {
                                                        if (profileTask.isSuccessful()) {
                                                            // Profile updated successfully
                                                            Intent intent = new Intent(Registration.this, Login.class);
                                                            startActivity(intent);
                                                            finish();
                                                        } else {
                                                            Toast.makeText(Registration.this, "Failed to update user profile.", Toast.LENGTH_SHORT).show();
                                                        }
                                                    });
                                        } else {
                                            user.delete();
                                            progressBar.setVisibility(View.GONE);
                                            Toast.makeText(Registration.this, "Failed to send email verification. Please enter a valid email address.", Toast.LENGTH_SHORT).show();
                                        }
                                    });
                        } else {
                            Toast.makeText(Registration.this, "User is null.", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(Registration.this, "Error: " + Objects.requireNonNull(task.getException()).getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}