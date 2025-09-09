package com.example.storyswipe.firebase;

import static androidx.core.content.ContentProviderCompat.requireContext;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class Users {

    public static void setGenre(String email, ArrayList<String> genres, String userId) {
        // Reference to the database
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        DatabaseReference usersRef = database.getReference("USERS");

        // Replace '.' in email with ',' since Firebase keys don't support '.'
        String sanitizedEmail = email.replace(".", ",");

        // Set the userId
        usersRef.child(sanitizedEmail).child("UID").setValue(userId);
        usersRef.child(sanitizedEmail).child("MEMBER").setValue(0);
        // Set genres under the 'GENRES' child
        DatabaseReference genresRef = usersRef.child(sanitizedEmail).child("GENRES");
        genresRef.removeValue();
        for (String genre : genres) {
            genresRef.child(genre).setValue(true);  // `true` to signify genre presence
        }
    }
    public static void changeGenre(String email, ArrayList<String> genres, String userId) {
        // Reference to the database
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        DatabaseReference usersRef = database.getReference("USERS");

        // Replace '.' in email with ',' since Firebase keys don't support '.'
        String sanitizedEmail = email.replace(".", ",");

        // Set the userId
        usersRef.child(sanitizedEmail).child("UID").setValue(userId);
        // Set genres under the 'GENRES' child
        DatabaseReference genresRef = usersRef.child(sanitizedEmail).child("GENRES");
        genresRef.removeValue();
        for (String genre : genres) {
            genresRef.child(genre).setValue(true);  // `true` to signify genre presence
        }
    }
    public static void toggleMember(String email,int newRole)
    {  // Reference to the database
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        DatabaseReference usersRef = database.getReference("USERS");

        // Replace '.' in email with ',' since Firebase keys don't support '.'
        String sanitizedEmail = email.replace(".", ",");

        if(newRole<=3) {
            usersRef.child(sanitizedEmail).child("MEMBER").setValue(newRole);
            System.out.println("TOGGLED");

        }


    }
    public static void addSnippet(Context context,String title, String content, String genre, Long timestamp, List<String> imageUrls, String author, String link, String linkName) {
        // Validate inputs
        if (title == null || title.isEmpty() ||
                content == null || content.isEmpty() ||
                genre == null || genre.isEmpty() ||
                timestamp == null ||
                author == null || author.isEmpty() ||
                link == null || link.isEmpty() ||
                linkName == null || linkName.isEmpty()) {
            Toast.makeText(context, "Please provide all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validate image URLs (if provided)
        if (imageUrls == null || imageUrls.isEmpty() || imageUrls.size() > 3) {
            Toast.makeText(context, "Please provide 1 to 3 image URLs", Toast.LENGTH_SHORT).show();
            return;
        }

        // Reference to the Firebase "SNIPPETS" node
        DatabaseReference snippetsRef = FirebaseDatabase.getInstance().getReference("SNIPPETS");

        // Generate a unique key for the snippet
        String snippetId = snippetsRef.push().getKey();

        if (snippetId == null) {
            Toast.makeText(context, "Failed to generate snippet ID", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create a HashMap to store snippet details
        HashMap<String, Object> snippetData = new HashMap<>();
        snippetData.put("TITLE", title);
        snippetData.put("CONTENT", content);
        snippetData.put("GENRE", genre);
        snippetData.put("TIMESTAMP", timestamp);
        snippetData.put("LIKES", 0);
        snippetData.put("DISLIKES", 0);
        snippetData.put("IMAGEURL", imageUrls);
        snippetData.put("AUTHOR", author);
        snippetData.put("LINK", link);
        snippetData.put("LINKNAME", linkName);

        // Add the snippet to Firebase
        snippetsRef.child(snippetId).setValue(snippetData)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(context, "Snippet added successfully", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(context, "Failed to add snippet", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e("AddSnippet", "Error adding snippet", e);
                    Toast.makeText(context, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
    public static void makeSnippet(Context context) { List<String> imageUrls = new ArrayList<>();
        imageUrls.add("https://tse1.mm.bing.net/th?id=OIP.60RqrFmY_BIyPJTiAnXZPwHaE7&pid=Api&P=0&h=180");

        addSnippet(context,
                "The Art of Staying Fit",
                "Fitness is not just about hitting the gym; it’s a way of life. Building a sustainable routine that incorporates strength, endurance, and mobility can transform your body and mind.\n\n" +
                        "Key fitness principles to follow:\n" +
                        "1. **Consistency Over Intensity**: It's better to work out consistently at a moderate intensity than sporadically at high intensity. Set a realistic schedule and stick to it.\n\n" +
                        "2. **Compound Movements**: Focus on exercises like squats, deadlifts, and pull-ups that engage multiple muscle groups simultaneously.\n\n" +
                        "3. **Nutrition is Key**: A balanced diet fuels your workouts and aids recovery. Prioritize protein, healthy fats, and complex carbs while staying hydrated.\n\n" +
                        "4. **Rest and Recovery**: Don't underestimate the power of sleep and rest days. Recovery is when your body repairs and grows stronger.\n\n" +
                        "5. **Track Progress**: Whether it's increasing weights, running faster, or fitting into your favorite jeans, tracking progress keeps you motivated.\n\n" +
                        "Remember, fitness is a journey, not a destination. Embrace the process, celebrate small wins, and enjoy the transformation!",
                "Health & Fitness",
                System.currentTimeMillis(),
                imageUrls,
                "Anshu",
                "https://gethealthyu.com/101-fitness-tips-that-rock/",
                "Some Fitness Tips"
        );
    }
    public static void clearSeenSnippets(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("SeenSnippets", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear(); // Clears all data in the SharedPreferences
        editor.apply(); // Apply the changes
        Log.d("SeenSnippets", "All seen snippets have been cleared.");
    }
}
