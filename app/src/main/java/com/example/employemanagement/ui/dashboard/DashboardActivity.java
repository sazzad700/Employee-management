package com.example.employemanagement.ui.dashboard;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.employemanagement.R;
import com.example.employemanagement.data.database.DBHelper;
import com.example.employemanagement.data.model.Employee;
import com.example.employemanagement.ui.login.LoginActivity;
import com.example.employemanagement.ui.employee.ViewEmployeesActivity;
import com.example.employemanagement.ui.employee.EmployeeDetailsActivity;
import com.example.employemanagement.ui.employee.AddEditEmployeeActivity;
import com.example.employemanagement.ui.employee.adapter.EmployeeAdapter;
import com.example.employemanagement.utils.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

public class DashboardActivity extends AppCompatActivity implements EmployeeAdapter.OnItemClickListener {

    private DBHelper db;
    private SessionManager sessionManager;
    private TextView tvTotalEmployees;
    private TextView tvTotalSalary;
    private RecyclerView rvDepartments;
    private RecyclerView rvRecentEmployees;
    private MaterialButton btnViewEmployees;
    private MaterialButton btnLogout;
    private ExtendedFloatingActionButton fabAdd;

    private DepartmentAdapter departmentAdapter;
    private EmployeeAdapter recentEmployeeAdapter;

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
            window.setStatusBarColor(ContextCompat.getColor(this, R.color.white));
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                View decorView = window.getDecorView();
                decorView.setSystemUiVisibility(decorView.getSystemUiVisibility() | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
            }
        }
    }

    private void initializeViews() {
        tvTotalEmployees = findViewById(R.id.tvTotalEmployees);
        tvTotalSalary = findViewById(R.id.tvTotalSalary);
        rvDepartments = findViewById(R.id.rvDepartments);
        rvRecentEmployees = findViewById(R.id.rvRecentEmployees);
        btnViewEmployees = findViewById(R.id.btnViewEmployees);
        btnLogout = findViewById(R.id.btnLogout);
        fabAdd = findViewById(R.id.fabAdd);
    }

    private void setupDatabase() {
        db = new DBHelper(this);
    }

    private void setupRecyclerViews() {
        // Setup departments RecyclerView with GridLayout (2 columns)
        GridLayoutManager gridLayoutManager = new GridLayoutManager(this, 2);
        rvDepartments.setLayoutManager(gridLayoutManager);
        departmentAdapter = new DepartmentAdapter(new ArrayList<>());
        rvDepartments.setAdapter(departmentAdapter);

        // Setup recent employees RecyclerView - using same EmployeeAdapter as ViewEmployeesActivity
        rvRecentEmployees.setLayoutManager(new LinearLayoutManager(this));
        recentEmployeeAdapter = new EmployeeAdapter(new ArrayList<>(), this);
        rvRecentEmployees.setAdapter(recentEmployeeAdapter);
    }

    private void setupClickListeners() {
        btnViewEmployees.setOnClickListener(v -> {
            startActivity(new Intent(this, ViewEmployeesActivity.class));
        });

        btnLogout.setOnClickListener(v -> showLogoutDialog());
        
        fabAdd.setOnClickListener(v -> {
            startActivity(new Intent(this, AddEditEmployeeActivity.class));
        });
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
        
        // Load total salary for all employees
        double allEmployeesTotalSalary = db.getTotalSalary();
        java.text.NumberFormat currencyFormat = java.text.NumberFormat.getCurrencyInstance(java.util.Locale.US);
        String formattedSalary = currencyFormat.format(allEmployeesTotalSalary);
        tvTotalSalary.setText(formattedSalary);

        // Load employees by department with salary information
        ArrayList<String> departments = db.getAllDepartments();
        ArrayList<DepartmentData> departmentList = new ArrayList<>();
        for (String dept : departments) {
            int count = db.getEmployeeCountByDepartment(dept);
            double totalSalary = db.getTotalSalaryByDepartment(dept);
            departmentList.add(new DepartmentData(dept, count, totalSalary));
        }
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

    // EmployeeAdapter click listeners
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
            loadDashboardData();
            dialog.dismiss();
        });
        
        dialog.show();
    }
}

