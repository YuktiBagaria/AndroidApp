package com.example.babyapp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DatabaseReference;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class VaccineAdapter extends RecyclerView.Adapter<VaccineAdapter.VaccineViewHolder> {

    private Context context;
    private ArrayList<Vaccine> vaccineList;
    private OnReminderClickListener listener;
    private DatabaseReference databaseReference;


    public interface OnReminderClickListener {
        void onReminderClick(Vaccine vaccine);
    }

    public VaccineAdapter(Context context, ArrayList<Vaccine> vaccineList, DatabaseReference databaseReference, OnReminderClickListener listener) {
        this.context = context;
        this.vaccineList = vaccineList;
        this.databaseReference = databaseReference;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VaccineViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.vaccine_item, parent, false);
        return new VaccineViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VaccineViewHolder holder, int position) {
        Vaccine vaccine = vaccineList.get(position);

        holder.textViewName.setText(vaccine.getName());
        holder.textViewDueDate.setText("Due: " + vaccine.getDueDate());


        ArrayAdapter<CharSequence> statusAdapter = ArrayAdapter.createFromResource(context,
                R.array.vaccine_status, android.R.layout.simple_spinner_item);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        holder.spinnerStatus.setAdapter(statusAdapter);

        if (vaccine.getStatus().equals("Done")) {
            holder.spinnerStatus.setSelection(1);
        } else {
            holder.spinnerStatus.setSelection(0);
        }

        holder.spinnerStatus.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                String newStatus = parent.getItemAtPosition(pos).toString();


                if (!newStatus.equals(vaccine.getStatus())) {

                    databaseReference.child(vaccine.getKey()).child("status").setValue(newStatus)
                            .addOnSuccessListener(aVoid -> {
                                vaccine.setStatus(newStatus); // Update local model
                                Toast.makeText(context, "Status updated", Toast.LENGTH_SHORT).show();
                            })
                            .addOnFailureListener(e -> Toast.makeText(context, "Failed to update status", Toast.LENGTH_SHORT).show());
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });


        if (vaccine.getReminderTimestamp() > 0) {
            String formattedDate = new SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
                    .format(new Date(vaccine.getReminderTimestamp()));
            holder.buttonReminder.setText("Reminder set: " + formattedDate);
        } else {
            holder.buttonReminder.setText("Set Reminder Date");
        }

        // Set listener for the reminder button
        holder.buttonReminder.setOnClickListener(v -> {
            if (listener != null) {
                listener.onReminderClick(vaccine);
            }
        });
    }

    @Override
    public int getItemCount() {
        return vaccineList.size();
    }

    public static class VaccineViewHolder extends RecyclerView.ViewHolder {
        TextView textViewName, textViewDueDate;
        Spinner spinnerStatus;
        Button buttonReminder;

        public VaccineViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewName = itemView.findViewById(R.id.textViewVaccineName);
            textViewDueDate = itemView.findViewById(R.id.textViewVaccineDueDate);
            spinnerStatus = itemView.findViewById(R.id.spinnerVaccineStatus);
            buttonReminder = itemView.findViewById(R.id.buttonSetReminder);
        }
    }
}