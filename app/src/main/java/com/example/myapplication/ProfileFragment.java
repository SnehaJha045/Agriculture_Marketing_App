package com.example.myapplication;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.telephony.SmsManager;
import android.text.InputFilter;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.example.myapplication.activities.MainActivity;
import com.example.myapplication.activities.Otpverification;
import com.example.myapplication.activities.Userlocation;
import com.example.myapplication.activities.models.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.ArrayList;
import java.util.Random;



public class ProfileFragment  extends Fragment {
    private static final int PICK_IMAGE_REQUEST = 1;
    private static final int REQUEST_CODE_USER_LOCATION = 2;
    ImageView UserImage;
    Button chooseImageButton,buttonlogout;
    EditText editTextName;
    EditText editTextEmail;
    EditText editTextPhoneNumber;
    EditText editTextLocation;
    Button buttonEdit, buttonSave;
    DatabaseReference databaseReference;
    FirebaseUser currentUser;
    String location;
    String otp, phone;
    String message = "is your verification code ";
    TextView sendotp,profiletype;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        databaseReference = FirebaseDatabase.getInstance().getReference();
        // Initialize UI components
        editTextName = view.findViewById(R.id.editTextName);
        editTextEmail = view.findViewById(R.id.editTextEmail);
        editTextPhoneNumber = view.findViewById(R.id.editTextPhoneNumber);
        buttonEdit = view.findViewById(R.id.buttonEdit);
        buttonSave = view.findViewById(R.id.buttonSave);
        UserImage = view.findViewById(R.id.UserImage);
        chooseImageButton = view.findViewById(R.id.chooseImageButton);
        editTextLocation = view.findViewById(R.id.editTextLocation);
        sendotp = view.findViewById(R.id.sendotp);
        buttonlogout=view.findViewById(R.id.buttonlogout);
        profiletype=view.findViewById(R.id.profiletype);

        // Set the maximum length for the phone number
        InputFilter[] filters = new InputFilter[1];
        filters[0] = new InputFilter.LengthFilter(10);
        editTextPhoneNumber.setFilters(filters);

        sendotp.setOnClickListener(view1 -> {
            phone = editTextPhoneNumber.getText().toString();
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED) {
                sendOTP();
            } else {
                requestPermissions(new String[]{Manifest.permission.SEND_SMS}, 100);
            }
        });

        // Load and display user data
        currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            editTextEmail.setText(currentUser.getEmail());
            editTextName.setText(currentUser.getDisplayName());
        }
        // Fetch the profileType from the Realtime Database
        DatabaseReference profileTypeRef = FirebaseDatabase.getInstance().getReference()
                .child("users")
                .child(currentUser.getUid())
                .child("profileType");
        profileTypeRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    String profileType = dataSnapshot.getValue(String.class);
                    if (profileType != null) {
                        profiletype.setText(profileType);
                    } else {
                        Log.e("FirebaseData", "Profile type is null");
                    }
                } else {
                    Log.e("FirebaseData", "DataSnapshot does not exist");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("FirebaseData", "Error: " + error.getMessage());
            }
        });

        chooseImageButton.setOnClickListener(v -> openGallery());
        buttonEdit.setOnClickListener(v -> setEditMode(true));  // Switch to edit mode
        buttonSave.setVisibility(View.GONE);
        buttonSave.setOnClickListener(v -> {
            String updatedLocation = editTextLocation.getText().toString().trim();
            saveLocationToDatabase(updatedLocation);
            saveChanges();
            setEditMode(false);
        });
        editTextLocation.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                startNewActivity();
            }
        });
        // Retrieve location data from the intent
        location = requireActivity().getIntent().getStringExtra("location");
        if (location != null) {
            editTextLocation.setText(location);
            //setEditMode(true);
        }
        buttonlogout.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        return view;
    }

    /**
     * @param requestCode  The request code passed in {@link #requestPermissions(String[], int)}.
     * @param permissions  The requested permissions. Never null.
     * @param grantResults The grant results for the corresponding permissions
     *                     which is either {@link android.content.pm.PackageManager#PERMISSION_GRANTED}
     *                     or {@link android.content.pm.PackageManager#PERMISSION_DENIED}. Never null.
     */
    @SuppressLint("MissingSuperCall")
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        if (requestCode == 100) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                sendOTP();
            } else {
                Toast.makeText(getContext(), "Permission Denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        loadAdditionalData();
        editTextLocation.setOnClickListener(v -> startNewActivity());
    }
    @Override
    public void onPause() {
        super.onPause();
        saveChanges();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadAdditionalData();
    }

    private void loadAdditionalData() {
        // Load name from Firebase
        DatabaseReference nameRef = FirebaseDatabase.getInstance().getReference()
                .child("users")
                .child(currentUser.getUid())
                .child("name");
        nameRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists() && dataSnapshot.getValue() != null) {
                    String name = dataSnapshot.getValue(String.class);
                    if (name != null) {
                        editTextName.setText(name); // Set the text of editTextName
                        // ... (other code)
                    } else {
                        Log.e("FirebaseData", "Name is null");
                    }
                } else {
                    Log.e("FirebaseData", "DataSnapshot does not exist or value is null");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("FirebaseData", "Error: " + error.getMessage());
            }
        });


        // Load phone number from Firebase
        DatabaseReference phoneNumberRef = FirebaseDatabase.getInstance().getReference()
                .child("users")
                .child(currentUser.getUid())
                .child("phoneNumber");
        phoneNumberRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists() && dataSnapshot.getValue() != null) {
                    String phoneNumber = dataSnapshot.getValue(String.class);
                    if (phoneNumber != null) {
                        editTextPhoneNumber.setText(phoneNumber);

                        // Set filters based on the length of phoneNumber
                        InputFilter[] filters = new InputFilter[1];
                        filters[0] = new InputFilter.LengthFilter(phoneNumber.length());
                        editTextPhoneNumber.setFilters(filters);
                    } else {
                        Log.e("FirebaseData", "Phone number is null");
                    }
                } else {
                    Log.e("FirebaseData", "DataSnapshot does not exist or value is null");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("FirebaseData", "Error: " + error.getMessage());
            }
        });
        // Fetch the image URL from the Realtime Database
        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference()
                .child("users")
                .child(currentUser.getUid())
                .child("profileImageUrl");
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (isAdded()) {
                    String imageUrl = dataSnapshot.getValue(String.class);
                    if (imageUrl != null && !imageUrl.isEmpty()) {
                        // Load and display the image using your preferred image loading library or method
                        Glide.with(requireContext()).load(imageUrl).into(UserImage);
                    } else {
                        // No image URL available, show a default image
                        UserImage.setImageResource(R.drawable.baseline_person_pin_24);
                    }
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("FirebaseData", "Error: " + error.getMessage());
            }
        });  // Fetch the location from the Realtime Database
        DatabaseReference locationRef = FirebaseDatabase.getInstance().getReference()
                .child("users")
                .child(currentUser.getUid())
                .child("location");
        locationRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (getActivity() != null && isAdded()) {
                    String locationFromIntent = getActivity().getIntent().getStringExtra("location");
                    if (locationFromIntent != null) {
                        editTextLocation.setText(locationFromIntent);
                        setEditMode(true);
                    } else {
                        String location = dataSnapshot.getValue(String.class);
                        if (location != null) {
                            editTextLocation.setText(location);
                            setEditMode(false);
                        } else {
                            editTextLocation.setText(getString(R.string.location_not_available));
                        }
                    }
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("FirebaseData", "Error: " + error.getMessage());
            }
        });
    }
    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
    }
    @Override
    public void onDetach() {
        super.onDetach();
    }
    private void openGallery() {
        Intent galleryIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(galleryIntent, PICK_IMAGE_REQUEST);
    }
    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        getActivity();
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK && data != null) {
            Uri selectedImageUri = data.getData();
            ImageView profileImageView = requireView().findViewById(R.id.UserImage);
            profileImageView.setImageURI(selectedImageUri);
            uploadImageToFirebase(selectedImageUri);
        }
        if (requestCode == REQUEST_CODE_USER_LOCATION && resultCode == Activity.RESULT_OK) {
            String selectedLocation = data.getStringExtra("selected_location");
            if (selectedLocation != null) {
                editTextLocation.setText(selectedLocation);
                //setEditMode(true);
            }
        }
    }
    private void uploadImageToFirebase(Uri imageUri) {
        if (currentUser != null) {
            // Create a reference to the Firebase Storage location where you want to store the image
            StorageReference storageRef = FirebaseStorage.getInstance().getReference().child("profile_images")
                    .child(currentUser.getUid() + ".jpg");

            // Upload the image to Firebase Storage
            storageRef.putFile(imageUri)
                    .addOnSuccessListener(taskSnapshot -> {
                        // Image uploaded successfully, now get the download URL
                        ( storageRef).getDownloadUrl().addOnSuccessListener(uri -> {
                            // Save the download URL in the Realtime Database
                            saveImageUrlToDatabase(uri.toString());
                        });
                    })
                    .addOnFailureListener(e -> {
                        // Handle unsuccessful uploads
                        Log.e("ImageUpload", "Upload failed: " + e.getMessage());
                        Toast.makeText(getActivity(), "Image upload failed", Toast.LENGTH_SHORT).show();
                    });
        }
    }
    private void setEditMode(boolean editMode) {
        if (editMode) {
            buttonSave.setVisibility(View.VISIBLE);
            buttonEdit.setVisibility(View.GONE);
            editTextName.setEnabled(true);
            editTextEmail.setEnabled(false);
            editTextPhoneNumber.setEnabled(true);
            editTextLocation.setEnabled(true);
            sendotp.setVisibility(View.VISIBLE);

        } else {
            buttonSave.setVisibility(View.GONE);
            buttonEdit.setVisibility(View.VISIBLE);
            sendotp.setVisibility(View.GONE);
            editTextName.setEnabled(false);
            editTextEmail.setEnabled(false);
            editTextPhoneNumber.setEnabled(false);
            editTextLocation.setEnabled(false);
        }
    }
    private void saveChanges() {
        String updatedName = editTextName.getText().toString().trim();
        //String updatedEmail = editTextEmail.getText().toString().trim();
        String updatedLocation=editTextLocation.getText().toString().trim();
        saveNameToDatabase(updatedName);
        // saveEmailToDatabase(updatedEmail);
        saveLocationToDatabase(updatedLocation);
    }
    private void saveLocationToDatabase(String location) {
        databaseReference.child("users").child(currentUser.getUid()).child("location").setValue(location);
    }
    private void saveNameToDatabase(String name) {
        databaseReference.child("users").child(currentUser.getUid()).child("name").setValue(name);
    }

    // private void saveEmailToDatabase(String email) {
    //   databaseReference.child("users").child(currentUser.getUid()).child("email").setValue(email);}
    private void saveImageUrlToDatabase(String imageUrl) {
        if (currentUser != null) {
            databaseReference.child("users").child(currentUser.getUid()).child("profileImageUrl").setValue(imageUrl);
        }
    }

    private void startNewActivity() {
        Intent intent = new Intent(getActivity(), Userlocation.class);
        startActivityForResult(intent, REQUEST_CODE_USER_LOCATION);
    }
    private void sendOTP() {
        Random random = new Random();
        int otpValue = 100000 + random.nextInt(900000);
        otp = String.valueOf(otpValue);

        phone = editTextPhoneNumber.getText().toString();

        SmsManager smsManager=SmsManager.getDefault();
        ArrayList<String> parts = smsManager.divideMessage(otp + " " + message);
        String phonenumber=phone;
        smsManager.sendMultipartTextMessage(phonenumber,null,parts,null,null);

        Intent intent = new Intent(requireContext(), Otpverification.class);
        intent.putExtra("phoneNumber", phone);
        intent.putExtra("generatedOTP", otp); // Pass the generated OTP
        startActivity(intent);
        sendotp.setVisibility(View.GONE);

    }
}