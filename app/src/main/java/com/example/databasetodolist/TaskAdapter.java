package com.example.databasetodolist; // Thay bằng tên package của bạn

import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Locale;

public class TaskAdapter extends ArrayAdapter<Task> {

    public interface OnTaskInteractionListener {
        void onEditClick(Task task);
        void onDeleteClick(Task task);
        void onCompletedChanged(Task task, boolean isCompleted);
    }

    private final OnTaskInteractionListener listener;
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());

    public TaskAdapter(Context context, ArrayList<Task> tasks, OnTaskInteractionListener listener) {
        super(context, 0, tasks);
        this.listener = listener;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.task_item, parent, false);
        }

        Task currentTask = getItem(position);

        TextView tvTaskName = convertView.findViewById(R.id.tvTaskName);
        TextView tvDeadline = convertView.findViewById(R.id.tvDeadline);
        CheckBox cbCompleted = convertView.findViewById(R.id.cbCompleted);
        Button btnEdit = convertView.findViewById(R.id.btnEdit);
        Button btnDelete = convertView.findViewById(R.id.btnDelete);

        if (currentTask != null) {
            tvTaskName.setText(currentTask.getName());
            tvDeadline.setText(String.format("%s %s", getContext().getString(R.string.due_on_label), dateFormat.format(currentTask.getDeadline())));

            updateTaskAppearance(tvTaskName, tvDeadline, currentTask.isCompleted());

            cbCompleted.setOnCheckedChangeListener(null);
            cbCompleted.setChecked(currentTask.isCompleted());
            cbCompleted.setOnCheckedChangeListener((buttonView, isChecked) -> {
                updateTaskAppearance(tvTaskName, tvDeadline, isChecked);
                listener.onCompletedChanged(currentTask, isChecked);
            });

            btnEdit.setOnClickListener(v -> listener.onEditClick(currentTask));
            btnDelete.setOnClickListener(v -> listener.onDeleteClick(currentTask));
        }
        return convertView;
    }

    private void updateTaskAppearance(TextView name, TextView deadline, boolean isCompleted) {
        if (isCompleted) {
            name.setPaintFlags(name.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            deadline.setPaintFlags(deadline.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            name.setAlpha(0.6f);
            deadline.setAlpha(0.6f);
        } else {
            name.setPaintFlags(name.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            deadline.setPaintFlags(deadline.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            name.setAlpha(1.0f);
            deadline.setAlpha(1.0f);
        }
    }
}