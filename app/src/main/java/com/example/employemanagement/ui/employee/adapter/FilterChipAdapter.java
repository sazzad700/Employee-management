package com.example.employemanagement.ui.employee.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.employemanagement.R;
import com.google.android.material.chip.Chip;

import java.util.ArrayList;

public class FilterChipAdapter extends RecyclerView.Adapter<FilterChipAdapter.VH> {

    private ArrayList<String> departments;
    private int selectedPosition = 0;
    private OnFilterSelectedListener listener;

    public interface OnFilterSelectedListener {
        void onFilterSelected(String department);
    }

    public FilterChipAdapter(ArrayList<String> departments, OnFilterSelectedListener listener) {
        this.departments = departments;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_filter_chip, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        String dept = position == 0 ? "All" : departments.get(position - 1);
        holder.chip.setText(dept);
        holder.chip.setChecked(position == selectedPosition);
        
        // Update background and text color based on selection
        if (position == selectedPosition) {
            holder.chip.setChipBackgroundColorResource(R.color.primary);
            holder.chip.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), android.R.color.white));
        } else {
            holder.chip.setChipBackgroundColorResource(R.color.login_accent_light);
            holder.chip.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.login_text_primary));
        }
        
        holder.chip.setOnClickListener(v -> {
            int previousPosition = selectedPosition;
            selectedPosition = position;
            notifyItemChanged(previousPosition);
            notifyItemChanged(selectedPosition);
            
            String selectedDept = position == 0 ? null : departments.get(position - 1);
            if (listener != null) {
                listener.onFilterSelected(selectedDept);
            }
        });
    }

    @Override
    public int getItemCount() {
        return departments.size() + 1; // +1 for "All" option
    }

    static class VH extends RecyclerView.ViewHolder {
        Chip chip;
        VH(@NonNull View v) {
            super(v);
            chip = v.findViewById(R.id.chipFilter);
        }
    }
}

