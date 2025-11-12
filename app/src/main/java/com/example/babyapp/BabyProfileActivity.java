package com.example.babyapp;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
// import android.widget.ImageButton; // This import is no longer needed
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.Calendar;

public class BabyProfileActivity extends AppCompatActivity {

    private static final String TAG = "BabyProfileActivity";


    private EditText editTextName;
    private TextView textViewBirthday;
    private RadioGroup radioGroupGender;
    private Button buttonSaveProfile;
    private Button buttonBack;


    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;
    private FirebaseUser currentUser;
    private String currentUserId;


    private int mYear, mMonth, mDay;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_baby_profile);


        mAuth = FirebaseAuth.getInstance();
        currentUser = mAuth.getCurrentUser();

        if (currentUser == null) {
            Toast.makeText(this, "You are not logged in.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        currentUserId = currentUser.getUid();

        mDatabase = FirebaseDatabase.getInstance().getReference("users").child(currentUserId);


        try {
            editTextName = findViewById(R.id.editTextName);
            textViewBirthday = findViewById(R.id.textViewBirthday);
            radioGroupGender = findViewById(R.id.radioGroupGender);
            buttonSaveProfile = findViewById(R.id.buttonSaveProfile);
            buttonBack = findViewById(R.id.buttonBack);

            if (textViewBirthday == null || buttonSaveProfile == null || editTextName == null || buttonBack == null) {
                Toast.makeText(this, "Error: Layout file is broken.", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }


        } catch (Exception e) {
            Toast.makeText(this, "A critical layout error occurred.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }


        textViewBirthday.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePickerDialog();
            }
        });


        buttonSaveProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveProfile();
            }
        });

        buttonBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });


        loadProfile();
    }

    private void showDatePickerDialog() {
        final Calendar c = Calendar.getInstance();
        mYear = c.get(Calendar.YEAR);
        mMonth = c.get(Calendar.MONTH);
        mDay = c.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                        String selectedDate = dayOfMonth + "/" + (monthOfYear + 1) + "/" + year;
                        textViewBirthday.setText(selectedDate);
                    }
                }, mYear, mMonth, mDay);

        datePickerDialog.show();
    }


    private void saveProfile() {
        String name = editTextName.getText().toString().trim();
        String birthday = textViewBirthday.getText().toString().trim();

        int selectedGenderId = radioGroupGender.getCheckedRadioButtonId();
        String gender = "";
        if (selectedGenderId != -1) {
            RadioButton selectedRadioButton = findViewById(selectedGenderId);
            gender = selectedRadioButton.getText().toString();
        }

        if (TextUtils.isEmpty(name)) {
            editTextName.setError("Name is required.");
            return;
        }
        if (TextUtils.isEmpty(birthday) || birthday.equals("Select Date")) {
            Toast.makeText(this, "Please select a birthday.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (TextUtils.isEmpty(gender)) {
            Toast.makeText(this, "Please select a gender.", Toast.LENGTH_SHORT).show();
            return;
        }

        BabyProfile profile = new BabyProfile(name, birthday, gender);

        mDatabase.child("babyProfile").setValue(profile)
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {
                            Toast.makeText(BabyProfileActivity.this, "Profile saved.", Toast.LENGTH_SHORT).show();
                            finish(); // This returns to MainActivity
                        } else {
                            Toast.makeText(BabyProfileActivity.this, "Failed to save profile.", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }


    private void loadProfile() {
        Log.d(TAG, "Attempting to load profile...");
        mDatabase.child("babyProfile").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    try {
                        BabyProfile profile = dataSnapshot.getValue(BabyProfile.class);

                        if (profile != null) {
                            editTextName.setText(profile.getName());
                            textViewBirthday.setText(profile.getBirthday());

                            if ("Boy".equals(profile.getGender())) {
                                radioGroupGender.check(R.id.radioButtonBoy);
                            } else if ("Girl".equals(profile.getGender())) {
                                radioGroupGender.check(R.id.radioButtonGirl);
                            } else {
                                radioGroupGender.check(R.id.radioButtonOther);
                            }
                        } else {
                            Log.w(TAG, "Profile data was null after parsing.");
                        }
                    } catch (Exception e) {
                        Toast.makeText(BabyProfileActivity.this, "Error reading profile data.", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(BabyProfileActivity.this, "No profile found. Please create one.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

                Toast.makeText(BabyProfileActivity.this, "Failed to load profile.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}