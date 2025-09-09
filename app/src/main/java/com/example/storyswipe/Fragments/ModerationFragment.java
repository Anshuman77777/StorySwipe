package com.example.storyswipe.Fragments;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.example.storyswipe.R;
import com.example.storyswipe.firebase.Users;
import com.example.storyswipe.home.AdThread;
import com.example.storyswipe.home.CustomArrayAdapter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.MutableData;
import com.google.firebase.database.Query;
import com.google.firebase.database.Transaction;
import com.google.firebase.database.ValueEventListener;
import com.lorentzos.flingswipe.SwipeFlingAdapterView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


public class ModerationFragment extends Fragment {

    String sanitizedEmail;
    private Long currentLastTimestamp = null;
    Set<String> seenSnipetIds;
    AdThread adThread;

    public ModerationFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

//clearSeenSnippets();
        Users.clearSeenSnippets(getContext());
        final String[] temp = new String[1];
        // Initialize SwipeFlingAdapterView
        SwipeFlingAdapterView flingContainer = view.findViewById(R.id.frame);
        sanitizedEmail = FirebaseAuth.getInstance().getCurrentUser().getEmail().replace(".", ",");

        // Snippet buffer and adapter
        ArrayList<HashMap<String, Object>> snippetBuffer = new ArrayList<>();
        CustomArrayAdapter arrayAdapter = new CustomArrayAdapter(getActivity(), R.layout.snippet, snippetBuffer);
        flingContainer.setAdapter(arrayAdapter);

        // Load initial snippets from Firebase
        setSeenSnipetIds();
        loadSnippetsFromFirebase(snippetBuffer, arrayAdapter);

        // Set fling listener
        flingContainer.setFlingListener(new SwipeFlingAdapterView.onFlingListener() {
            @Override
            public void removeFirstObjectInAdapter() {
                temp[0] = snippetBuffer.get(0).get("ID").toString();


                snippetBuffer.remove(0);
                arrayAdapter.notifyDataSetChanged();
            }

            @Override
            public void onLeftCardExit(Object dataObject) {
                swiped(temp[0], false);
            }

            @Override
            public void onRightCardExit(Object dataObject) {
                swiped(temp[0], true);
            }

            @Override
            public void onAdapterAboutToEmpty(int itemsInAdapter) {
                if (itemsInAdapter == 1) {
                    loadSnippetsFromFirebase(snippetBuffer, arrayAdapter);
                }
            }

            @Override
            public void onScroll(float v) {
                // Handle scrolling if needed
            }
        });

        // Set item click listener (optional)
        flingContainer.setOnItemClickListener((itemPosition, dataObject) -> {
            // Handle item clicks
        });

        return view;
    }



    private void loadSnippetsFromFirebase(ArrayList<HashMap<String, Object>> snippetBuffer,
                                          CustomArrayAdapter arrayAdapter) {
        DatabaseReference snippetsRef = FirebaseDatabase.getInstance().getReference("SNIPPETS");
        Query snippetQuery = snippetsRef.orderByChild("REPORT").limitToLast(5); // Order by REPORT count

        snippetQuery.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                List<HashMap<String, Object>> tempBuffer = new ArrayList<>();

                for (DataSnapshot snippetSnapshot : dataSnapshot.getChildren()) {
                    String snippetId = snippetSnapshot.getKey();
                    HashMap<String, Object> snippet = (HashMap<String, Object>) snippetSnapshot.getValue();

                    if (snippet != null && snippetId != null) {
                        snippet.put("ID", snippetId);

                        if (true||seenSnipetIds == null || !seenSnipetIds.contains(snippetId)) {
                            tempBuffer.add(snippet);
                        }
                    }
                }

                if (!tempBuffer.isEmpty()) {
                    // Sort manually in descending order of REPORT
                    Collections.sort(tempBuffer, (s1, s2) -> {
                        Long report1 = (Long) s1.get("REPORT");
                        Long report2 = (Long) s2.get("REPORT");
                        return Long.compare(report2 != null ? report2 : 0, report1 != null ? report1 : 0);
                    });

                    snippetBuffer.clear();
                    snippetBuffer.addAll(tempBuffer);
                    arrayAdapter.notifyDataSetChanged();
                } else {
                    Log.d("Snippets", "No new snippets found.");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e("FirebaseLoad", "Failed to load snippets: " + databaseError.getMessage());
                Toast.makeText(getContext(), "Failed to load snippets", Toast.LENGTH_SHORT).show();
            }
        });
    }


    public void swiped(String snippetId, boolean value) {
        DatabaseReference database = FirebaseDatabase.getInstance().getReference();
        DatabaseReference snippetRef = database.child("SNIPPETS").child(snippetId);

        if (value) {
            // If value is true, set REPORT = 0
            snippetRef.child("REPORT").setValue(0).addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    Log.d("SWIPED", "Report reset to 0 for snippet: " + snippetId);
                } else {
                    Log.e("SWIPED", "Failed to reset report for snippet: " + snippetId, task.getException());
                }
            });
        } else {
            // If value is false, delete the snippet
            snippetRef.removeValue().addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    Log.d("SWIPED", "Snippet deleted successfully: " + snippetId);
                } else {
                    Log.e("SWIPED", "Failed to delete snippet: " + snippetId, task.getException());
                }
            });
        }
    }


    void setSeenSnipetIds() {
        SharedPreferences sharedPreferences = requireContext().getSharedPreferences("SeenSnippets", Context.MODE_PRIVATE);
        seenSnipetIds = new HashSet<>(sharedPreferences.getStringSet("SEEN_IDS", new HashSet<>()));
        Log.d("SeenSnippets", "Updated seenSnipetIds: " + seenSnipetIds);
    }
    private void clearSeenSnippets() {
        SharedPreferences sharedPreferences = requireContext().getSharedPreferences("SeenSnippets", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear(); // Clears all data in the SharedPreferences
        editor.apply(); // Apply the changes
        if(seenSnipetIds!=null)        seenSnipetIds.clear(); // Clear the in-memory set as well
        Log.d("SeenSnippets", "All seen snippets have been cleared.");
    }
}