package com.example.storyswipe.postSnippet;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import com.example.storyswipe.R;

public class FullScreenImageActivity extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_full_screen_image);

        ImageView fullscreenImage = findViewById(R.id.fullscreen_image);

        // Get the image URI passed via intent
        Uri imageUri = getIntent().getParcelableExtra("imageUri");
        if (imageUri != null) {
            Glide.with(this).load(imageUri).into(fullscreenImage);
        }

        // Close the activity when the image is clicked
        fullscreenImage.setOnClickListener(v -> finish());
    }
}
