package com.example.employemanagement.ui.main;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.employemanagement.R;
import com.example.employemanagement.data.database.DBHelper;
import com.example.employemanagement.data.model.Employee;
import com.example.employemanagement.ui.login.LoginActivity;
import com.example.employemanagement.ui.main.adapter.EmployeeAdapter;
import com.example.employemanagement.ui.employee.AddEditEmployeeActivity;
import com.example.employemanagement.utils.SessionManager;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

public class ViewEmployeesActivity extends AppCompatActivity implements EmployeeAdapter.OnItemClickListener {

    DBHelper db;
    SessionManager sessionManager;
    RecyclerView rv;
    EmployeeAdapter adapter;
    FloatingActionButton fab;
    SearchView searchView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Check session before allowing access
        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn() || !sessionManager.isTokenValid()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        
        setContentView(R.layout.activity_view_employees);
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
    public void onEdit(Employee e) {
        Intent i = new Intent(this, AddEditEmployeeActivity.class);
        i.putExtra("id", e.getId());
        startActivity(i);
    }

    @Override
    public void onDelete(Employee e) {
        new AlertDialog.Builder(this)
                .setTitle("Delete")
                .setMessage("Delete employee '" + e.getName() + "'?")
                .setPositiveButton("Yes", (d, w) -> {
                    db.deleteEmployee(e.getId());
                    load();
                })
                .setNegativeButton("No", null)
                .show();
    }
}

