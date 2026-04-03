package com.example.studentmanager;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.studentmanager.adapters.ScoreAdapter;
import java.util.ArrayList;
import java.util.List;

public class StudentScoreActivity extends AppCompatActivity {
    private RecyclerView rv;
    private TextView tvTitle;
    private DBHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_score);

        db = new DBHelper(this);
        rv = findViewById(R.id.recycler_view);
        tvTitle = findViewById(R.id.tv_title);
        rv.setLayoutManager(new LinearLayoutManager(this));

        String sid = getIntent().getStringExtra("student_id");
        String sname = getIntent().getStringExtra("student_name");
        
        double weightedAvg = db.calculateGPA(sid);
        String avgStr = weightedAvg >= 0 ? String.format("%.2f", weightedAvg) : "暂无成绩";
        tvTitle.setText(sname + " 的选课记录\n当前加权平均分: " + avgStr);

        loadScores(sid);
    }

    private void loadScores(String sid) {
        Cursor c = db.queryScoresByStudent(sid);
        List<String[]> scores = new ArrayList<>();
        while (c.moveToNext()) {
            scores.add(new String[]{c.getString(0), c.getString(1), c.getString(2)});
        }
        c.close();
        rv.setAdapter(new ScoreAdapter(scores));
    }
}
