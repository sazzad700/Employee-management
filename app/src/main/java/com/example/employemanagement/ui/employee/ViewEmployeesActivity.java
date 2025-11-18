package com.example.employemanagement.ui.employee;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import android.text.Editable;
import android.text.TextWatcher;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.PopupMenu;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.employemanagement.R;
import com.example.employemanagement.data.database.DBHelper;
import com.example.employemanagement.data.model.Employee;
import com.example.employemanagement.ui.login.LoginActivity;
import com.example.employemanagement.ui.employee.adapter.EmployeeAdapter;
import com.example.employemanagement.ui.employee.adapter.FilterChipAdapter;
import com.example.employemanagement.ui.employee.AddEditEmployeeActivity;
import com.example.employemanagement.utils.SessionManager;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;

public class ViewEmployeesActivity extends AppCompatActivity implements EmployeeAdapter.OnItemClickListener, FilterChipAdapter.OnFilterSelectedListener {

    private DBHelper db;
    private SessionManager sessionManager;
    private RecyclerView rv;
    private RecyclerView rvFilters;
    private EmployeeAdapter adapter;
    private FilterChipAdapter filterAdapter;
    private ExtendedFloatingActionButton fabAdd;
    private TextInputEditText searchView;
    private TextInputLayout searchInputLayout;
    private ImageView ivBack;
    private TextView tvEmployeeCount;
    private androidx.core.widget.NestedScrollView nestedScrollView;
    
    private String currentSearchQuery = "";
    private String currentFilterDepartment = null;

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

        initializeViews();
        setupRecyclerViews();
        setupClickListeners();
        loadData();
    }

    private void initializeViews() {
        rv = findViewById(R.id.recyclerView);
        rvFilters = findViewById(R.id.rvFilters);
        fabAdd = findViewById(R.id.fabAdd);
        searchView = findViewById(R.id.searchView);
        searchInputLayout = findViewById(R.id.searchInputLayout);
        ivBack = findViewById(R.id.ivBack);
        tvEmployeeCount = findViewById(R.id.tvEmployeeCount);
        nestedScrollView = findViewById(R.id.nestedScrollView);
    }

    private void setupRecyclerViews() {
        // Setup employee list RecyclerView
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new EmployeeAdapter(new ArrayList<>(), this);
        rv.setAdapter(adapter);

        // Setup filter chips RecyclerView
        rvFilters.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        ArrayList<String> departments = db.getAllDepartments();
        filterAdapter = new FilterChipAdapter(departments, this);
        rvFilters.setAdapter(filterAdapter);
    }

    private void setupClickListeners() {
        ivBack.setOnClickListener(v -> finish());
        
        fabAdd.setOnClickListener(v -> startActivity(new Intent(this, AddEditEmployeeActivity.class)));

        // Scroll to top when search box is clicked
        searchView.setOnClickListener(v -> {
            if (nestedScrollView != null) {
                nestedScrollView.smoothScrollTo(0, 0);
            }
        });
        
        // Also scroll to top when clicking on the TextInputLayout
        searchInputLayout.setOnClickListener(v -> {
            if (nestedScrollView != null) {
                nestedScrollView.smoothScrollTo(0, 0);
            }
            searchView.requestFocus();
        });

        searchView.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentSearchQuery = s.toString();
                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void loadData() {
        ArrayList<Employee> list = db.getAllEmployees();
        adapter.setItems(list);
        updateEmployeeCount();
    }

    private void applyFilters() {
        adapter.filter(currentSearchQuery, currentFilterDepartment);
        updateEmployeeCount();
    }

    private void updateEmployeeCount() {
        int count = adapter.getItemCount();
        String countText = count + (count == 1 ? " employee" : " employees");
        tvEmployeeCount.setText(countText);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
        // Refresh filter chips in case departments changed
        ArrayList<String> departments = db.getAllDepartments();
        filterAdapter = new FilterChipAdapter(departments, this);
        rvFilters.setAdapter(filterAdapter);
    }

    @Override
    public void onFilterSelected(String department) {
        currentFilterDepartment = department;
        applyFilters();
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
            loadData();
            // Refresh filter chips
            ArrayList<String> departments = db.getAllDepartments();
            filterAdapter = new FilterChipAdapter(departments, this);
            rvFilters.setAdapter(filterAdapter);
            dialog.dismiss();
        });
        
        dialog.show();
    }
}

