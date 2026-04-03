package com.example.studentmanager;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.studentmanager.models.Course;
import com.example.studentmanager.models.Student;
import java.util.ArrayList;
import java.util.List;

public class EnrollActivity extends AppCompatActivity {
    private AutoCompleteTextView actvStudent, actvCourse;
    private EditText etGrade;
    private CheckBox cbHasGrade;
    private Button btnSave;
    private DBHelper db;
    private List<Student> students;
    private List<Course> courses;
    private int selectedStudentIndex = -1;
    private int selectedCourseIndex = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_enroll);

        db = new DBHelper(this);
        actvStudent = findViewById(R.id.actv_student);
        actvCourse = findViewById(R.id.actv_course);
        etGrade = findViewById(R.id.et_grade);
        cbHasGrade = findViewById(R.id.cb_has_grade);
        btnSave = findViewById(R.id.btn_save);

        cbHasGrade.setOnCheckedChangeListener((buttonView, isChecked) -> {
            etGrade.setEnabled(isChecked);
            if (!isChecked) etGrade.setText("");
        });

        loadData();

        btnSave.setOnClickListener(v -> save());
    }

    private void loadData() {
        students = db.queryAllStudents();
        courses = db.queryAllCourses();

        List<String> sNames = new ArrayList<>();
        for (Student s : students) sNames.add(s.getName() + "(" + s.getId() + ")");
        ArrayAdapter<String> sAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, sNames);
        actvStudent.setAdapter(sAdapter);
        actvStudent.setOnItemClickListener((parent, view, position, id) -> {
            String selected = (String) parent.getItemAtPosition(position);
            selectedStudentIndex = sNames.indexOf(selected);
        });

        List<String> cNames = new ArrayList<>();
        for (Course c : courses) cNames.add(c.getName() + "(" + c.getId() + ")");
        ArrayAdapter<String> cAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, cNames);
        actvCourse.setAdapter(cAdapter);
        actvCourse.setOnItemClickListener((parent, view, position, id) -> {
            String selected = (String) parent.getItemAtPosition(position);
            selectedCourseIndex = cNames.indexOf(selected);
        });
    }

    private void save() {
        if (students.isEmpty() || courses.isEmpty()) {
            Toast.makeText(this, "请先添加学生和课程", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedStudentIndex == -1 || selectedCourseIndex == -1) {
            Toast.makeText(this, "请选择学生和课程", Toast.LENGTH_SHORT).show();
            return;
        }

        String sid = students.get(selectedStudentIndex).getId();
        String cid = courses.get(selectedCourseIndex).getId();
        
        Double grade = null;
        if (cbHasGrade.isChecked()) {
            String gradeStr = etGrade.getText().toString().trim();
            if (gradeStr.isEmpty()) {
                Toast.makeText(this, "请输入成绩", Toast.LENGTH_SHORT).show();
                return;
            }
            try {
                grade = Double.parseDouble(gradeStr);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "成绩格式不正确", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        db.addOrUpdateScore(sid, cid, grade);
        Toast.makeText(this, "录入成功", Toast.LENGTH_SHORT).show();
        finish();
    }
}
