package com.example.myapplication;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.bumptech.glide.Glide;
import com.example.myapplication.activities.models.ImagePreviewDialogFragment;
import com.example.myapplication.activities.models.UserModel;
import com.example.myapplication.activities.models.VerificationRequest;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

public class UpgradeSellerFragment extends Fragment {
    RadioGroup radioGroupScale;
    ImageView imageViewNationalCardFront, imageViewNationalCardBack;
    private static final int PICK_IMAGE_REQUEST = 1;
    DatabaseReference databaseReference;
    FirebaseUser currentUser;
    private String onActivityResultImageType;

    public interface FirebaseDataCallback {
        void onDataLoaded(String citizenshipNumber, String selectedScale);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_upgrade_seller, container, false);
        Button submitButton = view.findViewById(R.id.btnSubmit);

        imageViewNationalCardFront = view.findViewById(R.id.imageViewNationalCardFront);
        imageViewNationalCardBack = view.findViewById(R.id.imageViewNationalCardBack);
        databaseReference = FirebaseDatabase.getInstance().getReference();
        currentUser = FirebaseAuth.getInstance().getCurrentUser();

        EditText editTextNationalCard = view.findViewById(R.id.editTextNationalCard);

        radioGroupScale = view.findViewById(R.id.radioGroupScale);
        imageViewNationalCardFront.setOnClickListener(v -> openGallery("Front"));
        imageViewNationalCardBack.setOnClickListener(v -> openGallery("Back"));

        submitButton.setOnClickListener(v -> {
            String citizenshipNumber = editTextNationalCard.getText().toString();
            String selectedScale = getSelectedScale(radioGroupScale);

            saveUserDataToDatabase(citizenshipNumber, selectedScale);
            loadFormSubmittedFragment();
        });

        if (currentUser != null) {
            FirebaseDataCallback callback = (citizenshipNumber, selectedScale) -> {
                editTextNationalCard.setText(citizenshipNumber);
                setRadioButtonByValue(selectedScale);
            };

            loadFirebaseData(callback);
            loadFirebaseImage("Front_CitizenshipCard", imageViewNationalCardFront);
            loadFirebaseImage("Back_CitizenshipCard", imageViewNationalCardBack);
        }

        return view;
    }


    private void loadFirebaseData(FirebaseDataCallback callback) {
        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference()
                .child("users")
                .child(currentUser.getUid())
                .child("RequestToUpgrade");

        databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (isAdded()) {
                    Log.d("FirebaseData", "onDataChange called");

                    // Fetching data
                    String citizenshipNumber = dataSnapshot.child("CitizenshipNumber").getValue(String.class);
                    String selectedScale = dataSnapshot.child("SelectedScale").getValue(String.class);

                    // Log the fetched data
                    Log.d("FirebaseData", "CitizenshipNumber: " + citizenshipNumber);
                    Log.d("FirebaseData", "SelectedScale: " + selectedScale);

                    // Call the callback to pass the data
                    callback.onDataLoaded(citizenshipNumber, selectedScale);
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("FirebaseData", "Error: " + error.getMessage());
            }
        });
    }

    private void loadFirebaseImage(String imageNode, ImageView imageView) {
        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference()
                .child("users")
                .child(currentUser.getUid())
                .child("RequestToUpgrade")
                .child(imageNode);

        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (isAdded()) {
                    Log.d("FirebaseData", "onDataChange called for " + imageNode);
                    String imageUrl = dataSnapshot.getValue(String.class);
                    if (imageUrl != null && !imageUrl.isEmpty()) {
                        Glide.with(requireContext()).load(imageUrl).into(imageView);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("FirebaseData", "Error: " + error.getMessage());
            }
        });
    }
    private void setRadioButtonByValue(String selectedScale) {
        for (int i = 0; i < radioGroupScale.getChildCount(); i++) {
            RadioButton radioButton = (RadioButton) radioGroupScale.getChildAt(i);
            if (radioButton.getText().toString().equals(selectedScale)) {
                radioButton.setChecked(true);
                break;
            }
        }
    }
    private void openGallery(String imageType) {
        Intent galleryIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(galleryIntent, PICK_IMAGE_REQUEST);
        onActivityResultImageType = imageType;
    }
    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        getActivity();
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK && data != null) {
            Uri selectedImageUri = data.getData();

            if (onActivityResultImageType != null) {
                showImagePreview(selectedImageUri);
                uploadImageToFirebase(selectedImageUri, onActivityResultImageType);
            }

            onActivityResultImageType = null;
        }
    }
    private void showImagePreview(Uri imageUri) {
        Bundle args = new Bundle();
        args.putParcelable("imageUri", imageUri);

        ImagePreviewDialogFragment previewDialogFragment = new ImagePreviewDialogFragment();
        previewDialogFragment.setArguments(args);
        previewDialogFragment.show(getChildFragmentManager(), "imagePreview");
    }
    private void saveImageUrlToDatabase(String imageUrl, String imageType) {
        if (currentUser != null) {
            String requestNode = "RequestToUpgrade";
            String imageNode = imageType.equals("Front") ? "Front_CitizenshipCard" : "Back_CitizenshipCard";

            databaseReference.child("users").child(currentUser.getUid()).child(requestNode).child(imageNode).setValue(imageUrl);
        }
    }

    private void uploadImageToFirebase(Uri imageUri, String imageType) {
        if (currentUser != null) {
            String imageNode = imageType.equals("Front") ? "Front_CitizenshipCard" : "Back_CitizenshipCard";

            StorageReference storageRef = FirebaseStorage.getInstance().getReference().child(imageNode)
                    .child(currentUser.getUid() + ".jpg");
            storageRef.putFile(imageUri)
                    .addOnSuccessListener(taskSnapshot -> storageRef.getDownloadUrl().addOnSuccessListener(uri -> saveImageUrlToDatabase(uri.toString(), imageType)))
                    .addOnFailureListener(e -> {
                        Log.e("ImageUpload", "Upload failed: " + e.getMessage());
                        Toast.makeText(getActivity(), "Image upload failed", Toast.LENGTH_SHORT).show();
                    });
        }
    }
    private String getSelectedScale(RadioGroup radioGroup) {
        int selectedRadioButtonId = radioGroup.getCheckedRadioButtonId();

        if (selectedRadioButtonId != -1) {
            RadioButton selectedRadioButton = radioGroup.findViewById(selectedRadioButtonId);
            return selectedRadioButton.getText().toString();
        }

        return "";
    }
    private void saveUserDataToDatabase(String citizenshipNumber, String selectedScale) {
        if (currentUser != null) {
            String requestNode = "AdminVerificationRequests";

            // Fetch user data
            DatabaseReference userRef = databaseReference.child("users").child(currentUser.getUid());
            userRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    if (dataSnapshot.exists()) {
                        UserModel user = dataSnapshot.getValue(UserModel.class);

                        if (user != null) {
                            String name = user.getName();
                            String uid = currentUser.getUid();
                            String imageUrlFront = dataSnapshot.child("RequestToUpgrade").child("Front_CitizenshipCard").getValue(String.class);
                            String imageUrlBack = dataSnapshot.child("RequestToUpgrade").child("Back_CitizenshipCard").getValue(String.class);
                            VerificationRequest verificationRequest = new VerificationRequest(
                                    name,
                                    uid,
                                    citizenshipNumber,
                                    selectedScale,
                                    imageUrlFront,
                                    imageUrlBack);
                            databaseReference.child(requestNode).child(user.getName()).setValue(verificationRequest);
                            // Save citizenshipNumber and selectedScale under RequestToUpgrade
                            DatabaseReference requestToUpgradeRef = userRef.child("RequestToUpgrade");
                            requestToUpgradeRef.child("CitizenshipNumber").setValue(citizenshipNumber);
                            requestToUpgradeRef.child("SelectedScale").setValue(selectedScale);
                        }
                    }
                }
                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Log.e("FirebaseData", "Error: " + error.getMessage());
                }
            });
        }
    }
    private void loadFormSubmittedFragment() {
        FormSumittedFragment formSubmittedFragment = new FormSumittedFragment();
        FragmentManager fragmentManager = requireActivity().getSupportFragmentManager();
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        transaction.replace(R.id.fragment_container, formSubmittedFragment);

        fragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
        transaction.commit();
    }

}