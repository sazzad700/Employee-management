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

import java.util.ArrayList;
import java.util.Map;

public class DepartmentAdapter extends RecyclerView.Adapter<DepartmentAdapter.VH> {

    ArrayList<Map.Entry<String, Integer>> items;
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
        
        // Set department name in uppercase
        String deptName = entry.getKey().toUpperCase();
        holder.tvDepartmentName.setText(deptName);
        holder.tvDepartmentCount.setText(String.valueOf(entry.getValue()));
        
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

    public void setItems(ArrayList<Map.Entry<String, Integer>> list) {
        this.items = list;
        notifyDataSetChanged();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvDepartmentName, tvDepartmentCount, iconEmoji;
        FrameLayout iconContainer;
        RelativeLayout cardContent;
        
        VH(@NonNull View v) {
            super(v);
            tvDepartmentName = v.findViewById(R.id.tvDepartmentName);
            tvDepartmentCount = v.findViewById(R.id.tvDepartmentCount);
            iconContainer = v.findViewById(R.id.iconContainer);
            iconEmoji = v.findViewById(R.id.iconEmoji);
            cardContent = v.findViewById(R.id.cardContent);
        }
    }
}

