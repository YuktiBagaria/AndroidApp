package com.example.babyapp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class SleepAdapter extends RecyclerView.Adapter<SleepAdapter.SleepViewHolder> {

    private Context context;
    private ArrayList<SleepLog> logList;
    private OnItemClickListener listener;


    public interface OnItemClickListener {
        void onDeleteClick(SleepLog log);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }


    public SleepAdapter(Context context, ArrayList<SleepLog> logList) {
        this.context = context;
        this.logList = logList;
    }

    @NonNull
    @Override
    public SleepViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.sleep_log_item, parent, false);
        return new SleepViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SleepViewHolder holder, int position) {
        SleepLog log = logList.get(position);


        holder.textViewDuration.setText(log.getFormattedDuration());
        holder.textViewTimeRange.setText(log.getFormattedTimeRange());
        holder.textViewDate.setText(log.getFormattedDate());


        if (log.getNotes() != null && !log.getNotes().isEmpty()) {
            holder.textViewNotes.setText("Notes: " + log.getNotes());
            holder.textViewNotes.setVisibility(View.VISIBLE);
        } else {
            holder.textViewNotes.setVisibility(View.GONE);
        }


        holder.buttonDeleteLog.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteClick(log);
            }
        });
    }

    @Override
    public int getItemCount() {
        return logList.size();
    }


    public static class SleepViewHolder extends RecyclerView.ViewHolder {
        TextView textViewDuration, textViewTimeRange, textViewDate, textViewNotes;
        Button buttonDeleteLog;

        public SleepViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewDuration = itemView.findViewById(R.id.textViewDuration);
            textViewTimeRange = itemView.findViewById(R.id.textViewTimeRange);
            textViewDate = itemView.findViewById(R.id.textViewDate);
            textViewNotes = itemView.findViewById(R.id.textViewNotes);
            buttonDeleteLog = itemView.findViewById(R.id.buttonDeleteLog);
        }
    }
}