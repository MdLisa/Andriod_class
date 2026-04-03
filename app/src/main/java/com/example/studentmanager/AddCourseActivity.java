package com.example.studentmanager;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.studentmanager.models.Course;

public class AddCourseActivity extends AppCompatActivity {
    private EditText etId, etName, etCredit;
    private Button btnSave;
    private DBHelper db;
    private Course editCourse;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_course);

        db = new DBHelper(this);
        etId = findViewById(R.id.et_id);
        etName = findViewById(R.id.et_name);
        etCredit = findViewById(R.id.et_credit);
        btnSave = findViewById(R.id.btn_save);

        editCourse = (Course) getIntent().getSerializableExtra("course");
        if (editCourse != null) {
            etId.setText(editCourse.getId());
            etId.setEnabled(false); // 课程号作为主键不可修改
            etName.setText(editCourse.getName());
            etCredit.setText(String.valueOf(editCourse.getCredit()));
            btnSave.setText("更新课程信息");
        }

        btnSave.setOnClickListener(v -> save());
    }

    private void save() {
        String id = etId.getText().toString().trim();
        String name = etName.getText().toString().trim();
        String creditStr = etCredit.getText().toString().trim();

        if (id.isEmpty() || name.isEmpty() || creditStr.isEmpty()) {
            Toast.makeText(this, "请填写完整信息", Toast.LENGTH_SHORT).show();
            return;
        }

        Course c = new Course(id, name, Integer.parseInt(creditStr));
        if (editCourse == null) {
            if (db.insertCourse(c) != -1) {
                Toast.makeText(this, "录入成功", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "录入失败，课程号可能重复", Toast.LENGTH_SHORT).show();
            }
        } else {
            db.updateCourse(c);
            Toast.makeText(this, "更新成功", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}
