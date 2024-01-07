package com.example.myapplication.activities;

import android.util.Log;
import android.view.View;
import android.widget.TextView;

import com.example.myapplication.R;

public class NotificationCounter {
    private TextView NotificationNumber;

    private final int MAX_NUMBER=99;
    private int NotificationNumberCounter=1;

    public NotificationCounter(View view){
        NotificationNumber=view.findViewById(R.id.NotificationNumber);
    }
 public void increaseNumber(){
        NotificationNumberCounter++;

        if(NotificationNumberCounter>MAX_NUMBER){
            Log.d("counter","Maximum Number Reached!");
        }else {
            NotificationNumber.setText(String.valueOf(NotificationNumberCounter));
        }
 }
}
