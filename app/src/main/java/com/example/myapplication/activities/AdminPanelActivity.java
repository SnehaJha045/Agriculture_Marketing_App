package com.example.myapplication.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.example.myapplication.R;

public class AdminPanelActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_panel);
        CardView verifyUserCardView = findViewById(R.id.verifyUserCardView);
        CardView AddCategories=findViewById(R.id.AddCategories);
        CardView AddItems=findViewById(R.id.AddItems);

        verifyUserCardView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AdminPanelActivity.this, NamelistActivity.class);
                startActivity(intent);
            }
        });
        AddCategories.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(AdminPanelActivity.this, AddCategoryActivity.class);
                startActivity(intent);
            }
        });
        AddItems.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(AdminPanelActivity.this, AddItems.class);
                startActivity(intent);
            }
        });
    }
    }