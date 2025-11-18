package com.example.employemanagement.ui.employee;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.employemanagement.R;
import com.example.employemanagement.data.database.DBHelper;
import com.example.employemanagement.data.model.Employee;
import com.example.employemanagement.ui.employee.AddEditEmployeeActivity;
import com.example.employemanagement.ui.login.LoginActivity;
import com.example.employemanagement.utils.SessionManager;

import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class EmployeeDetailsActivity extends AppCompatActivity {

    private DBHelper db;
    private SessionManager sessionManager;
    private Employee employee;
    private int employeeId;
    private int cardIndex = 0;

    private ImageView ivBack, ivEditProfile;
    private TextView tvTitle, tvEmployeeName, tvEmployeeId, tvProfileInitial;
    private View profileHeaderSection;
    
    // Personal Information
    private View ageContainer, dobContainer, genderContainer;
    private TextView tvAge, tvDob, tvGender;
    
    // Contact Information
    private View emailContainer, phoneContainer;
    private TextView tvEmail, tvPhone;
    
    // Work Information
    private View departmentContainer, salaryContainer;
    private TextView tvDepartment, tvSalary;
    
    // Address
    private View addressContainer;
    private TextView tvAddress;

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
        
        setContentView(R.layout.activity_employee_details);
        db = new DBHelper(this);

        // Get employee ID and card index from intent
        if (getIntent() != null && getIntent().hasExtra("employee_id")) {
            employeeId = getIntent().getIntExtra("employee_id", -1);
            cardIndex = getIntent().getIntExtra("card_index", 0);
        } else {
            finish();
            return;
        }

        initializeViews();
        setupClickListeners();
        loadEmployeeDetails();
    }

    private void initializeViews() {
        ivBack = findViewById(R.id.ivBack);
        tvTitle = findViewById(R.id.tvTitle);
        tvEmployeeName = findViewById(R.id.tvEmployeeName);
        tvEmployeeId = findViewById(R.id.tvEmployeeId);
        tvProfileInitial = findViewById(R.id.tvProfileInitial);
        ivEditProfile = findViewById(R.id.ivEditProfile);
        profileHeaderSection = findViewById(R.id.profileHeaderSection);
        
        // Personal Information
        ageContainer = findViewById(R.id.ageContainer);
        dobContainer = findViewById(R.id.dobContainer);
        genderContainer = findViewById(R.id.genderContainer);
        tvAge = findViewById(R.id.tvAge);
        tvDob = findViewById(R.id.tvDob);
        tvGender = findViewById(R.id.tvGender);
        
        // Contact Information
        emailContainer = findViewById(R.id.emailContainer);
        phoneContainer = findViewById(R.id.phoneContainer);
        tvEmail = findViewById(R.id.tvEmail);
        tvPhone = findViewById(R.id.tvPhone);
        
        // Work Information
        departmentContainer = findViewById(R.id.departmentContainer);
        salaryContainer = findViewById(R.id.salaryContainer);
        tvDepartment = findViewById(R.id.tvDepartment);
        tvSalary = findViewById(R.id.tvSalary);
        
        // Address
        addressContainer = findViewById(R.id.addressContainer);
        tvAddress = findViewById(R.id.tvAddress);
    }

    private void setupClickListeners() {
        ivBack.setOnClickListener(v -> finish());

        ivEditProfile.setOnClickListener(v -> {
            if (employee != null) {
                Intent intent = new Intent(this, AddEditEmployeeActivity.class);
                intent.putExtra("id", employee.getId());
                startActivity(intent);
            }
        });
    }

    private void loadEmployeeDetails() {
        employee = db.getEmployee(employeeId);
        if (employee != null) {
            applyCardGradient();
            displayEmployeeDetails();
        } else {
            finish();
        }
    }

    private void applyCardGradient() {
        int[] gradientDrawables = {
            R.drawable.profile_gradient_light_blue,
            R.drawable.profile_gradient_green,
            R.drawable.profile_gradient_purple,
            R.drawable.profile_gradient_orange,
            R.drawable.profile_gradient_blue
        };

        // Ensure cardIndex is within bounds
        int index = cardIndex % gradientDrawables.length;
        if (profileHeaderSection != null) {
            profileHeaderSection.setBackgroundResource(gradientDrawables[index]);
        }
    }

    private void displayEmployeeDetails() {
        // Employee Name
        if (employee.getName() != null && !employee.getName().isEmpty()) {
            tvEmployeeName.setText(employee.getName());
        } else {
            tvEmployeeName.setText("Employee");
        }

        // Employee ID
        if (employee.getEmployeeId() != null && !employee.getEmployeeId().isEmpty()) {
            tvEmployeeId.setText(employee.getEmployeeId());
            tvEmployeeId.setVisibility(View.VISIBLE);
        } else {
            tvEmployeeId.setVisibility(View.GONE);
        }

        // Profile Picture - Using first letter of name as placeholder
        if (employee.getName() != null && !employee.getName().isEmpty()) {
            String firstLetter = employee.getName().substring(0, 1).toUpperCase();
            tvProfileInitial.setText(firstLetter);
        } else {
            tvProfileInitial.setText("?");
        }

        // Personal Information
        // Age
        int age = calculateAge(employee.getDob());
        if (age > 0) {
            tvAge.setText(age + " years");
            ageContainer.setVisibility(View.VISIBLE);
        } else {
            ageContainer.setVisibility(View.GONE);
        }

        // Date of Birth
        if (employee.getDob() != null && !employee.getDob().isEmpty()) {
            tvDob.setText(formatDate(employee.getDob()));
            dobContainer.setVisibility(View.VISIBLE);
        } else {
            dobContainer.setVisibility(View.GONE);
        }

        // Gender
        if (employee.getGender() != null && !employee.getGender().isEmpty()) {
            tvGender.setText(employee.getGender());
            genderContainer.setVisibility(View.VISIBLE);
        } else {
            genderContainer.setVisibility(View.GONE);
        }

        // Contact Information
        // Email
        if (employee.getEmail() != null && !employee.getEmail().isEmpty()) {
            tvEmail.setText(employee.getEmail());
            emailContainer.setVisibility(View.VISIBLE);
        } else {
            emailContainer.setVisibility(View.GONE);
        }

        // Phone
        if (employee.getPhone() != null && !employee.getPhone().isEmpty()) {
            tvPhone.setText(employee.getPhone());
            phoneContainer.setVisibility(View.VISIBLE);
        } else {
            phoneContainer.setVisibility(View.GONE);
        }

        // Work Information
        // Department
        if (employee.getDepartment() != null && !employee.getDepartment().isEmpty()) {
            tvDepartment.setText(employee.getDepartment());
            departmentContainer.setVisibility(View.VISIBLE);
        } else {
            departmentContainer.setVisibility(View.GONE);
        }

        // Salary
        if (employee.getSalary() > 0) {
            NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(Locale.US);
            tvSalary.setText(currencyFormat.format(employee.getSalary()));
            salaryContainer.setVisibility(View.VISIBLE);
        } else {
            salaryContainer.setVisibility(View.GONE);
        }

        // Address
        if (employee.getAddress() != null && !employee.getAddress().isEmpty()) {
            tvAddress.setText(employee.getAddress());
            addressContainer.setVisibility(View.VISIBLE);
        } else {
            addressContainer.setVisibility(View.GONE);
        }
    }

    private int calculateAge(String dob) {
        if (dob == null || dob.isEmpty()) {
            return 0;
        }

        try {
            // Try parsing different date formats
            SimpleDateFormat[] formats = {
                new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()),
                new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()),
                new SimpleDateFormat("MM/dd/yyyy", Locale.getDefault()),
                new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
            };

            Date birthDate = null;
            for (SimpleDateFormat format : formats) {
                try {
                    birthDate = format.parse(dob);
                    if (birthDate != null) {
                        break;
                    }
                } catch (ParseException e) {
                    // Try next format
                }
            }

            if (birthDate == null) {
                return 0;
            }

            Calendar birth = Calendar.getInstance();
            birth.setTime(birthDate);
            Calendar today = Calendar.getInstance();

            int age = today.get(Calendar.YEAR) - birth.get(Calendar.YEAR);

            // Adjust age if birthday hasn't occurred this year
            if (today.get(Calendar.DAY_OF_YEAR) < birth.get(Calendar.DAY_OF_YEAR)) {
                age--;
            }

            return age > 0 ? age : 0;
        } catch (Exception e) {
            return 0;
        }
    }

    private String formatDate(String dob) {
        if (dob == null || dob.isEmpty()) {
            return "";
        }

        try {
            // Try parsing different date formats
            SimpleDateFormat[] inputFormats = {
                new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()),
                new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()),
                new SimpleDateFormat("MM/dd/yyyy", Locale.getDefault()),
                new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
            };

            Date date = null;
            for (SimpleDateFormat format : inputFormats) {
                try {
                    date = format.parse(dob);
                    if (date != null) {
                        break;
                    }
                } catch (ParseException e) {
                    // Try next format
                }
            }

            if (date == null) {
                return dob; // Return original if can't parse
            }

            // Format to readable format
            SimpleDateFormat outputFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
            return outputFormat.format(date);
        } catch (Exception e) {
            return dob; // Return original if error
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload employee details in case they were edited
        loadEmployeeDetails();
    }
}

