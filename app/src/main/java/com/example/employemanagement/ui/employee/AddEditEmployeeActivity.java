package com.example.employemanagement.ui.employee;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.MaterialAutoCompleteTextView;

import com.example.employemanagement.R;
import com.example.employemanagement.data.database.DBHelper;
import com.example.employemanagement.data.model.Employee;
import com.example.employemanagement.ui.login.LoginActivity;
import com.example.employemanagement.utils.SessionManager;

public class AddEditEmployeeActivity extends AppCompatActivity {

    EditText etName, etEmpId, etPhone, etEmail, etAddress, etDob, etSalary;
    MaterialAutoCompleteTextView etDept;
    Spinner spinnerGender;
    com.google.android.material.button.MaterialButton btnSave;
    DBHelper db;
    SessionManager sessionManager;
    int editingId = -1;

    private TextView titleText;
    private ImageView ivBack;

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
        
        setContentView(R.layout.activity_add_edit);
        
        // Initialize views
        titleText = findViewById(R.id.titleText);
        ivBack = findViewById(R.id.ivBack);
        
        // Setup back button
        ivBack.setOnClickListener(v -> finish());

        db = new DBHelper(this);
        etName = findViewById(R.id.etName);
        etEmpId = findViewById(R.id.etEmpId);
        etDept = findViewById(R.id.etDept);
        etPhone = findViewById(R.id.etPhone);
        etEmail = findViewById(R.id.etEmail);
        etAddress = findViewById(R.id.etAddress);
        etDob = findViewById(R.id.etDob);
        etSalary = findViewById(R.id.etSalary);
        spinnerGender = findViewById(R.id.spinnerGender);
        btnSave = findViewById(R.id.btnSave);

        // Setup Gender Spinner
        String[] genders = {"Male", "Female", "Other"};
        ArrayAdapter<String> genderAdapter = new ArrayAdapter<>(this, R.layout.spinner_item_custom, genders);
        genderAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item_custom);
        spinnerGender.setAdapter(genderAdapter);

        // Setup Department Dropdown with common departments
        java.util.ArrayList<String> departmentList = new java.util.ArrayList<>();
        
        // Add common departments
        String[] commonDepartments = {
            "Software",
            "HR",
            "Manager",
            "Intern",
            "Marketing",
            "Sales",
            "Finance",
            "IT",
            "Operations",
            "Engineering",
            "Design",
            "Support"
        };
        
        // Add common departments to list
        for (String dept : commonDepartments) {
            departmentList.add(dept);
        }
        
        // Add existing departments from database (if any)
        java.util.ArrayList<String> existingDepartments = db.getAllDepartments();
        for (String dept : existingDepartments) {
            if (dept != null && !dept.isEmpty() && !departmentList.contains(dept)) {
                departmentList.add(dept);
            }
        }
        
        // Sort the list alphabetically
        java.util.Collections.sort(departmentList);
        
        ArrayAdapter<String> departmentAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, departmentList);
        etDept.setAdapter(departmentAdapter);
        etDept.setThreshold(1); // Show suggestions after typing 1 character

        if (getIntent() != null && getIntent().hasExtra("id")) {
            editingId = getIntent().getIntExtra("id", -1);
            if (titleText != null) {
                titleText.setText("Edit Employee");
            }
            if (btnSave != null) {
                btnSave.setText("Update");
            }
            Employee e = db.getEmployee(editingId);
            if (e != null) {
                etName.setText(e.getName());
                etEmpId.setText(e.getEmployeeId());
                etDept.setText(e.getDepartment());
                etPhone.setText(e.getPhone());
                etEmail.setText(e.getEmail());
                etAddress.setText(e.getAddress());
                etDob.setText(e.getDob());
                etSalary.setText(String.valueOf(e.getSalary()));
                if (e.getGender() != null) {
                    int pos = 0;
                    for (int i = 0; i < genders.length; i++) if (genders[i].equalsIgnoreCase(e.getGender())) pos = i;
                    spinnerGender.setSelection(pos);
                }
            }
        } else {
            if (titleText != null) {
                titleText.setText("Add Employee");
            }
            if (btnSave != null) {
                btnSave.setText("Save");
            }
        }

        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String empid = etEmpId.getText().toString().trim();
            String dept = etDept.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String address = etAddress.getText().toString().trim();
            String dob = etDob.getText().toString().trim();
            String gender = spinnerGender.getSelectedItem().toString();
            String salaryStr = etSalary.getText().toString().trim();

            if (TextUtils.isEmpty(name) || TextUtils.isEmpty(empid)) {
                Toast.makeText(this, "Name and Employee ID are required", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!TextUtils.isEmpty(email) && !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(this, "Invalid email", Toast.LENGTH_SHORT).show();
                return;
            }
            double salary = 0;
            if (!TextUtils.isEmpty(salaryStr)) {
                try {
                    salary = Double.parseDouble(salaryStr);
                    if (salary < 0) { Toast.makeText(this, "Salary can't be negative", Toast.LENGTH_SHORT).show(); return; }
                } catch (NumberFormatException ex) {
                    Toast.makeText(this, "Invalid salary", Toast.LENGTH_SHORT).show();
                    return;
                }
            }

            if (editingId == -1) {
                long id = db.addEmployee(name, empid, dept, phone, email, address, dob, gender, salary);
                if (id > 0) {
                    Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Error saving", Toast.LENGTH_SHORT).show();
                }
            } else {
                boolean ok = db.updateEmployee(editingId, name, empid, dept, phone, email, address, dob, gender, salary);
                if (ok) {
                    Toast.makeText(this, "Updated", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Error updating", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}

