package com.example.myapplication.activities;

import android.os.Bundle;
import android.telephony.SmsManager;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.Random;

public class Otpverification extends AppCompatActivity {

    EditText inputotp1,inputotp2,inputotp3,inputotp4,inputotp5,inputotp6;
    private String phoneNumber;
    private FirebaseUser currentUser;
    private DatabaseReference databaseReference;
    String message = "is your verification code ";


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_otpverification);
        databaseReference = FirebaseDatabase.getInstance().getReference();
        currentUser = FirebaseAuth.getInstance().getCurrentUser();

        inputotp1 = findViewById(R.id.inputotp1);
        inputotp2 = findViewById(R.id.inputotp2);
        inputotp3 = findViewById(R.id.inputotp3);
        inputotp4 = findViewById(R.id.inputotp4);
        inputotp5 = findViewById(R.id.inputotp5);
        inputotp6 = findViewById(R.id.inputotp6);

        Button buttonSubmit = findViewById(R.id.Submit);
        TextView textViewResendOtp = findViewById(R.id.Resendotpagain);
        TextView textphonenumber = findViewById(R.id.textphonenumber);

        // Retrieve the phone number from the Intent
        phoneNumber = getIntent().getStringExtra("phoneNumber");
        String phoneNumberText = getString(R.string.phone_number_placeholder, phoneNumber);
        textphonenumber.setText(phoneNumberText);


        buttonSubmit.setOnClickListener(v -> verifyOtp());
        textViewResendOtp.setOnClickListener(v -> resendOtp());
        numberotpmove();
    }

    private void numberotpmove() {
        inputotp1.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int i, int i1, int i2) {
            }

            @Override
            public void onTextChanged(CharSequence s, int i, int i1, int i2) {
                if(!s.toString().trim().isEmpty()){
                    inputotp2.requestFocus();
                }

            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });
        inputotp2.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int i, int i1, int i2) {
            }

            @Override
            public void onTextChanged(CharSequence s, int i, int i1, int i2) {
                if(!s.toString().trim().isEmpty()){
                    inputotp3.requestFocus();
                }

            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });
        inputotp3.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int i, int i1, int i2) {
            }

            @Override
            public void onTextChanged(CharSequence s, int i, int i1, int i2) {
                if(!s.toString().trim().isEmpty()){
                    inputotp4.requestFocus();
                }

            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });
        inputotp4.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int i, int i1, int i2) {
            }

            @Override
            public void onTextChanged(CharSequence s, int i, int i1, int i2) {
                if(!s.toString().trim().isEmpty()){
                    inputotp5.requestFocus();
                }

            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });
        inputotp5.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int i, int i1, int i2) {
            }

            @Override
            public void onTextChanged(CharSequence s, int i, int i1, int i2) {
                if(!s.toString().trim().isEmpty()){
                    inputotp6.requestFocus();
                }

            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });
    }

    private void verifyOtp() {
        StringBuilder enteredOtp = new StringBuilder();
        enteredOtp.append(inputotp1.getText().toString().trim());
        enteredOtp.append(inputotp2.getText().toString().trim());
        enteredOtp.append(inputotp3.getText().toString().trim());
        enteredOtp.append(inputotp4.getText().toString().trim());
        enteredOtp.append(inputotp5.getText().toString().trim());
        enteredOtp.append(inputotp6.getText().toString().trim());

        // Retrieve the generated OTP from the Intent
        String generatedOtp = getIntent().getStringExtra("generatedOTP");

        if (enteredOtp.length() == 6 && enteredOtp.toString().equals(generatedOtp)) {
            // The entered OTP matches the generated OTP
            Toast.makeText(this, "OTP Verification successful", Toast.LENGTH_SHORT).show();
            saveToFirebase();
            finish();
        } else {
            Toast.makeText(this, "Incorrect OTP. Please try again.", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveToFirebase() {
        databaseReference.child("users").child(currentUser.getUid()).child("phoneNumber").setValue(phoneNumber);
    }

    private void resendOtp() {
        // Generate a new OTP
        Random random = new Random();
        int otpValue = 100000 + random.nextInt(900000);
        String newOtp = String.valueOf(otpValue);

        // Update the generated OTP in the Intent
        getIntent().putExtra("generatedOTP", newOtp);

        // Resend the new OTP via SMS
        SmsManager smsManager = SmsManager.getDefault();
        ArrayList<String> parts = smsManager.divideMessage(newOtp + " " + message);
        String phoneNumber = getIntent().getStringExtra("phoneNumber");
        smsManager.sendMultipartTextMessage(phoneNumber, null, parts, null, null);

        // Notify the user that OTP has been resent
        Toast.makeText(this, "Resending OTP...", Toast.LENGTH_SHORT).show();
    }
}