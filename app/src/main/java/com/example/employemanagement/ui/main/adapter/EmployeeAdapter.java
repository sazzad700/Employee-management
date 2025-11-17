package com.example.employemanagement.ui.main.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.employemanagement.R;
import com.example.employemanagement.data.model.Employee;

import java.util.ArrayList;

public class EmployeeAdapter extends RecyclerView.Adapter<EmployeeAdapter.VH> {

    public interface OnItemClickListener {
        void onEdit(Employee e);
        void onDelete(Employee e);
    }

    ArrayList<Employee> items;
    ArrayList<Employee> itemsAll;
    OnItemClickListener listener;

    public EmployeeAdapter(ArrayList<Employee> items, OnItemClickListener listener) {
        this.items = items;
        this.listener = listener;
        this.itemsAll = new ArrayList<>(items);
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_employee, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Employee e = items.get(position);
        holder.tvName.setText(e.getName());
        holder.tvEmpId.setText(e.getEmployeeId());
        holder.tvDept.setText(e.getDepartment());
        holder.tvEmail.setText(e.getEmail());
        holder.btnEdit.setOnClickListener(v -> listener.onEdit(e));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(e));
    }

    @Override
    public int getItemCount() { return items.size(); }

    public void setItems(ArrayList<Employee> list) {
        this.items = list;
        this.itemsAll = new ArrayList<>(list);
        notifyDataSetChanged();
    }

    public void filter(String q) {
        q = q.toLowerCase().trim();
        if (q.isEmpty()) {
            items = new ArrayList<>(itemsAll);
        } else {
            ArrayList<Employee> f = new ArrayList<>();
            for (Employee e : itemsAll) {
                if ((e.getName()!=null && e.getName().toLowerCase().contains(q)) ||
                    (e.getEmployeeId()!=null && e.getEmployeeId().toLowerCase().contains(q)) ||
                    (e.getDepartment()!=null && e.getDepartment().toLowerCase().contains(q))) {
                    f.add(e);
                }
            }
            items = f;
        }
        notifyDataSetChanged();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvName, tvEmpId, tvDept, tvEmail;
        ImageButton btnEdit, btnDelete;
        VH(@NonNull View v) {
            super(v);
            tvName = v.findViewById(R.id.tvName);
            tvEmpId = v.findViewById(R.id.tvEmpId);
            tvDept = v.findViewById(R.id.tvDept);
            tvEmail = v.findViewById(R.id.tvEmail);
            btnEdit = v.findViewById(R.id.btnEdit);
            btnDelete = v.findViewById(R.id.btnDelete);
        }
    }
}

