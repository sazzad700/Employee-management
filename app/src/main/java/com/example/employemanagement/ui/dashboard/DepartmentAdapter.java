package com.example.employemanagement.ui.dashboard;

import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.employemanagement.R;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

public class DepartmentAdapter extends RecyclerView.Adapter<DepartmentAdapter.VH> {

    ArrayList<DepartmentData> items;
    private int[] cardBackgrounds = {
            R.drawable.card_orange_bg,
            R.drawable.card_green_bg,
            R.drawable.card_purple_bg,
            R.drawable.card_blue_bg,
            R.drawable.card_light_blue_bg
    };
    
    private String[] departmentIcons = {
            "💼", "👨‍💻", "🏭", "📊", "🔧"
    };

    public DepartmentAdapter(ArrayList<DepartmentData> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_department_card, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        DepartmentData data = items.get(position);
        
        // Set department name in uppercase
        String deptName = data.getDepartmentName().toUpperCase();
        holder.tvDepartmentName.setText(deptName);
        holder.tvDepartmentCount.setText(String.valueOf(data.getEmployeeCount()));
        
        // Format and display salary
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(Locale.US);
        String formattedSalary = currencyFormat.format(data.getTotalSalary());
        holder.tvDepartmentSalaryText.setText(formattedSalary);
        
        // Apply different card background and emoji based on position
        int index = position % cardBackgrounds.length;
        Drawable cardBg = ContextCompat.getDrawable(holder.itemView.getContext(), cardBackgrounds[index]);
        holder.cardContent.setBackground(cardBg);
        holder.iconEmoji.setText(departmentIcons[index]);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public void setItems(ArrayList<DepartmentData> list) {
        this.items = list;
        notifyDataSetChanged();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvDepartmentName, tvDepartmentCount, tvDepartmentSalaryText, iconEmoji;
        FrameLayout iconContainer;
        RelativeLayout cardContent;
        
        VH(@NonNull View v) {
            super(v);
            tvDepartmentName = v.findViewById(R.id.tvDepartmentName);
            tvDepartmentCount = v.findViewById(R.id.tvDepartmentCount);
            tvDepartmentSalaryText = v.findViewById(R.id.tvDepartmentSalaryText);
            iconContainer = v.findViewById(R.id.iconContainer);
            iconEmoji = v.findViewById(R.id.iconEmoji);
            cardContent = v.findViewById(R.id.cardContent);
        }
    }
}

