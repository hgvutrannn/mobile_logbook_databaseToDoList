package com.example.databasetodolist;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CalendarView;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Calendar;
import java.util.Date;

public class AddTaskActivity extends AppCompatActivity {

    public static final String EXTRA_TASK_TO_EDIT = "TASK_TO_EDIT";
    public static final String EXTRA_RESULT_TASK = "RESULT_TASK";

    private EditText etTaskName, etDuration, etDescriptions;
    private CalendarView cvDeadline;
    private Button btnSaveTask;
    private TextView tvTitle;

    private Date selectedDeadline;
    private Task existingTask;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);
        initializeViews();

        Intent intent = getIntent();
        if (intent.hasExtra(EXTRA_TASK_TO_EDIT)) {
            existingTask = (Task) intent.getSerializableExtra(EXTRA_TASK_TO_EDIT);
            setupEditMode();
        } else {
            setupAddMode();
        }

        cvDeadline.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            Calendar calendar = Calendar.getInstance();
            calendar.set(year, month, dayOfMonth);
            selectedDeadline = calendar.getTime();
        });
    }

    private void initializeViews() {
        tvTitle = findViewById(R.id.tvTitle);
        etTaskName = findViewById(R.id.etTaskName);
        etDuration = findViewById(R.id.etDuration);
        etDescriptions = findViewById(R.id.etDescriptions);
        cvDeadline = findViewById(R.id.cvDeadline);
        btnSaveTask = findViewById(R.id.btnSaveTask);
    }

    private void setupAddMode() {
        tvTitle.setText(R.string.add_task_title);
        btnSaveTask.setText(R.string.save_button);
        selectedDeadline = new Date(cvDeadline.getDate());
    }

    private void setupEditMode() {
        tvTitle.setText(R.string.edit_task_title);
        btnSaveTask.setText(R.string.update_button);

        etTaskName.setText(existingTask.getName());
        etDuration.setText(String.valueOf(existingTask.getDuration()));
        etDescriptions.setText(existingTask.getDescriptions());
        cvDeadline.setDate(existingTask.getDeadline().getTime());
        selectedDeadline = existingTask.getDeadline();
    }

    public void onSaveTaskClick(View v) {
        String name = etTaskName.getText().toString().trim();
        String durationStr = etDuration.getText().toString().trim();
        String descriptions = etDescriptions.getText().toString().trim();

        if (name.isEmpty() || durationStr.isEmpty()) {
            Toast.makeText(this, R.string.error_fill_all_fields, Toast.LENGTH_SHORT).show();
            return;
        }

        int duration;
        try {
            duration = Integer.parseInt(durationStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, R.string.error_duration_must_be_number, Toast.LENGTH_SHORT).show();
            return;
        }

        Task resultTask;
        if (existingTask != null) {
            // Đang ở chế độ sửa, cập nhật task hiện có
            existingTask.setName(name);
            existingTask.setDuration(duration);
            existingTask.setDescriptions(descriptions);
            existingTask.setDeadline(selectedDeadline);
            resultTask = existingTask;
        } else {
            // Đang ở chế độ thêm, tạo task mới
            resultTask = new Task(name, selectedDeadline, duration, descriptions, false);
        }

        Intent resultIntent = new Intent();
        resultIntent.putExtra(EXTRA_RESULT_TASK, resultTask);
        setResult(RESULT_OK, resultIntent);
        finish();
    }
}