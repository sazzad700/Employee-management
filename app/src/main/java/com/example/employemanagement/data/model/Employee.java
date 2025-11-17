package com.example.employemanagement.data.model;

public class Employee {
    private int id;
    private String name;
    private String employeeId;
    private String department;
    private String phone;
    private String email;
    private String address;
    private String dob;
    private String gender;
    private double salary;

    public Employee(int id, String name, String employeeId, String department,
                    String phone, String email, String address, String dob,
                    String gender, double salary) {
        this.id = id;
        this.name = name;
        this.employeeId = employeeId;
        this.department = department;
        this.phone = phone;
        this.email = email;
        this.address = address;
        this.dob = dob;
        this.gender = gender;
        this.salary = salary;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getEmployeeId() { return employeeId; }
    public String getDepartment() { return department; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public String getAddress() { return address; }
    public String getDob() { return dob; }
    public String getGender() { return gender; }
    public double getSalary() { return salary; }

    public void setName(String name) { this.name = name; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }
    public void setDepartment(String department) { this.department = department; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setEmail(String email) { this.email = email; }
    public void setAddress(String address) { this.address = address; }
    public void setDob(String dob) { this.dob = dob; }
    public void setGender(String gender) { this.gender = gender; }
    public void setSalary(double salary) { this.salary = salary; }
}

