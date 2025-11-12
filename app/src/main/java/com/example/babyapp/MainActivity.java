package com.example.babyapp;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";

    private Button buttonLogout, buttonGoToProfile, buttonGoToFeeding, buttonGoToSleep, buttonGoToVaccination, buttonCallPediatrician;
    private TextView textViewWelcome;
    private CardView cardReminders, cardStats;
    private LinearLayout layoutReminders;

    private TextView textViewAge, textViewTotalSleep, textViewTotalFeeds;


    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;
    private String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);


        mAuth = FirebaseAuth.getInstance();
        buttonLogout = findViewById(R.id.buttonLogout);
        textViewWelcome = findViewById(R.id.textViewWelcome);
        buttonGoToProfile = findViewById(R.id.buttonGoToProfile);
        buttonGoToFeeding = findViewById(R.id.buttonGoToFeeding);
        buttonGoToSleep = findViewById(R.id.buttonGoToSleep);
        buttonGoToVaccination = findViewById(R.id.buttonGoToVaccination);
        buttonCallPediatrician = findViewById(R.id.buttonCallPediatrician);
        cardReminders = findViewById(R.id.cardReminders);
        layoutReminders = findViewById(R.id.layoutReminders);


        cardStats = findViewById(R.id.cardStats);
        textViewAge = findViewById(R.id.textViewAge);
        textViewTotalSleep = findViewById(R.id.textViewTotalSleep);
        textViewTotalFeeds = findViewById(R.id.textViewTotalFeeds);


        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            currentUserId = currentUser.getUid();
            mDatabase = FirebaseDatabase.getInstance().getReference("users").child(currentUserId);
        }


        buttonLogout.setOnClickListener(v -> logoutUser());
        buttonGoToProfile.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, BabyProfileActivity.class)));
        buttonGoToFeeding.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, FeedingActivity.class)));
        buttonGoToSleep.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, SleepActivity.class)));
        buttonGoToVaccination.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, VaccinationActivity.class)));
        buttonCallPediatrician.setOnClickListener(v -> callPediatrician());
    }

    @Override
    protected void onStart() {
        super.onStart();
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            goToWelcomeActivity();
        } else {

            loadUserProfile(currentUser);
            loadReminders();
            loadTodayStats();
        }
    }

    private void callPediatrician() {
        String phoneNumber = "9876543210";
        Intent intent = new Intent(Intent.ACTION_DIAL);
        intent.setData(Uri.parse("tel:" + phoneNumber));
        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivity(intent);
        } else {
            Toast.makeText(MainActivity.this, "No phone app found.", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadUserProfile(FirebaseUser user) {
        String email = user.getEmail();
        textViewWelcome.setText("Welcome, \n" + email);

        if (mDatabase == null) {
            currentUserId = user.getUid();
            mDatabase = FirebaseDatabase.getInstance().getReference("users").child(currentUserId);
        }

        mDatabase.child("babyProfile").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    BabyProfile profile = dataSnapshot.getValue(BabyProfile.class);
                    if (profile != null) {

                        if (profile.getName() != null && !profile.getName().isEmpty()) {
                            textViewWelcome.setText("Welcome, \n" + profile.getName() + "!");
                        }

                        if (profile.getBirthday() != null && !profile.getBirthday().equals("Select Date")) {
                            calculateAge(profile.getBirthday());
                        }
                        cardStats.setVisibility(View.VISIBLE);
                    }
                } else {
                    cardStats.setVisibility(View.GONE);
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.w(TAG, "Failed to read profile.", databaseError.toException());
            }
        });
    }



    private void loadTodayStats() {
        if (mDatabase == null) return;


        long oneDayAgo = System.currentTimeMillis() - (1000L * 60 * 60 * 24);
        Query feedQuery = mDatabase.child("feeding_logs").orderByChild("timestamp").startAt(oneDayAgo);

        feedQuery.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                int feedCount = (int) dataSnapshot.getChildrenCount();


                textViewTotalFeeds.setText("Total Feeds (24h): " + feedCount);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.w(TAG, "Failed to read feeding stats.", databaseError.toException());
            }
        });


        Query sleepQuery = mDatabase.child("sleep_logs").orderByChild("startTimeStamp").startAt(oneDayAgo);

        sleepQuery.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                long totalSleepMillis = 0;
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    SleepLog log = snapshot.getValue(SleepLog.class);
                    if (log != null) {

                        long startTime = Math.max(log.getStartTimeStamp(), oneDayAgo);
                        long endTime = log.getEndTimeStamp();

                        if (endTime > startTime) {
                            totalSleepMillis += (endTime - startTime);
                        }
                    }
                }


                long hours = TimeUnit.MILLISECONDS.toHours(totalSleepMillis);
                long minutes = TimeUnit.MILLISECONDS.toMinutes(totalSleepMillis) % 60;
                textViewTotalSleep.setText(String.format(Locale.getDefault(), "Total Sleep (24h): %dh %dm", hours, minutes));
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.w(TAG, "Failed to read sleep stats.", databaseError.toException());
            }
        });
    }


    private void calculateAge(String birthdayString) {
        SimpleDateFormat sdf = new SimpleDateFormat("d/M/yyyy", Locale.getDefault());
        try {
            Date birthDate = sdf.parse(birthdayString);
            long diffInMillis = System.currentTimeMillis() - birthDate.getTime();

            if (diffInMillis < 0) {
                textViewAge.setText("Age: -");
                return;
            }

            long totalDays = TimeUnit.MILLISECONDS.toDays(diffInMillis);
            long weeks = totalDays / 7;
            long days = totalDays % 7;

            textViewAge.setText(String.format(Locale.getDefault(), "Age: %d weeks, %d days", weeks, days));

        } catch (ParseException e) {
            Log.e(TAG, "Failed to parse birthday: " + birthdayString, e);
            textViewAge.setText("Age: N/A");
        }
    }


    private void loadReminders() {
        if (mDatabase == null) return;

        long now = System.currentTimeMillis();
        long thirtyDaysFromNow = now + (1000L * 60 * 60 * 24 * 30);

        Query reminderQuery = mDatabase.child("vaccine_schedule")
                .orderByChild("reminderTimestamp")
                .startAt(now - (1000L * 60 * 60 * 24))
                .endAt(thirtyDaysFromNow);

        reminderQuery.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                layoutReminders.removeAllViews();
                boolean remindersFound = false;

                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Vaccine vaccine = snapshot.getValue(Vaccine.class);
                    if (vaccine != null && vaccine.getStatus().equals("Pending")) {
                        remindersFound = true;

                        TextView reminderTextView = new TextView(MainActivity.this);
                        String formattedDate = new SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
                                .format(new Date(vaccine.getReminderTimestamp()));

                        reminderTextView.setText("• " + vaccine.getName() + " (Due: " + formattedDate + ")");
                        reminderTextView.setTextSize(16);
                        reminderTextView.setTextColor(getResources().getColor(android.R.color.black));
                        reminderTextView.setPadding(0, 8, 0, 8);

                        layoutReminders.addView(reminderTextView);
                    }
                }

                if (remindersFound) {
                    cardReminders.setVisibility(View.VISIBLE);
                } else {
                    cardReminders.setVisibility(View.GONE);
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.w(TAG, "Failed to read reminders.", databaseError.toException());
            }
        });
    }

    private void logoutUser() {
        mAuth.signOut();
        goToWelcomeActivity();
    }

    private void goToWelcomeActivity() {
        Intent intent = new Intent(MainActivity.this, WelcomeActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}