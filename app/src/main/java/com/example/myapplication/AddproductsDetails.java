package com.example.myapplication;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Paint;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationManager;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Date;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.Query;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.activities.models.Category;
import com.example.myapplication.activities.models.CustomArrayAdapter;
import com.example.myapplication.activities.models.ProductManager;
import com.example.myapplication.activities.models.SaleItem;
import com.google.android.gms.location.LocationCallback;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.io.ByteArrayOutputStream;
import android.net.Uri;
import com.google.firebase.database.ServerValue;
import java.util.Date;



public class AddproductsDetails extends Fragment {
    private Spinner categorySpinner;
    private final static int REQUEST_CODE = 100;
    private static final int REQUEST_IMAGE_CAPTURE = 1;
    private String productId;
    private TextView FarmerName,FarmerPhoneNumber;

    private ImageView imageViewProduct;
    private EditText editTextPrice, editTextQuantity, editTextDescription, editTextLocation;
    private Button btnCapturePhoto, btnUpload;
    private LocationManager locationManager;
    private LocationCallback locationCallback;
    private CustomArrayAdapter categoryAdapter;
    private DatabaseReference categoriesRef;
    private DatabaseReference productsReference;
    private List<Category> categoryList;
    private AutoCompleteTextView autoCompleteProductName;
    private ArrayAdapter<String> productNameAdapter;
    private ProductManager productManager;
    private FirebaseStorage storage;
    private StorageReference storageReference;
    FirebaseUser currentUser;




    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.fragment_addproducts_details, container, false);
        FarmerName=rootView.findViewById(R.id.FarmerName);
        FarmerPhoneNumber=rootView.findViewById(R.id.FarmerPhoneNumber);

        imageViewProduct = rootView.findViewById(R.id.imageViewProduct);
        editTextPrice = rootView.findViewById(R.id.editTextPrice);
        editTextQuantity = rootView.findViewById(R.id.editTextQuantity);
        editTextDescription = rootView.findViewById(R.id.editTextDescription);
        editTextLocation = rootView.findViewById(R.id.editTextLocation);
        btnCapturePhoto = rootView.findViewById(R.id.btnCapturePhoto);
        btnUpload = rootView.findViewById(R.id.btnUpload);
        locationManager = (LocationManager) requireActivity().getSystemService(requireActivity().LOCATION_SERVICE);
        categorySpinner = rootView.findViewById(R.id.categorySpinner);

        categoriesRef = FirebaseDatabase.getInstance().getReference().child("categories");
        productsReference = FirebaseDatabase.getInstance().getReference().child("products");
        categoryList = new ArrayList<>();  // Initialize categoryList before using it
        categoryAdapter = new CustomArrayAdapter(getContext(), R.layout.spinner_dropdown_item, categoryList);

        categorySpinner.setAdapter(categoryAdapter);
        autoCompleteProductName = rootView.findViewById(R.id.autoCompleteProductName);
        productNameAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line);
        autoCompleteProductName.setAdapter(productNameAdapter);
        productManager = new ProductManager(requireContext());
        String unit = "kg";
        editTextPrice.setHint("Price per " + unit);
        storage = FirebaseStorage.getInstance();
        storageReference = storage.getReference();
        currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            FarmerName.setText(currentUser.getDisplayName());
            FarmerName.setPaintFlags(FarmerName.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
            loadFarmerPhonenumber();
            FarmerPhoneNumber.setPaintFlags(FarmerPhoneNumber.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        }





        btnCapturePhoto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dispatchTakePictureIntent();
            }
        });
        editTextLocation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Log.d("MyApp", "btnUpload clicked");
                getLastLocation();
            }
        });
        categorySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parentView, View selectedItemView, int position, long id) {
                Category selectedCategory = (Category) categorySpinner.getSelectedItem();
                if (selectedCategory != null) {
                    loadProductNamesForCategory(selectedCategory);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parentView) {
                // Do nothing here
            }
        });
        editTextPrice.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int start, int before, int count) {
                if (charSequence.length() == 1 && count == 1) {
                    editTextPrice.setText("Rs. " + charSequence);
                    editTextPrice.setSelection(editTextPrice.getText().length());
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {
            }
        });
        editTextQuantity.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int start, int before, int count) {
                if (charSequence.length() == 1 && count == 1) {
                    editTextQuantity.setText(charSequence + "kg");
                    editTextQuantity.setSelection(editTextQuantity.getText().length());
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {
            }
        });

        btnUpload.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Validate the entered product name
                String enteredProductName = autoCompleteProductName.getText().toString().trim();

                // Retrieve the selected category
                Category selectedCategory = (Category) categorySpinner.getSelectedItem();

                // Check if the selected category is not null
                if (selectedCategory == null) {
                    // Handle the case where no category is selected
                    return;
                }

                // Retrieve the category ID
                String categoryId = selectedCategory.getCategoryId();
                if (categoryId == null || categoryId.isEmpty()) {
                    return;
                }

                // Check if the entered product name is not empty
                if (enteredProductName.isEmpty()) {
                    // Handle the case where the product name is empty
                    return;
                }

                // Generate a unique sale ID
                DatabaseReference saleIdReference = categoriesRef.child(categoryId).child("products").child("ItemForSale").push();
                String saleId = saleIdReference.getKey();

                // Retrieve the existing product ID for the entered product name
                DatabaseReference productsReference = categoriesRef.child(categoryId).child("products");
                Query query = productsReference.orderByChild("productName").equalTo(enteredProductName);

                query.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                        for (DataSnapshot productSnapshot : dataSnapshot.getChildren()) {
                            // Get the existing product ID associated with the enteredProductName
                            String productId = productSnapshot.getKey();

                            // Check if productId is not null
                            if (productId != null) {
                                // Capture the image from the ImageView
                                imageViewProduct.setDrawingCacheEnabled(true);
                                imageViewProduct.buildDrawingCache();
                                Bitmap bitmap = imageViewProduct.getDrawingCache();

                                // Convert the image to bytes
                                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                                bitmap.compress(Bitmap.CompressFormat.JPEG, 100, baos);
                                byte[] data = baos.toByteArray();

                                // Define the storage path for the image
                                String imagePath = "product_images/" + categoryId + "/" + productId + ".jpg";
                                StorageReference imageRef = storageReference.child(imagePath);

                                // Upload the image to Firebase Storage
                                UploadTask uploadTask = imageRef.putBytes(data);
                                uploadTask.addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
                                    @Override
                                    public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {
                                        // Image upload successful, get the download URL
                                        Task<Uri> downloadUrlTask = imageRef.getDownloadUrl();
                                        downloadUrlTask.addOnCompleteListener(new OnCompleteListener<Uri>() {
                                            @Override
                                            public void onComplete(@NonNull Task<Uri> task) {
                                                if (task.isSuccessful()) {
                                                    Uri downloadUrl = task.getResult();
                                                    String imageUrl = downloadUrl.toString();

                                                    // Save the product details under the existing productId within the category
                                                    DatabaseReference productReference = productsReference.child(productId).child("ItemForSale").child(saleId);

                                                    // Save the product details with the entered product ID
                                                    String price = editTextPrice.getText().toString();
                                                    String quantity = editTextQuantity.getText().toString();
                                                    String description = editTextDescription.getText().toString();
                                                    String location = editTextLocation.getText().toString();
                                                    String farmerName = currentUser.getDisplayName();
                                                    String farmerPhoneNumber = FarmerPhoneNumber.getText().toString();
                                                    // Get the timestamp
                                                    Object timestampObject = ServerValue.TIMESTAMP;

                                                    Date timestamp;
                                                    if (timestampObject instanceof Long) {
                                                        long timestampLong = (Long) timestampObject;
                                                        timestamp = new Date(timestampLong);
                                                    } else {
                                                        // Handle the case where the timestamp is not a Long
                                                        timestamp = new Date();
                                                    }

                                                    Log.d("TimestampDebug", "Generated timestamp: " + timestamp.toString());



                                                    SaleItem saleItem = new SaleItem(enteredProductName, price, quantity, description, location, imageUrl,farmerName, farmerPhoneNumber);
                                                    saleItem.setFarmerName(farmerName);
                                                    saleItem.setFarmerPhoneNumber(farmerPhoneNumber);
                                                    saleItem.setAddedTime(timestamp);
                                                    productReference.setValue(saleItem);

                                                    clearFields();

                                                    Toast.makeText(requireContext(), "Product details saved successfully", Toast.LENGTH_SHORT).show();
                                                    requireActivity().getSupportFragmentManager().popBackStack();
                                                    return;
                                                } else {
                                                    Toast.makeText(requireContext(), "Failed to get image download URL", Toast.LENGTH_SHORT).show();
                                                }
                                            }
                                        });
                                    }
                                });

                                return; // Exit the loop if product is found
                            }
                        }

                        // Handle the case where no matching product is found
                        Toast.makeText(requireContext(), "Product not found", Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError databaseError) {
                        Toast.makeText(requireContext(), "Failed to fetch product details", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
        loadCategories();


        return rootView;
    }

    private void loadFarmerPhonenumber() {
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
                        FarmerPhoneNumber.setText(phoneNumber);

                        // Set filters based on the length of phoneNumber
                        InputFilter[] filters = new InputFilter[1];
                        filters[0] = new InputFilter.LengthFilter(phoneNumber.length());
                        FarmerPhoneNumber.setFilters(filters);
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
    }

    private void clearFields() {
        autoCompleteProductName.getText().clear();
        editTextPrice.getText().clear();
        editTextQuantity.getText().clear();
        editTextDescription.getText().clear();
        editTextLocation.getText().clear();
        autoCompleteProductName.getText().clear();
        imageViewProduct.setImageDrawable(null);

    }

    private void loadProductNamesForCategory(Category category) {
        String categoryId = category.getCategoryId();

        DatabaseReference productsReference = categoriesRef.child(categoryId).child("products");

        productsReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                List<String> productNames = new ArrayList<>();

                for (DataSnapshot productSnapshot : dataSnapshot.getChildren()) {
                    String productName = productSnapshot.child("productName").getValue(String.class);
                    if (productName != null) {
                        productNames.add(productName);
                    }
                }

                // Update the adapter with the fetched product names
                productNameAdapter.clear();
                productNameAdapter.addAll(productNames);
                productNameAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(requireContext(), "Failed to fetch product names", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadCategories() {
        categoriesRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                categoryList.clear();
                Category category;
                for (DataSnapshot categorySnapshot : dataSnapshot.getChildren()) {
                    category = categorySnapshot.getValue(Category.class);
                    if (category != null) {
                        categoryList.add(category);
                    }
                }
                categoryAdapter.notifyDataSetChanged();

                categoryAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
                categorySpinner.setAdapter(categoryAdapter);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(requireContext(), "Failed to load categories", Toast.LENGTH_SHORT).show();
            }
        });
    }


    private void dispatchTakePictureIntent() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(requireActivity().getPackageManager()) != null) {
            startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE);
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_IMAGE_CAPTURE && resultCode == getActivity().RESULT_OK && data != null) {
            Bundle extras = data.getExtras();
            if (extras != null) {
                // Get the captured image
                Bitmap imageBitmap = (Bitmap) extras.get("data");
                // Display the image in the ImageView
                imageViewProduct.setImageBitmap(imageBitmap);
            }
        }
    }

    private void getLastLocation() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            LocationManager locationManager = (LocationManager) requireContext().getSystemService(Context.LOCATION_SERVICE);
            if (locationManager != null) {
                Location lastKnownLocation = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
                if (lastKnownLocation != null) {
                    Geocoder geocoder = new Geocoder(requireContext(), Locale.getDefault());
                    try {
                        List<Address> addresses = geocoder.getFromLocation(lastKnownLocation.getLatitude(), lastKnownLocation.getLongitude(), 1);
                        editTextLocation.setText("Latitude: " + addresses.get(0).getLatitude() +
                                "\nLongitude: " + addresses.get(0).getLongitude() +
                                "\nAddress: " + addresses.get(0).getAddressLine(0));
                    } catch (IOException e) {
                        Log.e("MyApp", "Geocoder exception", e);
                        throw new RuntimeException(e);
                    }
                } else {
                    Log.e("MyApp", "Last known location is null");
                }
            } else {
                Log.e("MyApp", "LocationManager is null");
            }
        } else {
            askPermission();
        }
    }

    private void askPermission() {
        ActivityCompat.requestPermissions(requireActivity(), new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, REQUEST_CODE);

    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        if (requestCode == REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getLastLocation();
            } else {
                Toast.makeText(requireContext(), "Required Permission", Toast.LENGTH_SHORT).show();
            }
        }

    }

}

