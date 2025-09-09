package com.example.storyswipe.postSnippet;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.storyswipe.MainActivity;
import com.example.storyswipe.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ServerValue;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class postSnippets extends AppCompatActivity {

    private final ArrayList<Uri> imageUris = new ArrayList<>();
    private ImageAdapter imageAdapter;
     Button Continue;
     EditText Title;
     EditText Content;
     EditText Link;
     EditText LinkName;
     HashMap<String,Object> Post;
    DatabaseReference usersRef, snippetsRef;
    String Genre;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_post_snippets);
        Intent intent=getIntent();
         Genre=intent.getStringExtra("GENRE");
        Toast.makeText(this, Genre, Toast.LENGTH_SHORT).show();
        Button pickImagesButton = findViewById(R.id.btn_pick_images);
        RecyclerView recyclerView = findViewById(R.id.recyclerView);

        recyclerView.setLayoutManager(new GridLayoutManager(this, 3));
        imageAdapter = new ImageAdapter(this,imageUris, this::removeImage);
        recyclerView.setAdapter(imageAdapter);

        pickImagesButton.setOnClickListener(view -> openImagePicker());
        Continue=findViewById(R.id.Post);
        Title=findViewById(R.id.title);
        Content=findViewById(R.id.body);
        Link=findViewById(R.id.link);
        LinkName=findViewById(R.id.sourceName);
        Continue.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                /*
                set appropriate range for  Title Content Link and LinkName
                Link would be a hyperlink to socials of author or link to the book
                imageUris is Arraylist of Uris of image
                image at 0th index should be first image in storage
                also add timestamp
                fetch name of author from database under his email
                 */
                String title=Title.getText().toString();
                String content=Content.getText().toString();
                String link=Link.getText().toString();
                String linkName=LinkName.getText().toString();
                if (validateInputs(title, content, link, linkName)) {
                    uploadSnippet(title, content, link, linkName, imageUris);
                } else {
                    Toast.makeText(postSnippets.this, "Please fill all fields correctly", Toast.LENGTH_SHORT).show();
                }

            }
        });
    }

    private final ActivityResultLauncher<Intent> pickImagesLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri imageUri = result.getData().getData();
                    if (imageUri != null) {
                        imageUris.add(imageUri);
                        imageAdapter.notifyItemInserted(imageUris.size() - 1);
                    }
                }
            });

    private void openImagePicker() {
        if(imageUris.size()>=3) {
            Toast.makeText(this, "Max 3 photos are allowed", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("image/*");
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        pickImagesLauncher.launch(intent);
    }

    private void removeImage(int position) {
        imageUris.remove(position);
        imageAdapter.notifyItemRemoved(position);
        imageAdapter.notifyItemRangeChanged(position, imageUris.size());
    }
    private boolean validateInputs(String title, String content, String link, String linkName) {
//        return  title.length() >= 0 && title.length() <= 0 &&
//                content.length() >= 0 && content.length() <= 0 &&
//                link.length() > 0 && linkName.length() > 0;
        return true;
    }

    private void uploadSnippet(String title, String content, String link, String linkName, ArrayList<Uri> imageUris) {
        String sanitizedEmail = FirebaseAuth.getInstance().getCurrentUser().getEmail().replace(".", ",");
        usersRef = FirebaseDatabase.getInstance().getReference("USERS").child(sanitizedEmail);
        snippetsRef = FirebaseDatabase.getInstance().getReference("SNIPPETS").push();
        String snippetId = snippetsRef.getKey();

        usersRef.child("USERNAME").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                String authorName = snapshot.getValue(String.class);
                if (authorName != null) {
                    uploadImagesAndSaveSnippet(title, content, link, linkName, authorName, snippetId, imageUris);
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Log.e("Error", "Failed to fetch author name: " + error.getMessage());
            }
        });
    }

    private void uploadImagesAndSaveSnippet(String title, String content, String link, String linkName, String authorName, String snippetId, ArrayList<Uri> imageUris) {
        List<String> imageUrls = new ArrayList<>();
      //  saveSnippetData(title, content, link, linkName, authorName, snippetId, imageUrls);
        // Upload images to Firebase Storage
         for (int i = 0; i < imageUris.size(); i++) {
            Uri imageUri = imageUris.get(i);
             if (snippetId == null) {
                 Log.e("Error", "Snippet ID is null. Cannot upload images.");
                 return;
             }
             else Log.d("IMAGE URL:",snippetId);
             Log.d("We got here 1","---------------------------------------------------------------------------");

          StorageReference imageRef = FirebaseStorage.getInstance().getReference("SNIPPETS/" + snippetId + "/IMAGE" + i);
             Log.d("We got here 2","---------------------------------------------------------------------------");

             if (imageUri == null) {
                 Log.e("Error", "Image URI is null at index: " + i);
                 continue;
             }
             else Log.d("SIZE OF IMAGES", imageUri.toString());

             int finalIndex = i; // To use inside the listener
            imageRef.putFile(imageUri).addOnSuccessListener(taskSnapshot -> {
                imageRef.getDownloadUrl().addOnSuccessListener(uri -> {
                    imageUrls.add(uri.toString());

                    // After all images are uploaded, save the snippet data
                    if (imageUrls.size() == imageUris.size()) {
                        saveSnippetData(title, content, link, linkName, authorName, snippetId, imageUrls);
                    }
                });
            }).addOnFailureListener(e -> Log.e("Error", "Failed to upload image: " + e.getMessage()));


        }
    }

    private void saveSnippetData(String title, String content, String link, String linkName, String authorName, String snippetId, List<String> imageUrls) {
        // Create snippet data with all fields
        Map<String, Object> snippetData = new HashMap<>();
        snippetData.put("TITLE", title);
        snippetData.put("CONTENT", content);
        snippetData.put("LINK", link);
        snippetData.put("LINKNAME", linkName);
        snippetData.put("AUTHOR", authorName);
        snippetData.put("TIMESTAMP", ServerValue.TIMESTAMP);
        snippetData.put("LIKES",0);
        snippetData.put("DISLIKES",0);
       snippetData.put("IMAGEURL", imageUrls);
        snippetData.put("GENRE",Genre);


        // Save snippet data to Firebase Database
        snippetsRef.setValue(snippetData).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Toast.makeText(postSnippets.this, "Snippet posted successfully!", Toast.LENGTH_SHORT).show();
                Intent intent=new Intent(postSnippets.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            } else {
                Log.e("Error", "Failed to post snippet: " + task.getException().getMessage());
            }
        });
    }
    private void uploadSingleImage(Uri imageUri, String snippetId) {
        StorageReference imageRef = FirebaseStorage.getInstance().getReference("SNIPPETS/" + snippetId + "/IMAGE.jpg");
        Log.d("REFERENCE:","++++++++++++++++++++++"+imageRef+"+++++++++++++++++++++++++");
        // Start uploading the image

        imageRef.putFile(imageUri)
                .addOnSuccessListener(taskSnapshot -> {
                    Log.d("FirebaseUpload", "Successfully uploaded image.");
                    imageRef.getDownloadUrl().addOnSuccessListener(uri -> {
                        Log.d("FirebaseDownloadURL", uri.toString());
                    });
                })
                .addOnFailureListener(e -> {
                    Log.e("FirebaseUploadError", "Upload failed", e);
                    Toast.makeText(this, "Firebase Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }




}
