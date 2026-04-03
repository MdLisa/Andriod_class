package com.example.studentmanager;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.widget.SearchView;
import com.example.studentmanager.adapters.StudentAdapter;
import com.example.studentmanager.models.Student;
import java.util.List;

public class StudentListActivity extends AppCompatActivity {
    private RecyclerView rv;
    private DBHelper db;
    private StudentAdapter adapter;
    private SearchView searchView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);

        db = new DBHelper(this);
        rv = findViewById(R.id.recycler_view);
        rv.setLayoutManager(new LinearLayoutManager(this));

        searchView = findViewById(R.id.search_view);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                performSearch(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                performSearch(newText);
                return true;
            }
        });

        findViewById(R.id.fab_add).setOnClickListener(v -> 
            startActivity(new Intent(this, AddStudentActivity.class)));
    }

    private void performSearch(String query) {
        List<Student> data = db.searchStudents(query);
        updateAdapter(data);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {
        String query = searchView != null ? searchView.getQuery().toString() : "";
        performSearch(query);
    }

    private void updateAdapter(List<Student> data) {
        adapter = new StudentAdapter(data, new StudentAdapter.OnItemClickListener() {
            @Override
            public void onClick(Student s) {
                // 点击进入成绩查询
                Intent i = new Intent(StudentListActivity.this, StudentScoreActivity.class);
                i.putExtra("student_id", s.getId());
                i.putExtra("student_name", s.getName());
                startActivity(i);
            }

            @Override
            public void onLongClick(Student s) {
                // 长按弹出修改或删除
                String[] options = {"修改信息", "删除学生"};
                new AlertDialog.Builder(StudentListActivity.this)
                    .setItems(options, (dialog, which) -> {
                        if (which == 0) {
                            Intent i = new Intent(StudentListActivity.this, AddStudentActivity.class);
                            i.putExtra("student", s);
                            startActivity(i);
                        } else {
                            confirmDelete(s);
                        }
                    }).show();
            }
        });
        rv.setAdapter(adapter);
    }

    private void confirmDelete(Student s) {
        new AlertDialog.Builder(this)
            .setTitle("确认删除")
            .setMessage("确定要删除学生 " + s.getName() + " 吗？其所有选课成绩也将被清空。")
            .setPositiveButton("确定", (d, w) -> {
                db.deleteStudent(s.getId());
                Toast.makeText(this, "已删除", Toast.LENGTH_SHORT).show();
                loadData();
            })
            .setNegativeButton("取消", null)
            .show();
    }
}
