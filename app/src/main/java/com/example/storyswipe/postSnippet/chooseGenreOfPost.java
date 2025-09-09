package com.example.storyswipe.postSnippet;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.storyswipe.MainActivity;
import com.example.storyswipe.R;
import com.example.storyswipe.firebase.Users;
import com.example.storyswipe.loginsignup.activity_chooseGenres;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;
import java.util.HashMap;

public class chooseGenreOfPost extends AppCompatActivity {
    Button Continue;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_choose_genres);
        //button
        Continue=findViewById(R.id.button2);
        // Intent intent=getIntent();

        // String email =intent.getStringExtra("EMAIL");
        // Initialize container layout
        LinearLayout genreContainer = findViewById(R.id.genreContainer);

        // Get genres
        HashMap<String, ArrayList<String>> genres = com.example.storyswipe.generaldata.genres.getGenres();

        // Loop through each genre category
        for (String category : genres.keySet()) {
            // Add category heading as TextView
            TextView categoryHeading = new TextView(this);
            categoryHeading.setText(category);

            categoryHeading.setTextSize(36f);
            categoryHeading.setTextColor(getResources().getColor(R.color.black));
            categoryHeading.setPadding(0, 16, 0, 8);
            genreContainer.addView(categoryHeading);

            // Create ChipGroup for genres
            ChipGroup chipGroup = new ChipGroup(this);
            chipGroup.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            chipGroup.setChipSpacing(20);

            // Add chips to ChipGroup
            for (String genre : genres.get(category)) {
                Chip chip = new Chip(this);
                chip.setText(genre);
                chip.setCheckable(true);
                chip.setChipBackgroundColorResource(R.color.chip_selector);

                chip.setTextColor(getResources().getColorStateList(R.color.chip_text_color_selector));

                chip.setRippleColorResource(R.color.chip_ripple);
                chipGroup.addView(chip);
            }

            // Add ChipGroup to container
            genreContainer.addView(chipGroup);
        }
//button stuff
       Continue.setOnClickListener(new View.OnClickListener() {
           @Override
           public void onClick(View v) {
               ArrayList<String >Genre=getSelectedChips(genreContainer);
               if(Genre.size()==0)
               {
                   Toast.makeText(chooseGenreOfPost.this, "Please Select a Genre", Toast.LENGTH_SHORT).show();
               }
               else if (Genre.size()>1)
               {
                   Toast.makeText(chooseGenreOfPost.this, "Only One Genre per Snippet!", Toast.LENGTH_SHORT).show();
               }
               else {
                   String Topic=Genre.get(0);
                   Intent intent =new Intent(getApplicationContext(), postSnippets.class);
                   intent.putExtra("GENRE",Topic);
                   startActivity(intent);
               }
           }
       });
    }
    // Method to fetch selected chips
    private ArrayList<String> getSelectedChips(LinearLayout genreContainer) {
        ArrayList<String> selectedChips = new ArrayList<>();

        // Loop through all child views in the genreContainer
        for (int i = 0; i < genreContainer.getChildCount(); i++) {
            View childView = genreContainer.getChildAt(i);
            // Check if the child view is an instance of ChipGroup
            if (childView instanceof ChipGroup) {
                ChipGroup chipGroup = (ChipGroup) childView;

                // Loop through all chips in the ChipGroup
                for (int j = 0; j < chipGroup.getChildCount(); j++) {
                    Chip chip = (Chip) chipGroup.getChildAt(j);
                    // Check if the chip is checked
                    if (chip.isChecked()) {
                        selectedChips.add(chip.getText().toString());
                    }
                }
            }
        }
        
        return selectedChips;
        
    }

}