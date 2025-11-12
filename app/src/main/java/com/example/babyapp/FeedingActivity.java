package com.example.babyapp;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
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

public class FeedingActivity extends AppCompatActivity implements FeedingAdapter.OnItemClickListener {



    private Button buttonBack, buttonPickDateTime, buttonSaveLog;
    private Spinner spinnerFeedingType;
    private EditText editTextAmount, editTextNotes;
    private RecyclerView recyclerViewFeeding;


    private DatabaseReference mDatabase;
    private FirebaseAuth mAuth;
    private String currentUserId;
    private FeedingAdapter adapter;
    private ArrayList<FeedingLog> logList;


    private Calendar selectedDateTime = Calendar.getInstance();
    private boolean isDateTimeSet = false;
    private SimpleDateFormat dateTimeFormat = new SimpleDateFormat("MMM d, h:mm a", Locale.getDefault());


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_feeding);


        mAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "You are not logged in.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        currentUserId = currentUser.getUid();
        mDatabase = FirebaseDatabase.getInstance().getReference("users")
                .child(currentUserId).child("feeding_logs");


        buttonBack = findViewById(R.id.buttonBack);
        buttonPickDateTime = findViewById(R.id.buttonPickDateTime);
        buttonSaveLog = findViewById(R.id.buttonSaveLog);
        spinnerFeedingType = findViewById(R.id.spinnerFeedingType);
        editTextAmount = findViewById(R.id.editTextAmount);
        editTextNotes = findViewById(R.id.editTextNotes);
        recyclerViewFeeding = findViewById(R.id.recyclerViewFeeding);


        buttonBack.setOnClickListener(v -> finish());


        buttonPickDateTime.setOnClickListener(v -> showDateTimePicker());


        buttonSaveLog.setOnClickListener(v -> saveFeedingLog());

        setupSpinner();

        setupRecyclerView();

        loadFeedingLogs();
    }


    private void setupSpinner() {
        ArrayAdapter<CharSequence> spinnerAdapter = ArrayAdapter.createFromResource(this,
                R.array.feeding_types,
                android.R.layout.simple_spinner_item);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFeedingType.setAdapter(spinnerAdapter);
    }


    private void setupRecyclerView() {
        logList = new ArrayList<>();
        adapter = new FeedingAdapter(this, logList);
        recyclerViewFeeding.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewFeeding.setAdapter(adapter);
        adapter.setOnItemClickListener(this);
    }


    private void showDateTimePicker() {
        final Calendar c = Calendar.getInstance();


        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {


                    TimePickerDialog timePickerDialog = new TimePickerDialog(this,
                            (timeView, hourOfDay, minute) -> {


                                selectedDateTime.set(year, month, dayOfMonth, hourOfDay, minute);
                                isDateTimeSet = true;

                                String formattedDateTime = dateTimeFormat.format(selectedDateTime.getTime());
                                buttonPickDateTime.setText(formattedDateTime);

                            }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), false);
                    timePickerDialog.show();
                }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
        datePickerDialog.show();
    }


    private void saveFeedingLog() {

        String type = spinnerFeedingType.getSelectedItem().toString();
        String amount = editTextAmount.getText().toString().trim();
        String notes = editTextNotes.getText().toString().trim();


        if (!isDateTimeSet) {
            Toast.makeText(this, "Please select a date and time.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (type.equals("Select Type")) {
            Toast.makeText(this, "Please select a feeding type.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (TextUtils.isEmpty(amount)) {
            editTextAmount.setError("Amount is required.");
            return;
        }


        long timestamp = selectedDateTime.getTimeInMillis();
        String formattedDateTime = dateTimeFormat.format(selectedDateTime.getTime());


        FeedingLog log = new FeedingLog(timestamp, formattedDateTime, type, amount, notes);


        mDatabase.push().setValue(log).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Toast.makeText(FeedingActivity.this, "Log saved.", Toast.LENGTH_SHORT).show();
                clearForm();
            } else {
                Toast.makeText(FeedingActivity.this, "Failed to save log.", Toast.LENGTH_SHORT).show();
            }
        });
    }


    private void clearForm() {
        isDateTimeSet = false;
        buttonPickDateTime.setText("Select Date & Time");
        spinnerFeedingType.setSelection(0);
        editTextAmount.setText("");
        editTextNotes.setText("");
    }


    private void loadFeedingLogs() {

        mDatabase.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                logList.clear();

                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    FeedingLog log = snapshot.getValue(FeedingLog.class);
                    if (log != null) {
                        log.setKey(snapshot.getKey());
                        logList.add(log);
                    }
                }


                Collections.sort(logList, (o1, o2) -> Long.compare(o2.getTimestamp(), o1.getTimestamp()));

                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(FeedingActivity.this, "Failed to load history.", Toast.LENGTH_SHORT).show();

            }
        });
    }


    @Override
    public void onDeleteClick(FeedingLog log) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Log")
                .setMessage("Are you sure you want to delete this log?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    mDatabase.child(log.getKey()).removeValue()
                            .addOnCompleteListener(task -> {
                                if (task.isSuccessful()) {
                                    Toast.makeText(FeedingActivity.this, "Log deleted.", Toast.LENGTH_SHORT).show();
                                } else {
                                    Toast.makeText(FeedingActivity.this, "Failed to delete log.", Toast.LENGTH_SHORT).show();
                                }
                            });
                })
                .setNegativeButton("No", (dialog, which) -> dialog.dismiss())
                .create()
                .show();
    }
}