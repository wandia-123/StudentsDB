package com.example.studentsdb;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private EditText etName, etCourse, etYear;
    private Button btnAdd, btnUpdate, btnDelete, btnClear;
    private ListView lvStudents;

    private DatabaseHelper dbHelper;
    private ArrayAdapter<Students> adapter;
    private int selectedId = -1;   // -1 means no record is selected

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etName = findViewById(R.id.etName);
        etCourse = findViewById(R.id.etCourse);
        etYear = findViewById(R.id.etYear);
        btnAdd = findViewById(R.id.btnAdd);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);
        btnClear = findViewById(R.id.btnClear);
        lvStudents = findViewById(R.id.lvStudents);

        dbHelper = new DatabaseHelper(this);

        refreshList();

        btnAdd.setOnClickListener(v -> addStudent());
        btnUpdate.setOnClickListener(v -> updateStudent());
        btnDelete.setOnClickListener(v -> deleteStudent());
        btnClear.setOnClickListener(v -> clearFields());

        // Tapping a row loads it into the text boxes
        lvStudents.setOnItemClickListener((parent, view, position, id) -> {
            Students s = adapter.getItem(position);
            if (s != null) {
                selectedId = s.getID();
                etName.setText(s.getName());
                etCourse.setText(s.getCourse());
                etYear.setText(String.valueOf(s.getYear()));
            }
        });
    }

    private void addStudent() {
        if (!inputIsValid()) return;
        long result = dbHelper.insertStudent(
                etName.getText().toString().trim(),
                etCourse.getText().toString().trim(),
                Integer.parseInt(etYear.getText().toString().trim()));
        if (result == -1) {
            toast("Insert failed");
        } else {
            toast("Student added");
            clearFields();
            refreshList();
        }
    }

    private void updateStudent() {
        if (selectedId == -1) { toast("Select a record first"); return; }
        if (!inputIsValid()) return;
        int rows = dbHelper.updateStudent(
                selectedId,
                etName.getText().toString().trim(),
                etCourse.getText().toString().trim(),
                Integer.parseInt(etYear.getText().toString().trim()));
        if (rows > 0) {
            toast("Student updated");
            clearFields();
            refreshList();
        } else {
            toast("Update failed");
        }
    }

    private void deleteStudent() {
        if (selectedId == -1) { toast("Select a record first"); return; }
        int rows = dbHelper.deleteStudent(selectedId);
        if (rows > 0) {
            toast("Student deleted");
            clearFields();
            refreshList();
        } else {
            toast("Delete failed");
        }
    }

    // DISPLAY: reload all rows from the database into the list
    private void refreshList() {
        List<Students> students = dbHelper.getAllStudents();
        adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, students);
        lvStudents.setAdapter(adapter);
    }

    private boolean inputIsValid() {
        String name = etName.getText().toString().trim();
        String course = etCourse.getText().toString().trim();
        String yearText = etYear.getText().toString().trim();
        if (name.isEmpty() || course.isEmpty() || yearText.isEmpty()) {
            toast("Please fill in all fields");
            return false;
        }
        int year = Integer.parseInt(yearText);
        if (year < 1 || year > 4) {
            toast("Year must be between 1 and 4");
            return false;
        }
        return true;
    }

    private void clearFields() {
        etName.setText("");
        etCourse.setText("");
        etYear.setText("");
        selectedId = -1;
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        dbHelper.close();
        super.onDestroy();
    }
}