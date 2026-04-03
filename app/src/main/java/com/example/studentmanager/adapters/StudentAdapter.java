package com.example.studentmanager.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.studentmanager.R;
import com.example.studentmanager.models.Student;
import java.util.List;

public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.ViewHolder> {
    private List<Student> list;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onClick(Student s);
        void onLongClick(Student s);
    }

    public StudentAdapter(List<Student> list, OnItemClickListener listener) {
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_student, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Student s = list.get(position);
        holder.name.setText(s.getName());
        holder.info.setText("学号: " + s.getId() + " | " + s.getGender() + " | " + s.getAge() + "岁");
        holder.itemView.setOnClickListener(v -> listener.onClick(s));
        holder.itemView.setOnLongClickListener(v -> {
            listener.onLongClick(s);
            return true;
        });
    }

    @Override
    public int getItemCount() { return list.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name, info;
        ViewHolder(View v) {
            super(v);
            name = v.findViewById(R.id.tv_name);
            info = v.findViewById(R.id.tv_info);
        }
    }
}
