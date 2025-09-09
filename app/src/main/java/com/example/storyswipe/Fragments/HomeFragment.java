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


public class HomeFragment extends Fragment {

    String sanitizedEmail;
    private Long currentLastTimestamp = null;
    Set<String> seenSnipetIds;
    AdThread adThread;

    public HomeFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);
        adThread = new AdThread(requireContext());
        adThread.start(); // Start the ad thread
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
        loadSnippetsFromFirebase(snippetBuffer, arrayAdapter, null);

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
                    loadSnippetsFromFirebase(snippetBuffer, arrayAdapter, currentLastTimestamp);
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

    @Override
    public void onStop() {
        super.onStop();
        if (adThread != null) {
            adThread.stopThread(); // Stop the thread when the fragment is not visible
        }
    }

    private void loadSnippetsFromFirebase(ArrayList<HashMap<String, Object>> snippetBuffer,
                                          CustomArrayAdapter arrayAdapter,
                                          Long lastTimestamp) {
        DatabaseReference snippetsRef = FirebaseDatabase.getInstance().getReference("SNIPPETS");
        Query snippetQuery;

        if (lastTimestamp == null) {
            snippetQuery = snippetsRef.orderByChild("TIMESTAMP").limitToLast(5);
        } else {
            snippetQuery = snippetsRef.orderByChild("TIMESTAMP").endBefore(lastTimestamp).limitToLast(5);
        }

        snippetQuery.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                Long newLastTimestamp = null;
                List<HashMap<String, Object>> tempBuffer = new ArrayList<>();

                for (DataSnapshot snippetSnapshot : dataSnapshot.getChildren()) {
                    String snippetId = snippetSnapshot.getKey();
                    HashMap<String, Object> snippet = (HashMap<String, Object>) snippetSnapshot.getValue();

                    if (snippet != null && snippetId != null) {
                        snippet.put("ID", snippetId);

                        if (
                                //true||
                                seenSnipetIds == null || !seenSnipetIds.contains(snippetId)) {
                            tempBuffer.add(snippet);
                        }
                    }
                }

                if (!tempBuffer.isEmpty()) {
                    Collections.reverse(tempBuffer);
                    snippetBuffer.clear();
                    snippetBuffer.addAll(tempBuffer);
                    newLastTimestamp = (Long) tempBuffer.get(tempBuffer.size() - 1).get("TIMESTAMP");
                    currentLastTimestamp = newLastTimestamp;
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
        DatabaseReference seenRef = database.child("USERS").child(sanitizedEmail).child("SEEN");
        if(false||snippetId=="-OEU_qdmXCYUPnCmLeq4")
        {
            Users.clearSeenSnippets(getContext());
            return;
        }
        snippetRef.runTransaction(new Transaction.Handler() {
            @NonNull
            @Override
            public Transaction.Result doTransaction(@NonNull MutableData mutableData) {
                if (mutableData.getValue() == null) {
                    return Transaction.success(mutableData);
                }

                Long likes = mutableData.child("LIKES").getValue(Long.class);
                Long dislikes = mutableData.child("DISLIKES").getValue(Long.class);

                if (likes == null) likes = 0L;
                if (dislikes == null) dislikes = 0L;

                if (value) {
                    mutableData.child("LIKES").setValue(likes + 1);
                } else {
                    mutableData.child("DISLIKES").setValue(dislikes + 1);
                }

                return Transaction.success(mutableData);
            }

            @Override
            public void onComplete(@Nullable DatabaseError databaseError, boolean committed, @Nullable DataSnapshot currentData) {
                if (committed) {
                    SharedPreferences sharedPreferences = requireContext().getSharedPreferences("SeenSnippets", Context.MODE_PRIVATE);
                    SharedPreferences.Editor editor = sharedPreferences.edit();

                    seenSnipetIds.add(snippetId);
                    editor.putStringSet("SEEN_IDS", seenSnipetIds);
                    editor.apply();
                } else {
                    Log.e("SWIPED", "Failed to update snippet counts", databaseError.toException());
                }
            }
        });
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
