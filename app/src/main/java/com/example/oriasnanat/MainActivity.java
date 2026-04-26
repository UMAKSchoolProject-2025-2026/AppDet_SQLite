package com.example.oriasnanat;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    DatabaseHelper db;
    EditText etId, etName, etCourse;
    Button btnAdd, btnView, btnUpdate, btnDelete;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = new DatabaseHelper(this);

        etId = findViewById(R.id.etId);
        etName = findViewById(R.id.etName);
        etCourse = findViewById(R.id.etCourse);
        btnAdd = findViewById(R.id.btnAdd);
        btnView = findViewById(R.id.btnView);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);

        btnAdd.setOnClickListener(v -> {
            String name = etName.getText().toString();
            String course = etCourse.getText().toString();
            if (name.isEmpty() || course.isEmpty()) {
                showToast("Please fill all fields");
                return;
            }
            boolean isInserted = db.insertStudent(name, course);
            if (isInserted) {
                showToast("Student Inserted");
                clearFields();
            } else {
                showToast("Insertion Failed");
            }
        });

        btnView.setOnClickListener(v -> {
            Cursor res = db.getAllStudents();
            if (res.getCount() == 0) {
                showMessage("Error", "Nothing found");
                return;
            }

            StringBuilder buffer = new StringBuilder();
            while (res.moveToNext()) {
                buffer.append("ID: ").append(res.getString(0)).append("\n");
                buffer.append("Name: ").append(res.getString(1)).append("\n");
                buffer.append("Course: ").append(res.getString(2)).append("\n\n");
            }
            showMessage("Data", buffer.toString());
        });

        btnUpdate.setOnClickListener(v -> {
            String id = etId.getText().toString();
            String name = etName.getText().toString();
            String course = etCourse.getText().toString();
            if (id.isEmpty()) {
                showToast("Please enter ID");
                return;
            }
            boolean isUpdate = db.updateStudent(Integer.parseInt(id), name, course);
            if (isUpdate) {
                showToast("Data Updated");
                clearFields();
            } else {
                showToast("Update Failed");
            }
        });

        btnDelete.setOnClickListener(v -> {
            String id = etId.getText().toString();
            if (id.isEmpty()) {
                showToast("Please enter ID");
                return;
            }
            boolean isDeleted = db.deleteStudent(Integer.parseInt(id));
            if (isDeleted) {
                showToast("Data Deleted");
                clearFields();
            } else {
                showToast("Delete Failed");
            }
        });
    }

    private void showMessage(String title, String message) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setCancelable(true);
        builder.setTitle(title);
        builder.setMessage(message);
        builder.show();
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void clearFields() {
        etId.setText("");
        etName.setText("");
        etCourse.setText("");
    }
}