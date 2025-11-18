package com.example.employemanagement.ui.dashboard;

/**
 * Data class to hold department information including name, employee count, and total salary
 */
public class DepartmentData {
    private String departmentName;
    private int employeeCount;
    private double totalSalary;

    public DepartmentData(String departmentName, int employeeCount, double totalSalary) {
        this.departmentName = departmentName;
        this.employeeCount = employeeCount;
        this.totalSalary = totalSalary;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public int getEmployeeCount() {
        return employeeCount;
    }

    public double getTotalSalary() {
        return totalSalary;
    }
}

