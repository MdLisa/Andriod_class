package com.example.studentmanager;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        findViewById(R.id.btn_student).setOnClickListener(v -> 
            startActivity(new Intent(this, StudentListActivity.class)));

        findViewById(R.id.btn_course).setOnClickListener(v -> 
            startActivity(new Intent(this, CourseListActivity.class)));

        findViewById(R.id.btn_enroll).setOnClickListener(v -> 
            startActivity(new Intent(this, EnrollActivity.class)));
    }
}
