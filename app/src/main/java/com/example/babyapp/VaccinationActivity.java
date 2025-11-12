package com.example.babyapp;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class VaccinationActivity extends AppCompatActivity implements VaccineAdapter.OnReminderClickListener {

    private static final String TAG = "VaccinationActivity";


    private Button buttonBack, buttonAddVaccine;
    private RecyclerView recyclerViewVaccines;


    private DatabaseReference mDatabase;
    private FirebaseAuth mAuth;
    private String currentUserId;
    private VaccineAdapter adapter;
    private ArrayList<Vaccine> vaccineList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vaccination);


        mAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "You are not logged in.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        currentUserId = currentUser.getUid();
        mDatabase = FirebaseDatabase.getInstance().getReference("users")
                .child(currentUserId).child("vaccine_schedule");


        buttonBack = findViewById(R.id.buttonBack);
        buttonAddVaccine = findViewById(R.id.buttonAddVaccine);
        recyclerViewVaccines = findViewById(R.id.recyclerViewVaccines);


        buttonBack.setOnClickListener(v -> finish());
        buttonAddVaccine.setOnClickListener(v -> showAddVaccineDialog());


        setupRecyclerView();


        loadVaccineData();
    }

    private void setupRecyclerView() {
        vaccineList = new ArrayList<>();

        adapter = new VaccineAdapter(this, vaccineList, mDatabase, this);
        recyclerViewVaccines.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewVaccines.setAdapter(adapter);
    }

    private void loadVaccineData() {
        mDatabase.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (!dataSnapshot.exists()) {
                    createDefaultVaccineList();
                } else {
                    vaccineList.clear();
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        Vaccine vaccine = snapshot.getValue(Vaccine.class);
                        if (vaccine != null) {
                            vaccine.setKey(snapshot.getKey());
                            vaccineList.add(vaccine);
                        }
                    }
                    adapter.notifyDataSetChanged();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(VaccinationActivity.this, "Failed to load data.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void createDefaultVaccineList() {
        Map<String, Vaccine> defaultList = new HashMap<>();
        defaultList.put(mDatabase.push().getKey(), new Vaccine("Tuberculosis", "At Birth", "Pending"));
        defaultList.put(mDatabase.push().getKey(), new Vaccine("Hepatitis B - 1st Dose", "At Birth", "Pending"));
        defaultList.put(mDatabase.push().getKey(), new Vaccine("Polio- 1st Dose", "At 2 Months", "Pending"));
        defaultList.put(mDatabase.push().getKey(), new Vaccine("Rotavirus - 1st Dose", "At 2 Months", "Pending"));
        defaultList.put(mDatabase.push().getKey(), new Vaccine("Rotavirus - 2nd Dose", "At 4 Months", "Pending"));
        defaultList.put(mDatabase.push().getKey(), new Vaccine("MMR - 1st Dose", "At 12-15 Months", "Pending"));
        defaultList.put(mDatabase.push().getKey(), new Vaccine("Chickenpox", "At 12-15 Months", "Pending"));
        defaultList.put(mDatabase.push().getKey(), new Vaccine("Hepatitis A - 1st Dose", "At 12-23 Months", "Pending"));

        mDatabase.setValue(defaultList);
    }

    private void showAddVaccineDialog() {
        LayoutInflater inflater = this.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_add_vaccine, null);


        final EditText editTextVaccineName = dialogView.findViewById(R.id.editTextVaccineName);
        final EditText editTextDueDate = dialogView.findViewById(R.id.editTextDueDate);

        new AlertDialog.Builder(this)
                .setTitle("Add New Vaccine")
                .setView(dialogView)
                .setPositiveButton("Save", (dialog, which) -> {
                    String name = editTextVaccineName.getText().toString().trim();
                    String dueDate = editTextDueDate.getText().toString().trim();

                    if (TextUtils.isEmpty(name) || TextUtils.isEmpty(dueDate)) {
                        Toast.makeText(VaccinationActivity.this, "Both fields are required.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    Vaccine newVaccine = new Vaccine(name, dueDate, "Pending");
                    mDatabase.push().setValue(newVaccine)
                            .addOnSuccessListener(aVoid -> Toast.makeText(VaccinationActivity.this, "Vaccine added.", Toast.LENGTH_SHORT).show())
                            .addOnFailureListener(e -> Toast.makeText(VaccinationActivity.this, "Failed to add vaccine.", Toast.LENGTH_SHORT).show());
                })
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .create()
                .show();
    }


    @Override
    public void onReminderClick(Vaccine vaccine) {
        final Calendar c = Calendar.getInstance();

        if (vaccine.getReminderTimestamp() > 0) {
            c.setTimeInMillis(vaccine.getReminderTimestamp());
        }

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {

                    Calendar selectedDate = Calendar.getInstance();
                    selectedDate.set(year, month, dayOfMonth);
                    long timestamp = selectedDate.getTimeInMillis();

                    mDatabase.child(vaccine.getKey()).child("reminderTimestamp").setValue(timestamp)
                            .addOnSuccessListener(aVoid -> Toast.makeText(VaccinationActivity.this, "Reminder set!", Toast.LENGTH_SHORT).show())
                            .addOnFailureListener(e -> Toast.makeText(VaccinationActivity.this, "Failed to set reminder.", Toast.LENGTH_SHORT).show());

                }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));

        datePickerDialog.show();
    }
}