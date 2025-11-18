package com.example.employemanagement.data.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.employemanagement.data.model.Employee;

import java.util.ArrayList;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "EmployeeDB";
    private static final int DATABASE_VERSION = 3;

    private static final String TABLE_EMPLOYEE = "employee";
    private static final String COL_ID = "id";
    private static final String COL_NAME = "name";
    private static final String COL_EMP_ID = "emp_id";
    private static final String COL_DEPT = "department";
    private static final String COL_PHONE = "phone";
    private static final String COL_EMAIL = "email";
    private static final String COL_ADDRESS = "address";
    private static final String COL_DOB = "dob";
    private static final String COL_GENDER = "gender";
    private static final String COL_SALARY = "salary";

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE " + TABLE_EMPLOYEE + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_NAME + " TEXT, " +
                COL_EMP_ID + " TEXT, " +
                COL_DEPT + " TEXT, " +
                COL_PHONE + " TEXT, " +
                COL_EMAIL + " TEXT, " +
                COL_ADDRESS + " TEXT, " +
                COL_DOB + " TEXT, " +
                COL_GENDER + " TEXT, " +
                COL_SALARY + " REAL)";
        db.execSQL(sql);

        insertSeedData(db);
    }

    private void insertSeedData(SQLiteDatabase db) {
        insertEmployee(db, "Alice Rahman", "EMP001", "Manager", "01711111111",
                "alice@example.com", "Dhaka, Bangladesh", "1985-03-12", "Female", 55000);
        insertEmployee(db, "Bashir Ahmed", "EMP002", "Software", "01722222222",
                "bashir@example.com", "Dhaka, Bangladesh", "1991-07-02", "Male", 48000);
        insertEmployee(db, "Chowdhury Karim", "EMP003", "HR", "01733333333",
                "karim@example.com", "Dhaka, Bangladesh", "1988-11-25", "Male", 40000);
        insertEmployee(db, "Dina Sultana", "EMP004", "Intern", "01744444444",
                "dina@example.com", "Dhaka, Bangladesh", "2001-05-10", "Female", 15000);
    }

    private void insertEmployee(SQLiteDatabase db, String name, String empId, String dept,
                                String phone, String email, String address, String dob,
                                String gender, double salary) {
        ContentValues cv = new ContentValues();
        cv.put(COL_NAME, name);
        cv.put(COL_EMP_ID, empId);
        cv.put(COL_DEPT, dept);
        cv.put(COL_PHONE, phone);
        cv.put(COL_EMAIL, email);
        cv.put(COL_ADDRESS, address);
        cv.put(COL_DOB, dob);
        cv.put(COL_GENDER, gender);
        cv.put(COL_SALARY, salary);
        db.insert(TABLE_EMPLOYEE, null, cv);
    }

    public long addEmployee(String name, String empId, String dept,
                            String phone, String email, String address,
                            String dob, String gender, double salary) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_NAME, name);
        cv.put(COL_EMP_ID, empId);
        cv.put(COL_DEPT, dept);
        cv.put(COL_PHONE, phone);
        cv.put(COL_EMAIL, email);
        cv.put(COL_ADDRESS, address);
        cv.put(COL_DOB, dob);
        cv.put(COL_GENDER, gender);
        cv.put(COL_SALARY, salary);
        return db.insert(TABLE_EMPLOYEE, null, cv);
    }

    public boolean updateEmployee(int id, String name, String empId, String dept,
                                  String phone, String email, String address,
                                  String dob, String gender, double salary) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_NAME, name);
        cv.put(COL_EMP_ID, empId);
        cv.put(COL_DEPT, dept);
        cv.put(COL_PHONE, phone);
        cv.put(COL_EMAIL, email);
        cv.put(COL_ADDRESS, address);
        cv.put(COL_DOB, dob);
        cv.put(COL_GENDER, gender);
        cv.put(COL_SALARY, salary);
        int r = db.update(TABLE_EMPLOYEE, cv, COL_ID + "=?", new String[]{String.valueOf(id)});
        return r > 0;
    }

    public boolean deleteEmployee(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int r = db.delete(TABLE_EMPLOYEE, COL_ID + "=?", new String[]{String.valueOf(id)});
        return r > 0;
    }

    public Employee getEmployee(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE_EMPLOYEE + " WHERE " + COL_ID + "=?",
                new String[]{String.valueOf(id)});
        Employee e = null;
        if (c.moveToFirst()) {
            e = new Employee(
                    c.getInt(c.getColumnIndexOrThrow(COL_ID)),
                    c.getString(c.getColumnIndexOrThrow(COL_NAME)),
                    c.getString(c.getColumnIndexOrThrow(COL_EMP_ID)),
                    c.getString(c.getColumnIndexOrThrow(COL_DEPT)),
                    c.getString(c.getColumnIndexOrThrow(COL_PHONE)),
                    c.getString(c.getColumnIndexOrThrow(COL_EMAIL)),
                    c.getString(c.getColumnIndexOrThrow(COL_ADDRESS)),
                    c.getString(c.getColumnIndexOrThrow(COL_DOB)),
                    c.getString(c.getColumnIndexOrThrow(COL_GENDER)),
                    c.getDouble(c.getColumnIndexOrThrow(COL_SALARY))
            );
        }
        c.close();
        return e;
    }

    public ArrayList<Employee> getAllEmployees() {
        ArrayList<Employee> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE_EMPLOYEE + " ORDER BY id DESC", null);
        if (c.moveToFirst()) {
            do {
                list.add(new Employee(
                        c.getInt(c.getColumnIndexOrThrow(COL_ID)),
                        c.getString(c.getColumnIndexOrThrow(COL_NAME)),
                        c.getString(c.getColumnIndexOrThrow(COL_EMP_ID)),
                        c.getString(c.getColumnIndexOrThrow(COL_DEPT)),
                        c.getString(c.getColumnIndexOrThrow(COL_PHONE)),
                        c.getString(c.getColumnIndexOrThrow(COL_EMAIL)),
                        c.getString(c.getColumnIndexOrThrow(COL_ADDRESS)),
                        c.getString(c.getColumnIndexOrThrow(COL_DOB)),
                        c.getString(c.getColumnIndexOrThrow(COL_GENDER)),
                        c.getDouble(c.getColumnIndexOrThrow(COL_SALARY))
                ));
            } while (c.moveToNext());
        }
        c.close();
        return list;
    }

    public ArrayList<Employee> searchEmployees(String q) {
        ArrayList<Employee> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String like = "%" + q + "%";
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE_EMPLOYEE + " WHERE " +
                COL_NAME + " LIKE ? OR " + COL_EMP_ID + " LIKE ? OR " + COL_DEPT + " LIKE ? ORDER BY id DESC",
                new String[]{like, like, like});
        if (c.moveToFirst()) {
            do {
                list.add(new Employee(
                        c.getInt(c.getColumnIndexOrThrow(COL_ID)),
                        c.getString(c.getColumnIndexOrThrow(COL_NAME)),
                        c.getString(c.getColumnIndexOrThrow(COL_EMP_ID)),
                        c.getString(c.getColumnIndexOrThrow(COL_DEPT)),
                        c.getString(c.getColumnIndexOrThrow(COL_PHONE)),
                        c.getString(c.getColumnIndexOrThrow(COL_EMAIL)),
                        c.getString(c.getColumnIndexOrThrow(COL_ADDRESS)),
                        c.getString(c.getColumnIndexOrThrow(COL_DOB)),
                        c.getString(c.getColumnIndexOrThrow(COL_GENDER)),
                        c.getDouble(c.getColumnIndexOrThrow(COL_SALARY))
                ));
            } while (c.moveToNext());
        }
        c.close();
        return list;
    }

    /**
     * Get total count of employees
     */
    public int getTotalEmployeeCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_EMPLOYEE, null);
        int count = 0;
        if (c.moveToFirst()) {
            count = c.getInt(0);
        }
        c.close();
        return count;
    }

    /**
     * Get total salary of all employees
     */
    public double getTotalSalary() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT SUM(" + COL_SALARY + ") FROM " + TABLE_EMPLOYEE, null);
        double totalSalary = 0.0;
        if (c.moveToFirst()) {
            if (!c.isNull(0)) {
                totalSalary = c.getDouble(0);
            }
        }
        c.close();
        return totalSalary;
    }

    /**
     * Get count of employees by department
     */
    public int getEmployeeCountByDepartment(String department) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_EMPLOYEE + " WHERE " + COL_DEPT + "=?",
                new String[]{department});
        int count = 0;
        if (c.moveToFirst()) {
            count = c.getInt(0);
        }
        c.close();
        return count;
    }

    /**
     * Get all unique departments
     */
    public ArrayList<String> getAllDepartments() {
        ArrayList<String> departments = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT DISTINCT " + COL_DEPT + " FROM " + TABLE_EMPLOYEE + " ORDER BY " + COL_DEPT, null);
        if (c.moveToFirst()) {
            do {
                String dept = c.getString(c.getColumnIndexOrThrow(COL_DEPT));
                if (dept != null && !dept.isEmpty()) {
                    departments.add(dept);
                }
            } while (c.moveToNext());
        }
        c.close();
        return departments;
    }

    /**
     * Get total salary by department
     */
    public double getTotalSalaryByDepartment(String department) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT SUM(" + COL_SALARY + ") FROM " + TABLE_EMPLOYEE + " WHERE " + COL_DEPT + "=?",
                new String[]{department});
        double totalSalary = 0.0;
        if (c.moveToFirst()) {
            if (!c.isNull(0)) {
                totalSalary = c.getDouble(0);
            }
        }
        c.close();
        return totalSalary;
    }

    /**
     * Get recently added employees (last N employees)
     */
    public ArrayList<Employee> getRecentlyAddedEmployees(int limit) {
        ArrayList<Employee> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE_EMPLOYEE + " ORDER BY " + COL_ID + " DESC LIMIT ?",
                new String[]{String.valueOf(limit)});
        if (c.moveToFirst()) {
            do {
                list.add(new Employee(
                        c.getInt(c.getColumnIndexOrThrow(COL_ID)),
                        c.getString(c.getColumnIndexOrThrow(COL_NAME)),
                        c.getString(c.getColumnIndexOrThrow(COL_EMP_ID)),
                        c.getString(c.getColumnIndexOrThrow(COL_DEPT)),
                        c.getString(c.getColumnIndexOrThrow(COL_PHONE)),
                        c.getString(c.getColumnIndexOrThrow(COL_EMAIL)),
                        c.getString(c.getColumnIndexOrThrow(COL_ADDRESS)),
                        c.getString(c.getColumnIndexOrThrow(COL_DOB)),
                        c.getString(c.getColumnIndexOrThrow(COL_GENDER)),
                        c.getDouble(c.getColumnIndexOrThrow(COL_SALARY))
                ));
            } while (c.moveToNext());
        }
        c.close();
        return list;
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EMPLOYEE);
        onCreate(db);
    }
}

