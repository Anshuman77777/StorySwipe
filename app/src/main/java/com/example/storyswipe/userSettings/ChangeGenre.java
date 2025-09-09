package com.example.storyswipe.userSettings;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.storyswipe.MainActivity;
import com.example.storyswipe.R;
import com.example.storyswipe.firebase.Users;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;

public class ChangeGenre extends AppCompatActivity {
    private Button Continue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_choose_genres);

        Continue = findViewById(R.id.button2);
        LinearLayout genreContainer = findViewById(R.id.genreContainer);

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();

        if (currentUser != null) {
            fetchUserGenres(currentUser, new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot dataSnapshot) {
                    HashMap<String, Boolean> userSelectedGenres = new HashMap<>();

                    // Fetch genres from Firebase
                    for (DataSnapshot genreSnapshot : dataSnapshot.getChildren()) {
                        String genre = genreSnapshot.getKey();
                        userSelectedGenres.put(genre, genreSnapshot.getValue(Boolean.class));
                    }

                    populateGenres(genreContainer, userSelectedGenres);
                }

                @Override
                public void onCancelled(DatabaseError databaseError) {
                    Log.e("UserGenres", "Failed to fetch genres: " + databaseError.getMessage());
                }
            });
        }

        // Button to continue and save selected genres
        Continue.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ArrayList<String> selectedGenres = getSelectedChips(genreContainer);
                if (currentUser != null) {
                    Users.changeGenre(currentUser.getEmail(), selectedGenres, currentUser.getUid());
                }
                Intent intent1 = new Intent(ChangeGenre.this, MainActivity.class);
                intent1.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent1);
            }
        });
    }

    // Fetch user's genres from Firebase
    private void fetchUserGenres(FirebaseUser firebaseUser, ValueEventListener listener) {
        String sanitizedEmail = firebaseUser.getEmail().replace(".", ",");
        DatabaseReference genresRef = FirebaseDatabase.getInstance()
                .getReference("USERS")
                .child(sanitizedEmail)
                .child("GENRES");

        genresRef.addListenerForSingleValueEvent(listener);
    }

    // Populate genres and preselect those already saved in Firebase
    private void populateGenres(LinearLayout genreContainer, HashMap<String, Boolean> userSelectedGenres) {
        HashMap<String, ArrayList<String>> genres = com.example.storyswipe.generaldata.genres.getGenres();

        for (String category : genres.keySet()) {
            TextView categoryHeading = new TextView(this);
            categoryHeading.setText(category);
            categoryHeading.setTextSize(36f);
            categoryHeading.setTextColor(getResources().getColor(R.color.black));
            categoryHeading.setPadding(0, 16, 0, 8);
            genreContainer.addView(categoryHeading);

            ChipGroup chipGroup = new ChipGroup(this);
            chipGroup.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            chipGroup.setChipSpacing(20);

            for (String genre : genres.get(category)) {
                Chip chip = new Chip(this);
                chip.setText(genre);
                chip.setCheckable(true);
                chip.setChipBackgroundColorResource(R.color.chip_selector);
                chip.setTextColor(getResources().getColorStateList(R.color.chip_text_color_selector));
                chip.setRippleColorResource(R.color.chip_ripple);

                // Preselect chip if genre exists in userSelectedGenres
                if (userSelectedGenres.containsKey(genre)) {
                    chip.setChecked(true);
                }

                chipGroup.addView(chip);
            }
            genreContainer.addView(chipGroup);
        }
    }

    // Method to fetch selected chips
    private ArrayList<String> getSelectedChips(LinearLayout genreContainer) {
        ArrayList<String> selectedChips = new ArrayList<>();

        // Loop through all child views in genreContainer
        for (int i = 0; i < genreContainer.getChildCount(); i++) {
            View childView = genreContainer.getChildAt(i);

            if (childView instanceof ChipGroup) {
                ChipGroup chipGroup = (ChipGroup) childView;

                for (int j = 0; j < chipGroup.getChildCount(); j++) {
                    Chip chip = (Chip) chipGroup.getChildAt(j);
                    if (chip.isChecked()) {
                        selectedChips.add(chip.getText().toString());
                    }
                }
            }
        }
        return selectedChips;
    }
}

