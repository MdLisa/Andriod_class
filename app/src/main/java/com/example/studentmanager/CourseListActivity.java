package com.example.studentmanager;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.app.AlertDialog;
import android.widget.Toast;
import androidx.appcompat.widget.SearchView;
import com.example.studentmanager.adapters.CourseAdapter;
import com.example.studentmanager.models.Course;
import java.util.List;

public class CourseListActivity extends AppCompatActivity {
    private RecyclerView rv;
    private DBHelper db;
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
            startActivity(new Intent(this, AddCourseActivity.class)));
    }

    private void performSearch(String query) {
        List<Course> data = db.searchCourses(query);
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

    private void updateAdapter(List<Course> data) {
        rv.setAdapter(new CourseAdapter(data, new CourseAdapter.OnItemClickListener() {
            @Override
            public void onClick(Course c) {
                // 点击修改
                Intent i = new Intent(CourseListActivity.this, AddCourseActivity.class);
                i.putExtra("course", c);
                startActivity(i);
            }

            @Override
            public void onLongClick(Course c) {
                // 长按删除
                new AlertDialog.Builder(CourseListActivity.this)
                    .setTitle("确认删除")
                    .setMessage("确定要删除课程 " + c.getName() + " 吗？相关的成绩记录也将被删除。")
                    .setPositiveButton("确定", (dialog, which) -> {
                        db.deleteCourse(c.getId());
                        Toast.makeText(CourseListActivity.this, "已删除", Toast.LENGTH_SHORT).show();
                        loadData();
                    })
                    .setNegativeButton("取消", null)
                    .show();
            }
        }));
    }
}
