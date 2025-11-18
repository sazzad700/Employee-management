package com.example.employemanagement.ui.home;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.employemanagement.R;
import com.example.employemanagement.data.database.DBHelper;
import com.example.employemanagement.data.model.Employee;
import com.example.employemanagement.ui.employee.adapter.EmployeeAdapter;
import com.example.employemanagement.ui.employee.AddEditEmployeeActivity;
import com.example.employemanagement.ui.employee.EmployeeDetailsActivity;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity implements EmployeeAdapter.OnItemClickListener {

    DBHelper db;
    RecyclerView rv;
    EmployeeAdapter adapter;
    FloatingActionButton fab;
    SearchView searchView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        db = new DBHelper(this);

        rv = findViewById(R.id.recyclerView);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new EmployeeAdapter(new ArrayList<>(), this);
        rv.setAdapter(adapter);

        fab = findViewById(R.id.fabAdd);
        fab.setOnClickListener(v -> startActivity(new Intent(this, AddEditEmployeeActivity.class)));

        searchView = findViewById(R.id.searchView);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
           @Override public boolean onQueryTextSubmit(String query) { adapter.filter(query); return true; }
           @Override public boolean onQueryTextChange(String newText) { adapter.filter(newText); return true; }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        load();
    }

    private void load() {
        ArrayList<Employee> list = db.getAllEmployees();
        adapter.setItems(list);
    }

    @Override
    public void onItemClick(Employee e, int cardIndex) {
        Intent intent = new Intent(this, EmployeeDetailsActivity.class);
        intent.putExtra("employee_id", e.getId());
        intent.putExtra("card_index", cardIndex);
        startActivity(intent);
    }

    @Override
    public void onEdit(Employee e) {
        Intent i = new Intent(this, AddEditEmployeeActivity.class);
        i.putExtra("id", e.getId());
        startActivity(i);
    }

    @Override
    public void onDelete(Employee e) {
        // Create custom dialog layout
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_delete_employee, null);
        
        TextView employeeName = dialogView.findViewById(R.id.employeeName);
        MaterialButton btnCancel = dialogView.findViewById(R.id.btnCancel);
        MaterialButton btnDelete = dialogView.findViewById(R.id.btnDelete);
        
        // Set employee name
        employeeName.setText(e.getName());
        
        // Create Material Alert Dialog
        MaterialAlertDialogBuilder dialogBuilder = new MaterialAlertDialogBuilder(this)
                .setView(dialogView)
                .setCancelable(true);
        
        AlertDialog dialog = dialogBuilder.create();
        
        // Setup button listeners
        btnCancel.setOnClickListener(v -> dialog.dismiss());
        
        btnDelete.setOnClickListener(v -> {
            db.deleteEmployee(e.getId());
            load();
            dialog.dismiss();
        });
        
        dialog.show();
    }
}

