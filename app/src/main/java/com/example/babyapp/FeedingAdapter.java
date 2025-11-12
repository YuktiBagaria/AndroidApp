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

public class FeedingAdapter extends RecyclerView.Adapter<FeedingAdapter.FeedingViewHolder> {

    private Context context;
    private ArrayList<FeedingLog> logList;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onDeleteClick(FeedingLog log);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public FeedingAdapter(Context context, ArrayList<FeedingLog> logList) {
        this.context = context;
        this.logList = logList;
    }

    @NonNull
    @Override
    public FeedingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.feeding_log_item, parent, false);
        return new FeedingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FeedingViewHolder holder, int position) {
        FeedingLog log = logList.get(position);

        holder.textViewDateTime.setText(log.getFormattedDateTime());
        holder.textViewTypeAmount.setText(log.getType() + " - " + log.getAmount() + " units");

        if (log.getNotes() != null && !log.getNotes().isEmpty()) {
            holder.textViewNotes.setText("Notes: " + log.getNotes());
            holder.textViewNotes.setVisibility(View.VISIBLE);
        } else {
            holder.textViewNotes.setVisibility(View.GONE);
        }

        holder.buttonDeleteLog.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) {
                    listener.onDeleteClick(log);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return logList.size();
    }

    public static class FeedingViewHolder extends RecyclerView.ViewHolder {
        TextView textViewDateTime, textViewTypeAmount, textViewNotes;
        Button buttonDeleteLog;

        public FeedingViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewDateTime = itemView.findViewById(R.id.textViewDateTime);
            textViewTypeAmount = itemView.findViewById(R.id.textViewTypeAmount);
            textViewNotes = itemView.findViewById(R.id.textViewNotes);
            buttonDeleteLog = itemView.findViewById(R.id.buttonDeleteLog);
        }
    }
}