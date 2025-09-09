package com.example.storyswipe.splashscreen;

import static androidx.core.content.ContextCompat.startActivity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.storyswipe.MainActivity;
import com.example.storyswipe.R;
import com.example.storyswipe.firebase.Users;
import com.example.storyswipe.loginsignup.activity_signup;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.Arrays;

public class splashScreen extends AppCompatActivity {
    private int userRole = 0;
    private static final int SPLASH_DELAY = 1500; // 1.5-second delay after quote animation
    private TextView textView;
    private String fullText = "The only true wisdom is in knowing you know nothing.";
    private int index = 0;
    private long delay = 50; // Delay between each character
    private boolean isAnimationCompleted = false;
    ImageView imageView;
    boolean flag=true;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash_screen);
//------------------------------------------------------------------------------------------------
//        Users.addSnippet(
//                getApplicationContext(), // Replace with your actual context
//                "Title",
//                "Content",
//                "Genre",
//                System.currentTimeMillis(),
//                Arrays.asList("ImageUrls"),
//                "A$AP Jock",
//                "clickable Study Link ",  // No link provided
//                "Link Name "   // No link name provided
//        );
//

//------------------------------------------------------------------------------------------------
        imageView =findViewById(R.id.logoImageView);
        imageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                proceedAfterAnimation();
            }
        });
        // Initialize the TextView and start text animation
        textView = findViewById(R.id.Quote);
        animateText();

        // Fade in animation for the background
        findViewById(R.id.main).startAnimation(AnimationUtils.loadAnimation(this, R.anim.fade_in));
    }

    private void animateText() {
        Handler handler = new Handler();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (index < fullText.length()) {
                    textView.setText(textView.getText().toString() + fullText.charAt(index));
                    index++;
                    handler.postDelayed(this, delay);
                } else {
                    isAnimationCompleted = true;
                    proceedAfterAnimation();
                }
            }
        }, delay);
    }

    private void proceedAfterAnimation() {
        if(flag){
            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
            if (user == null) {
                startActivity(new Intent(splashScreen.this, activity_signup.class));
                flag = false;
                finish();
            } else {
                startActivity(new Intent(splashScreen.this, MainActivity.class).putExtra("ROLE", 3));
                flag = false;
                finish();
            }
        }

    }


}
