package com.example.babyapp;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class SleepActivity extends AppCompatActivity implements SleepAdapter.OnItemClickListener {

    private static final String TAG = "SleepActivity";


    private Button buttonBack, buttonPickStart, buttonPickEnd, buttonSaveLog;
    private EditText editTextNotes;
    private RecyclerView recyclerViewSleep;


    private DatabaseReference mDatabase;
    private FirebaseAuth mAuth;
    private String currentUserId;
    private SleepAdapter adapter;
    private ArrayList<SleepLog> logList;


    private Calendar startCalendar = Calendar.getInstance();
    private Calendar endCalendar = Calendar.getInstance();
    private boolean isStartTimeSet = false;
    private boolean isEndTimeSet = false;
    private SimpleDateFormat dateTimeFormat = new SimpleDateFormat("MMM d, h:mm a", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sleep);


        mAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "You are not logged in.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        currentUserId = currentUser.getUid();
        mDatabase = FirebaseDatabase.getInstance().getReference("users")
                .child(currentUserId).child("sleep_logs");


        buttonBack = findViewById(R.id.buttonBack);
        buttonPickStart = findViewById(R.id.buttonPickStart);
        buttonPickEnd = findViewById(R.id.buttonPickEnd);
        buttonSaveLog = findViewById(R.id.buttonSaveLog);
        editTextNotes = findViewById(R.id.editTextNotes);
        recyclerViewSleep = findViewById(R.id.recyclerViewSleep);


        buttonBack.setOnClickListener(v -> finish());
        buttonSaveLog.setOnClickListener(v -> saveSleepLog());


        buttonPickStart.setOnClickListener(v -> showDateTimePicker(true));
        buttonPickEnd.setOnClickListener(v -> showDateTimePicker(false));


        setupRecyclerView();


        loadSleepLogs();
    }


    private void setupRecyclerView() {
        logList = new ArrayList<>();
        adapter = new SleepAdapter(this, logList);
        recyclerViewSleep.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewSleep.setAdapter(adapter);
        adapter.setOnItemClickListener(this);
    }


    private void showDateTimePicker(boolean isStartButton) {
        final Calendar c = Calendar.getInstance();


        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {


                    TimePickerDialog timePickerDialog = new TimePickerDialog(this,
                            (timeView, hourOfDay, minute) -> {


                                Calendar selectedCalendar = Calendar.getInstance();
                                selectedCalendar.set(year, month, dayOfMonth, hourOfDay, minute);

                                String formattedDateTime = dateTimeFormat.format(selectedCalendar.getTime());

                                if (isStartButton) {
                                    startCalendar = selectedCalendar;
                                    buttonPickStart.setText("Start: " + formattedDateTime);
                                    isStartTimeSet = true;
                                } else {
                                    endCalendar = selectedCalendar;
                                    buttonPickEnd.setText("End: " + formattedDateTime);
                                    isEndTimeSet = true;
                                }
                            }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), false);
                    timePickerDialog.show();
                }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
        datePickerDialog.show();
    }


    private void saveSleepLog() {

        if (!isStartTimeSet || !isEndTimeSet) {
            Toast.makeText(this, "Please select both a start and end time.", Toast.LENGTH_SHORT).show();
            return;
        }

        long startTime = startCalendar.getTimeInMillis();
        long endTime = endCalendar.getTimeInMillis();


        if (endTime <= startTime) {
            Toast.makeText(this, "End time must be after start time.", Toast.LENGTH_SHORT).show();
            return;
        }


        long durationMillis = endTime - startTime;
        long hours = TimeUnit.MILLISECONDS.toHours(durationMillis);
        long minutes = TimeUnit.MILLISECONDS.toMinutes(durationMillis) % 60;
        String formattedDuration = String.format("%dh %dm", hours, minutes);


        SimpleDateFormat dateFmt = new SimpleDateFormat("MMM d, yyyy", Locale.getDefault());
        SimpleDateFormat timeFmt = new SimpleDateFormat("h:mm a", Locale.getDefault());

        String formattedDate = dateFmt.format(startCalendar.getTime());
        String notes = editTextNotes.getText().toString().trim();


        String formattedTimeRange;

        if (startCalendar.get(Calendar.YEAR) == endCalendar.get(Calendar.YEAR) &&
                startCalendar.get(Calendar.DAY_OF_YEAR) == endCalendar.get(Calendar.DAY_OF_YEAR)) {

            formattedTimeRange = timeFmt.format(startCalendar.getTime()) + " - " + timeFmt.format(endCalendar.getTime());
        } else {

            formattedTimeRange = timeFmt.format(startCalendar.getTime()) + " - " + timeFmt.format(endCalendar.getTime()) + " (Next Day)";
        }


        SleepLog log = new SleepLog(startTime, endTime, formattedDuration, formattedDate, formattedTimeRange, notes);


        mDatabase.push().setValue(log).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Toast.makeText(SleepActivity.this, "Sleep log saved.", Toast.LENGTH_SHORT).show();
                clearForm();
            } else {
                Toast.makeText(SleepActivity.this, "Failed to save log.", Toast.LENGTH_SHORT).show();
            }
        });
    }


    private void clearForm() {
        buttonPickStart.setText("Select Start Time");
        buttonPickEnd.setText("Select End Time");
        editTextNotes.setText("");
        isStartTimeSet = false;
        isEndTimeSet = false;
    }


    private void loadSleepLogs() {
        mDatabase.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                logList.clear();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    SleepLog log = snapshot.getValue(SleepLog.class);
                    if (log != null) {
                        log.setKey(snapshot.getKey());
                        logList.add(log);
                    }
                }

                Collections.sort(logList, (o1, o2) -> Long.compare(o2.getStartTimeStamp(), o1.getStartTimeStamp()));
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(SleepActivity.this, "Failed to load history.", Toast.LENGTH_SHORT).show();
                Log.e(TAG, "Failed to load sleep logs.", databaseError.toException());
            }
        });
    }


    @Override
    public void onDeleteClick(SleepLog log) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Sleep Log")
                .setMessage("Are you sure you want to delete this log?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    mDatabase.child(log.getKey()).removeValue()
                            .addOnCompleteListener(task -> {
                                if (task.isSuccessful()) {
                                    Toast.makeText(SleepActivity.this, "Log deleted.", Toast.LENGTH_SHORT).show();
                                } else {
                                    Toast.makeText(SleepActivity.this, "Failed to delete log.", Toast.LENGTH_SHORT).show();
                                }
                            });
                })
                .setNegativeButton("No", (dialog, which) -> dialog.dismiss())
                .create()
                .show();
    }
}