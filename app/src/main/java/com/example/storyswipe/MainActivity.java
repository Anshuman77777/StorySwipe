package com.example.storyswipe;
import static java.security.AccessController.getContext;

import com.example.storyswipe.Fragments.*;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.storyswipe.firebase.Users;
import com.example.storyswipe.loginsignup.activity_chooseGenres;
import com.example.storyswipe.loginsignup.activity_signup;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigationView;
    private int userRole =3; // default invalid role
//user roles 1&3 can post 2&3 can moderate
    //normal user will be 1
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        bottomNavigationView = findViewById(R.id.bottom_navigation);
       // fetchUserRole();
        // Fetch the user role
//-----------------------------------------------------
//-----------------------------------------------------

        configureBottomNavigation(userRole);
        // Set default fragment as HomeFragment
        if (savedInstanceState == null) { // To prevent reloading on configuration changes
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, new HomeFragment())
                    .commit();
            bottomNavigationView.setSelectedItemId(R.id.nav_home); // Highlight the Home tab
        }

        // Set the navigation item selection listener
        bottomNavigationView.setOnItemSelectedListener(new BottomNavigationView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                Fragment selectedFragment;
                if (item.getItemId() == R.id.nav_home) {
                    selectedFragment = new HomeFragment();
                    Toast.makeText(MainActivity.this, "Home", Toast.LENGTH_SHORT).show();
                } else if (item.getItemId() == R.id.nav_post ) {
                    selectedFragment = new PostFragment();
                } else if (item.getItemId() == R.id.nav_moderate) {
                    selectedFragment = new ModerationFragment();
                } else if (item.getItemId() == R.id.nav_settings) {
                    selectedFragment = new SettingsFragment();
                } else {
                    return false;
                }
                // Perform the fragment transaction
                getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container, selectedFragment)  // R.id.fragment_container is the container in your layout
                        .commit();

                return true;
            }
        });
    }

    private void fetchUserRole() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        if (user != null) {
            String sanitizedEmail = user.getEmail().replace(".", ",");
            DatabaseReference membersRef = FirebaseDatabase.getInstance()
                    .getReference("USERS")
                    .child(sanitizedEmail)
                    .child("MEMBER");

            membersRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    if (dataSnapshot.exists()) {
                        userRole = dataSnapshot.getValue(Integer.class);
                        configureBottomNavigation(userRole);
                    } else {
                        Toast.makeText(MainActivity.this, "Role not found", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {
                    Toast.makeText(MainActivity.this, "Error fetching role", Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            Toast.makeText(this, "No user signed in", Toast.LENGTH_SHORT).show();
        }
    }

    private void configureBottomNavigation(int role) {

        Menu menu = bottomNavigationView.getMenu();

        menu.findItem(R.id.nav_home).setVisible(true);
        menu.findItem(R.id.nav_settings).setVisible(true);

        // Set visibility based on role
        if (role == 1 || role == 3) {
            menu.findItem(R.id.nav_post).setVisible(true);
        }
        if (role == 2 || role == 3) {
            menu.findItem(R.id.nav_moderate).setVisible(true);
        }

        // Load the default fragment (home) initially
      //  bottomNavigationView.setSelectedItemId(R.id.nav_home);


    }



}