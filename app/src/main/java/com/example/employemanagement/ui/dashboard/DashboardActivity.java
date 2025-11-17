package com.example.employemanagement.ui.dashboard;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.employemanagement.R;
import com.example.employemanagement.data.database.DBHelper;
import com.example.employemanagement.data.model.Employee;
import com.example.employemanagement.ui.employee.AddEditEmployeeActivity;
import com.example.employemanagement.ui.login.LoginActivity;
import com.example.employemanagement.ui.main.ViewEmployeesActivity;
import com.example.employemanagement.utils.SessionManager;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

public class DashboardActivity extends AppCompatActivity {

    private DBHelper db;
    private SessionManager sessionManager;
    private TextView tvTotalEmployees;
    private RecyclerView rvDepartments;
    private RecyclerView rvRecentEmployees;
    private MaterialButton btnAddEmployee;
    private MaterialButton btnViewEmployees;
    private MaterialButton btnLogout;

    private DepartmentAdapter departmentAdapter;
    private RecentEmployeeAdapter recentEmployeeAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Initialize SessionManager
        sessionManager = new SessionManager(this);
        
        // Check if user is logged in, if not redirect to login
        if (!sessionManager.isLoggedIn() || !sessionManager.isTokenValid()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        
        setContentView(R.layout.activity_dashboard);

        setupStatusBar();
        initializeViews();
        setupDatabase();
        setupRecyclerViews();
        setupClickListeners();
        loadDashboardData();
    }

    private void setupStatusBar() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = getWindow();
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(ContextCompat.getColor(this, R.color.primary));
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                View decorView = window.getDecorView();
                decorView.setSystemUiVisibility(decorView.getSystemUiVisibility() & ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
            }
        }
    }

    private void initializeViews() {
        tvTotalEmployees = findViewById(R.id.tvTotalEmployees);
        rvDepartments = findViewById(R.id.rvDepartments);
        rvRecentEmployees = findViewById(R.id.rvRecentEmployees);
        btnAddEmployee = findViewById(R.id.btnAddEmployee);
        btnViewEmployees = findViewById(R.id.btnViewEmployees);
        btnLogout = findViewById(R.id.btnLogout);
    }

    private void setupDatabase() {
        db = new DBHelper(this);
    }

    private void setupRecyclerViews() {
        // Setup departments RecyclerView
        rvDepartments.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        departmentAdapter = new DepartmentAdapter(new ArrayList<>());
        rvDepartments.setAdapter(departmentAdapter);

        // Setup recent employees RecyclerView
        rvRecentEmployees.setLayoutManager(new LinearLayoutManager(this));
        recentEmployeeAdapter = new RecentEmployeeAdapter(new ArrayList<>());
        rvRecentEmployees.setAdapter(recentEmployeeAdapter);
    }

    private void setupClickListeners() {
        btnAddEmployee.setOnClickListener(v -> {
            startActivity(new Intent(this, AddEditEmployeeActivity.class));
        });

        btnViewEmployees.setOnClickListener(v -> {
            startActivity(new Intent(this, ViewEmployeesActivity.class));
        });

        btnLogout.setOnClickListener(v -> showLogoutDialog());
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    // Clear session token and logout
                    sessionManager.logout();
                    
                    // Navigate to login and clear activity stack
                    Intent intent = new Intent(this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("No", null)
                .show();
    }

    private void loadDashboardData() {
        // Load total employees count
        int totalCount = db.getTotalEmployeeCount();
        tvTotalEmployees.setText(String.valueOf(totalCount));

        // Load employees by department
        ArrayList<String> departments = db.getAllDepartments();
        LinkedHashMap<String, Integer> departmentMap = new LinkedHashMap<>();
        for (String dept : departments) {
            int count = db.getEmployeeCountByDepartment(dept);
            departmentMap.put(dept, count);
        }
        ArrayList<Map.Entry<String, Integer>> departmentList = new ArrayList<>(departmentMap.entrySet());
        departmentAdapter.setItems(departmentList);

        // Load recently added employees (last 5)
        ArrayList<Employee> recentEmployees = db.getRecentlyAddedEmployees(5);
        recentEmployeeAdapter.setItems(recentEmployees);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh data when returning to dashboard
        loadDashboardData();
    }
}

