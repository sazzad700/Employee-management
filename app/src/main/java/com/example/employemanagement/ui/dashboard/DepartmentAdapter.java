package com.example.employemanagement.ui.dashboard;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.employemanagement.R;

import java.util.ArrayList;
import java.util.Map;

public class DepartmentAdapter extends RecyclerView.Adapter<DepartmentAdapter.VH> {

    ArrayList<Map.Entry<String, Integer>> items;

    public DepartmentAdapter(ArrayList<Map.Entry<String, Integer>> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_department_card, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Map.Entry<String, Integer> entry = items.get(position);
        holder.tvDepartmentName.setText(entry.getKey());
        holder.tvDepartmentCount.setText(String.valueOf(entry.getValue()));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public void setItems(ArrayList<Map.Entry<String, Integer>> list) {
        this.items = list;
        notifyDataSetChanged();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvDepartmentName, tvDepartmentCount;
        VH(@NonNull View v) {
            super(v);
            tvDepartmentName = v.findViewById(R.id.tvDepartmentName);
            tvDepartmentCount = v.findViewById(R.id.tvDepartmentCount);
        }
    }
}

