package com.example.employemanagement.ui.employee.adapter;

import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.PopupMenu;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.employemanagement.R;
import com.example.employemanagement.data.model.Employee;

import java.util.ArrayList;

public class EmployeeAdapter extends RecyclerView.Adapter<EmployeeAdapter.VH> {

    public interface OnItemClickListener {
        void onItemClick(Employee e, int cardIndex);
        void onEdit(Employee e);
        void onDelete(Employee e);
    }

    ArrayList<Employee> items;
    ArrayList<Employee> itemsAll;
    OnItemClickListener listener;
    
    private int[] cardBackgrounds = {
            R.drawable.card_light_blue_bg,
            R.drawable.card_green_bg,
            R.drawable.card_purple_bg,
            R.drawable.card_orange_bg,
            R.drawable.card_blue_bg
    };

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
        
        // Apply different card background based on position (matching dashboard style)
        int index = position % cardBackgrounds.length;
        Drawable cardBg = ContextCompat.getDrawable(holder.itemView.getContext(), cardBackgrounds[index]);
        holder.cardContent.setBackground(cardBg);
        
        // Setup card click listener to open details page
        holder.cardContent.setOnClickListener(v -> {
            if (listener != null) {
                int cardIndex = position % cardBackgrounds.length;
                listener.onItemClick(e, cardIndex);
            }
        });
        
        // Setup 3-dot menu button (stop propagation)
        holder.menuButton.setOnClickListener(v -> {
            v.setClickable(true);
            PopupMenu popupMenu = new PopupMenu(v.getContext(), v);
            popupMenu.getMenu().add(0, 1, 0, "Edit");
            popupMenu.getMenu().add(0, 2, 0, "Delete");
            
            popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                @Override
                public boolean onMenuItemClick(MenuItem item) {
                    if (item.getItemId() == 1) {
                        listener.onEdit(e);
                        return true;
                    } else if (item.getItemId() == 2) {
                        listener.onDelete(e);
                        return true;
                    }
                    return false;
                }
            });
            
            popupMenu.show();
        });
    }

    @Override
    public int getItemCount() { return items.size(); }

    public void setItems(ArrayList<Employee> list) {
        this.items = list;
        this.itemsAll = new ArrayList<>(list);
        notifyDataSetChanged();
    }

    public void filter(String q) {
        filter(q, null);
    }

    public void filter(String q, String department) {
        q = q != null ? q.toLowerCase().trim() : "";
        ArrayList<Employee> filtered = new ArrayList<>();
        
        for (Employee e : itemsAll) {
            // Check search query
            boolean matchesSearch = q.isEmpty() || 
                (e.getName() != null && e.getName().toLowerCase().contains(q)) ||
                (e.getEmployeeId() != null && e.getEmployeeId().toLowerCase().contains(q)) ||
                (e.getDepartment() != null && e.getDepartment().toLowerCase().contains(q)) ||
                (e.getEmail() != null && e.getEmail().toLowerCase().contains(q));
            
            // Check department filter
            boolean matchesDepartment = department == null || 
                (e.getDepartment() != null && e.getDepartment().equals(department));
            
            if (matchesSearch && matchesDepartment) {
                filtered.add(e);
            }
        }
        
        items = filtered;
        notifyDataSetChanged();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvName, tvEmpId, tvDept, tvEmail;
        ImageButton menuButton;
        RelativeLayout cardContent;
        
        VH(@NonNull View v) {
            super(v);
            tvName = v.findViewById(R.id.tvName);
            tvEmpId = v.findViewById(R.id.tvEmpId);
            tvDept = v.findViewById(R.id.tvDept);
            tvEmail = v.findViewById(R.id.tvEmail);
            menuButton = v.findViewById(R.id.menuButton);
            cardContent = v.findViewById(R.id.cardContent);
        }
    }
}

