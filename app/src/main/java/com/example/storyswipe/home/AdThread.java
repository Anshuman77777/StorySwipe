package com.example.storyswipe.home;

import android.app.Activity;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.NonNull;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.gms.ads.AdError;

public class AdThread extends Thread {

    private Context context;
    private Handler handler;
    private InterstitialAd mInterstitialAd;
    private boolean isRunning = true; // To control thread execution
    private long adInterval = 5*1000*60; // 1-minute interval

    public AdThread(Context context) {
        this.context = context;
        this.handler = new Handler(Looper.getMainLooper()); // Ensure main thread operations
        loadInterstitialAd(); // Load the first interstitial ad
    }

    @Override
    public void run() {
        while (isRunning) {
            try {
                Thread.sleep(adInterval); // Wait for the specified interval
                handler.post(() -> showAd()); // Show ad on the main thread
            } catch (InterruptedException e) {
                Log.e("AdThread", "Thread interrupted", e);
                isRunning = false;
            }
        }
    }

    private void loadInterstitialAd() {
        AdRequest adRequest = new AdRequest.Builder().build();
        InterstitialAd.load(context, "ca-app-pub-3940256099942544/1033173712", adRequest,
                new InterstitialAdLoadCallback() {
                    @Override
                    public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                        mInterstitialAd = interstitialAd;
                    }

                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError adError) {
                        Log.d("AdThread", "Failed to load ad: " + adError.getMessage());
                        mInterstitialAd = null;
                    }
                });
    }

    private void showAd() {
        if (mInterstitialAd != null) {
            mInterstitialAd.show((Activity) context);
            loadInterstitialAd(); // Reload after showing
        } else {
            Log.d("AdThread", "Ad not ready, loading again.");
            loadInterstitialAd(); // Load the ad if not available
        }
    }

    public void stopThread() {
        isRunning = false;
        interrupt(); // Stop the thread
    }
}

