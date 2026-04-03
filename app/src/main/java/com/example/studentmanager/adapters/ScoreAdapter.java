package com.example.studentmanager.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.studentmanager.R;
import java.util.List;

public class ScoreAdapter extends RecyclerView.Adapter<ScoreAdapter.ViewHolder> {
    private List<String[]> list;

    public ScoreAdapter(List<String[]> list) { this.list = list; }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_score, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String[] s = list.get(position);
        holder.course.setText(s[0]);
        holder.credit.setText("学分: " + s[1]);
        String gradeText = (s[2] == null || s[2].equals("null")) ? "未录入" : s[2];
        holder.grade.setText("成绩: " + gradeText);
    }

    @Override
    public int getItemCount() { return list.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView course, credit, grade;
        ViewHolder(View v) {
            super(v);
            course = v.findViewById(R.id.tv_course);
            credit = v.findViewById(R.id.tv_credit);
            grade = v.findViewById(R.id.tv_grade);
        }
    }
}
