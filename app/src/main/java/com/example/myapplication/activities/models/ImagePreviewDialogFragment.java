package com.example.myapplication.activities.models;

import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;

import androidx.fragment.app.DialogFragment;

import com.bumptech.glide.Glide;
import com.example.myapplication.R;


public class ImagePreviewDialogFragment extends DialogFragment {
    private ImageView imageView;
    private ImagePreviewListener listener;

    // ... other code

    public void setListener(ImagePreviewListener listener) {
        this.listener = listener;
    }

    // ... other code

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_image_preview_dialog, container, false);
        imageView = view.findViewById(R.id.previewImageView);

        // Retrieve the image URI from arguments
        Bundle args = getArguments();
        if (args != null) {
            Uri imageUri = args.getParcelable("imageUri");
            if (imageUri != null) {
                Glide.with(requireContext()).load(imageUri).into(imageView);
            }
        }

        Button btnClosePreview = view.findViewById(R.id.btnClosePreview);
        btnClosePreview.setOnClickListener(v -> {
            dismiss(); // Close the dialog when the "OK" button is clicked
            if (listener != null) {
                listener.onImagePreviewClosed(); // Notify the listener
            }
        });

        return view;
    }
}