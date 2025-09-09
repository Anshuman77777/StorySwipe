package com.example.storyswipe.loginsignup;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.storyswipe.MainActivity;
import com.example.storyswipe.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class setUserName extends AppCompatActivity {

    private EditText UName;
    private Button Continue;
    private DatabaseReference usersRef;
    private String currentUserEmail; // Replace with current user's email or unique ID
    String sanitizedEmail;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_set_user_name);
        currentUserEmail= FirebaseAuth.getInstance().getCurrentUser().getEmail();
        UName = findViewById(R.id.usernameEditText);
        Continue = findViewById(R.id.continueButton);

        // Reference to USERS node in Firebase
        usersRef = FirebaseDatabase.getInstance().getReference("USERS");
         sanitizedEmail = currentUserEmail.replace(".", ",");
        // Check if a username already exists for the current user
        usersRef.child(sanitizedEmail).child("USERNAME").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    // Username already exists, display it
                    String existingUsername = snapshot.getValue(String.class);
                    UName.setText(existingUsername);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(setUserName.this, "Failed to load data.", Toast.LENGTH_SHORT).show();
            }
        });

        Continue.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String newUsername = UName.getText().toString().trim();

                // Check if username input is empty
                if (TextUtils.isEmpty(newUsername)) {
                    Toast.makeText(setUserName.this, "Please enter a username", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Check if the username is already taken by another user
                checkUsernameAvailability(newUsername);
            }
        });
    }

    private void checkUsernameAvailability(final String newUsername) {
        // Query the USERS node to check if any user already has the new username
        usersRef.orderByChild("USERNAME").equalTo(newUsername)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            // Username is already taken
                            Toast.makeText(setUserName.this, "Username is already taken", Toast.LENGTH_SHORT).show();
                        } else {
                            // Username is available, proceed to update
                            updateUsername(newUsername);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(setUserName.this, "Error checking username availability.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void updateUsername(String newUsername) {
        // Update the username under the current user's email in the USERS node
        usersRef.child(sanitizedEmail).child("USERNAME").setValue(newUsername)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(setUserName.this, "Username updated successfully", Toast.LENGTH_SHORT).show();
                        Intent intent=new Intent(getApplicationContext(), MainActivity.class);
                        startActivity(intent);
                    } else {
                        Toast.makeText(setUserName.this, "Failed to update username", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}