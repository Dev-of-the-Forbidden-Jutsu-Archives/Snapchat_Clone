package com.example.snapchat;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;
import com.squareup.picasso.Picasso;

public class SnapsDetails extends AppCompatActivity {
    ImageView snapImage;
    TextView message;
    String url,msg,key;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_snaps_details);
        snapImage = findViewById(R.id.imgSnap);
        message = findViewById(R.id.txtMsg);
        Intent intent = getIntent();
        url = intent.getStringExtra("imageUrl");
        msg = intent.getStringExtra("message");
        key = intent.getStringExtra("key");

        message.setText(msg);

        Picasso.get().load(url).into(snapImage);


    }

    // The getOnBackInvokedDispatcher method is part of Android's newer back navigation handling.
    // For deleting a snap when the back button is pressed, it's simpler and more common
    // to override the onBackPressed method.

    @Override
    public void onBackPressed() {
        super.onBackPressed(); // Call the superclass implementation first
        FirebaseDatabase.getInstance().getReference().child("User").child(FirebaseAuth.getInstance().getUid()).child("snaps").child(key).removeValue();
    }
}