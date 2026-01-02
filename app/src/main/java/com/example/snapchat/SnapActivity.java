package com.example.snapchat;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.StorageTask;
import com.google.firebase.storage.UploadTask;

import java.util.UUID;

public class SnapActivity extends AppCompatActivity {
    Button btnOpenGallery;
    Button btnSelectUser;
    EditText edtMessage;
    ImageView snapImage;
    public static final int PICK_IMAGE = 1;
    Uri imageUri;
    StorageReference storageRef;
    String imageName;
    StorageTask mUploadTask;

    String downloadUrl;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_snap);
        btnOpenGallery = findViewById(R.id.btnOpenGallery);
        btnSelectUser = findViewById(R.id.button2);
        edtMessage = findViewById(R.id.ediMessage);
        snapImage = findViewById(R.id.imageView);


        btnOpenGallery.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openGallery();
            }
        });

        btnSelectUser.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(SnapActivity.this, ChooseUser.class);
                intent.putExtra("imageName",imageName);
                intent.putExtra("downloadUrl",downloadUrl);
                intent.putExtra("message",edtMessage.getText().toString());
                startActivity(intent);
            }
        });
    }
    private void openGallery(){
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(intent, PICK_IMAGE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if(requestCode == PICK_IMAGE && resultCode == RESULT_OK && data!= null && data.getData()!= null){
            imageUri = data.getData();
            snapImage.setImageURI(imageUri);
            uploadImage();
        }
    }

    private void uploadImage(){
        if(imageUri!=null){
            imageName = UUID.randomUUID().toString();
            storageRef = FirebaseStorage.getInstance().getReference().child("images").child(imageName+".jpg");

            mUploadTask = storageRef.putFile(imageUri)
                    .addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
                        @Override
                        public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {
                            storageRef.getDownloadUrl().addOnCompleteListener(new OnCompleteListener<Uri>() {
                                @Override
                                public void onComplete(@NonNull Task<Uri> task) {
                                    downloadUrl = task.getResult().toString();
                                    Log.d("TAG", "onComplete: "+downloadUrl);

                                }
                            });

                            Toast.makeText(SnapActivity.this, "Image Uploaded", Toast.LENGTH_SHORT).show();


                        }
                    }).addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            Toast.makeText(SnapActivity.this, "Image Upload Failed", Toast.LENGTH_SHORT).show();


                        }
                    });
        }

    }
}