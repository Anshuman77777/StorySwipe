package com.example.storyswipe.home;
// File: CustomArrayAdapter.java
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.example.storyswipe.R;
import com.google.android.material.chip.Chip;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.MutableData;
import com.google.firebase.database.Transaction;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class CustomArrayAdapter extends ArrayAdapter<HashMap<String, Object>> {
    private final Context context;
    private final List<HashMap<String, Object>> snippets;
boolean temp=true;
    public CustomArrayAdapter(Context context, int resource, List<HashMap<String, Object>> snippets) {
        super(context, resource, snippets);
        this.context = context;
        this.snippets = snippets;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        // Inflate the view if not already inflated
        if (convertView == null) {
            LayoutInflater inflater = LayoutInflater.from(context);
            convertView = inflater.inflate(R.layout.snippet, parent, false);
        }

        // Get the snippet HashMap for this position
        HashMap<String, Object> snippet = snippets.get(position);

        // Bind data to the views
        TextView contentView = convertView.findViewById(R.id.content);
        TextView titleView = convertView.findViewById(R.id.snippetTitle);
        TextView authorView = convertView.findViewById(R.id.snippetAuthor);
        Button linkButton = convertView.findViewById(R.id.Source);
        Button reportButton = convertView.findViewById(R.id.reportButton);
        Chip genreChip = convertView.findViewById(R.id.genre);
        Chip likesChip = convertView.findViewById(R.id.Likes);
        LinearLayout images = convertView.findViewById(R.id.imageContainer);

        // Set the data
        ArrayList<String> imageUrls = (ArrayList<String>) snippet.get("IMAGEURL");
        temp=true;
        contentView.setText((String) snippet.get("CONTENT"));
        titleView.setText((String) snippet.get("TITLE"));
        authorView.setText("By: " + snippet.get("AUTHOR"));
        genreChip.setText((String) snippet.get("GENRE"));
        if ((Integer.parseInt(snippet.get("LIKES").toString()) + Integer.parseInt(snippet.get("DISLIKES").toString())) != 0)
            likesChip.setText((Integer.parseInt(snippet.get("LIKES").toString()) * 100) / (Integer.parseInt(snippet.get("LIKES").toString()) + Integer.parseInt(snippet.get("DISLIKES").toString())) + "% Likes");
        else likesChip.setText("NEW POST");
        // Set link button behaviour
        linkButton.setText((String) snippet.get("LINKNAME"));
        linkButton.setOnClickListener(v -> {
            String link = (String) snippet.get("LINK");
            if (link != null && !link.isEmpty()) {
                // Open the link in a browser
                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(link));
                context.startActivity(browserIntent);
            } else {
                Toast.makeText(context, "No link available", Toast.LENGTH_SHORT).show();
            }
        });

        // Set report button behavior
        reportButton.setOnClickListener(v -> {
            if(temp){
                incrementSnippetReport(snippet.get("ID").toString());
                Toast.makeText(context, "Reported Successfully", Toast.LENGTH_SHORT).show();
                temp=false;
            }
            else Toast.makeText(context, "Already Reported", Toast.LENGTH_SHORT).show();
        });
        //images
        addImagesToLinearLayout(context, images, imageUrls);
        return convertView;
    }

    public void addImagesToLinearLayout(Context context, LinearLayout linearLayout, ArrayList<String> imageUrls) {
        // Clear any existing views in the layout
        linearLayout.removeAllViews();

        // Check for null or empty list
        if (imageUrls == null || imageUrls.size() == 0) return;

        for (String imageUrl : imageUrls) {
            // Create a new ImageView
            ImageView imageView = new ImageView(context);

            // Set layout parameters for the ImageView with fixed width and height
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(
                    500, // Width in pixels
                    500  // Height in pixels
            );
            layoutParams.setMargins(8, 8, 8, 8); // Optional: Add margins
            imageView.setLayoutParams(layoutParams);

            // Load the image using Glide
            Glide.with(context)
                    .load(imageUrl)
                    .centerCrop() // Adjust cropping style
                    .placeholder(android.R.drawable.progress_indeterminate_horizontal) // Placeholder while loading
                    .error(android.R.drawable.stat_notify_error) // Error image if loading fails
                    .into(imageView);
            imageView.setOnClickListener(v -> {
                Intent intent = new Intent(context, FullScreenImageActivity2.class);
                intent.putExtra("IMAGE_URL", imageUrl);
                context.startActivity(intent);
            });


            // Add the ImageView to the LinearLayout
            linearLayout.addView(imageView);
        }
    }
    private void incrementSnippetReport(String snippetId) {
        // Validate the snippet ID
        if (snippetId == null || snippetId.isEmpty()) {
            //Toast.makeText(this, "Invalid Snippet ID", Toast.LENGTH_SHORT).show();
            return;
        }

        // Reference to the specific snippet in Firebase
        DatabaseReference snippetRef = FirebaseDatabase.getInstance()
                .getReference("SNIPPETS")
                .child(snippetId)
                .child("REPORT");

        // Use a transaction to increment the REPORT count atomically
        snippetRef.runTransaction(new Transaction.Handler() {
            @NonNull
            @Override
            public Transaction.Result doTransaction(@NonNull MutableData currentData) {
                Integer currentValue = currentData.getValue(Integer.class);
                if (currentValue == null) {
                    currentData.setValue(1); // Initialize REPORT if it doesn't exist
                } else {
                    currentData.setValue(currentValue + 1); // Increment REPORT by 1
                }
                return Transaction.success(currentData);
            }

            @Override
            public void onComplete(@Nullable DatabaseError error, boolean committed, @Nullable DataSnapshot currentData) {
                if (error != null) {
                    Log.e("incrementReport", "Failed to update REPORT count: " + error.getMessage());
                   // Toast.makeText(getApplicationContext(), "Failed to update report", Toast.LENGTH_SHORT).show();
                } else {
                  //  Toast.makeText(getApplicationContext(), "Report count updated successfully", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

}



