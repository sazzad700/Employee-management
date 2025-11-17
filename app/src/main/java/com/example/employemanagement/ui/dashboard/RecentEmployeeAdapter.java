package com.example.employemanagement.ui.dashboard;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.employemanagement.R;
import com.example.employemanagement.data.model.Employee;

import java.util.ArrayList;

public class RecentEmployeeAdapter extends RecyclerView.Adapter<RecentEmployeeAdapter.VH> {

    ArrayList<Employee> items;

    public RecentEmployeeAdapter(ArrayList<Employee> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_recent_employee, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Employee e = items.get(position);
        holder.tvName.setText(e.getName());
        holder.tvEmpId.setText(e.getEmployeeId());
        holder.tvDept.setText(e.getDepartment());
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public void setItems(ArrayList<Employee> list) {
        this.items = list;
        notifyDataSetChanged();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvName, tvEmpId, tvDept;
        VH(@NonNull View v) {
            super(v);
            tvName = v.findViewById(R.id.tvName);
            tvEmpId = v.findViewById(R.id.tvEmpId);
            tvDept = v.findViewById(R.id.tvDept);
        }
    }
}

