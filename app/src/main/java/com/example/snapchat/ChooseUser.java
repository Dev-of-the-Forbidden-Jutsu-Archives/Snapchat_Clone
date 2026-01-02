package com.example.snapchat;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;

public class ChooseUser extends AppCompatActivity {
    ListView userList;
    ArrayAdapter adapter;
    ArrayList<String> emailList;
    ArrayList<String> uidList;
    DatabaseReference mRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_choose_user);

        userList = findViewById(R.id.userList);
        emailList= new ArrayList<>();
        uidList = new ArrayList<>();
        adapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1, emailList);
        userList.setAdapter(adapter);
        mRef = FirebaseDatabase.getInstance().getReference();
        mRef.child("User").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                emailList.clear();
                uidList.clear();
                for(DataSnapshot postSnapshot: snapshot.getChildren()){
                    String email = postSnapshot.child("email").getValue(String.class);
                    String uid = postSnapshot.getKey();
                    uidList.add(uid);
                    emailList.add(email);
                    adapter.notifyDataSetChanged();

                }

            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });

        userList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Intent intent = getIntent();
                String url = intent.getStringExtra("downloadUrl");
                String imageName = intent.getStringExtra("imageName");
                String message = intent.getStringExtra("message");
                String from = FirebaseAuth.getInstance().getCurrentUser().getEmail();
                HashMap<String,String> map = new HashMap<>();
                map.put("url",url);
                map.put("from",from);
                map.put("imageName",imageName);
                map.put("message",message);

                FirebaseDatabase.getInstance().getReference()
                        .child("User").child(uidList.get(position)).child("snaps").push().setValue(map);





            }
        });





    }
}