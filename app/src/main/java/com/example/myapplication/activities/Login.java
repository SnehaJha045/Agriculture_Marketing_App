package com.example.myapplication.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.ContextThemeWrapper;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;
import com.example.myapplication.activities.models.NetworkUtils;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;


public class Login extends AppCompatActivity {
    Button Log_In;
    EditText Email, Password;
    TextView Register, ForgotPassword;
    FirebaseAuth auth;
    ProgressBar progressBar;
    ImageView ShowHidePwd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        Register = findViewById(R.id.Register_);
        Email = findViewById(R.id.Email);
        Password = findViewById(R.id.Password);
        ForgotPassword = findViewById(R.id.forgotPassword);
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
        Log_In = findViewById(R.id.LogIn);

        auth = FirebaseAuth.getInstance();

        progressBar = findViewById(R.id.progressBar2);
        progressBar.setVisibility(View.GONE);
        ForgotPassword.setOnClickListener(view -> showForgotPasswordDialog());

    }

    public void Registration(View view) {
        startActivity(new Intent(Login.this, Registration.class));
    }

    public void loginUser(View view) {
        progressBar.setVisibility(View.VISIBLE);
        String userEmail = Email.getText().toString();
        String userPassword = Password.getText().toString();
        if (!NetworkUtils.isNetworkAvailable(this)) {
            Toast.makeText(this, "No internet connection. Please check your network settings.", Toast.LENGTH_SHORT).show();
            return;

        }
        if (TextUtils.isEmpty(userEmail)) {
            Toast.makeText(this, "Email is Empty!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(userPassword)) {
            Toast.makeText(this, "Password is Empty!", Toast.LENGTH_SHORT).show();
            return;
        }
        //Login User
        auth.signInWithEmailAndPassword(userEmail, userPassword)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        // Check if the user's email is verified
                        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
                        if (user != null && user.isEmailVerified()) {
                            if (userEmail.equals("sashijha045@gmail.com") && userPassword.equals("admin123")) {
                                progressBar.setVisibility(View.GONE);
                                Toast.makeText(Login.this, "Admin Login Successfully", Toast.LENGTH_SHORT).show();


                                Intent intent = new Intent(Login.this, AdminPanelActivity.class);
                                startActivity(intent);
                                finish();
                            } else {
                                progressBar.setVisibility(View.GONE);
                                Toast.makeText(Login.this, "Login Successfully", Toast.LENGTH_SHORT).show();

                                Intent intent = new Intent(Login.this, Homepage.class);
                                startActivity(intent);
                                finish();
                            }
                        } else {
                            progressBar.setVisibility(View.GONE);
                            Toast.makeText(Login.this, "Email not verified. Please check your email and verify your account.", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        progressBar.setVisibility(View.GONE);
                        //Toast.makeText(Login.this, "Email or password is incorrect ", Toast.LENGTH_SHORT).show();
                        Toast.makeText(Login.this, "Error: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void showForgotPasswordDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(new ContextThemeWrapper(this, R.style.AlertDialogTheme));
        builder.setTitle("Forgot Password");

        // Set up the input
        final EditText input = new EditText(new ContextThemeWrapper(this, R.style.AlertDialogTheme));
        input.setInputType(InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        input.setHint("Enter your email"); // Set the hint for the email input
        builder.setView(input);

        // Set up the buttons
        builder.setPositiveButton("Reset Password", (dialog, which) -> {
            String email = input.getText().toString();
            if (!TextUtils.isEmpty(email)) {
                resetPassword(email);
            } else {
                Toast.makeText(Login.this, "Please enter your email", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());

        AlertDialog alertDialog = builder.create();
        alertDialog.show();
    }

    private void resetPassword(String email) {
        FirebaseAuth.getInstance().sendPasswordResetEmail(email)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(Login.this, "Password reset email sent. Check your email.", Toast.LENGTH_SHORT).show();
                    } else {
                        // Check for specific errors
                        if (task.getException() != null) {
                            Toast.makeText(Login.this, "Failed to send reset email: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(Login.this, "Failed to send reset email. Check your email address.", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }
}