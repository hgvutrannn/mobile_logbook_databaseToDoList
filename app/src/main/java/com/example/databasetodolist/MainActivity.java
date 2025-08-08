package com.example.databasetodolist;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity implements TaskAdapter.OnTaskInteractionListener {

    private ArrayList<Task> taskList;
    private TaskAdapter adapter;
    private DatabaseHelper dbHelper;
    private ListView listViewTasks;
    private TextView tvEmptyState;

    private final ActivityResultLauncher<Intent> taskActivityResultLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Task resultTask = (Task) result.getData().getSerializableExtra(AddTaskActivity.EXTRA_RESULT_TASK);
                    if (resultTask != null) {
                        if (resultTask.getId() > 0) { // Task đã có ID -> là task được sửa
                            dbHelper.updateTask(resultTask);
                            Toast.makeText(this, R.string.task_updated_success, Toast.LENGTH_SHORT).show();
                        } else { // Task mới
                            dbHelper.insertTask(resultTask);
                            Toast.makeText(this, R.string.task_created_success, Toast.LENGTH_SHORT).show();
                        }
                        loadTasksFromDb(); // Tải lại danh sách từ CSDL
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);
        initializeViews();

        taskList = new ArrayList<>();
        adapter = new TaskAdapter(this, taskList, this);
        listViewTasks.setAdapter(adapter);

        loadTasksFromDb();
    }

    private void initializeViews() {
        listViewTasks = findViewById(R.id.listViewTasks);
        tvEmptyState = findViewById(R.id.tvEmptyState);
    }

    private void loadTasksFromDb() {
        taskList.clear();
        taskList.addAll(dbHelper.getAllTasks());
        adapter.notifyDataSetChanged();
        updateEmptyState();
    }

    private void updateEmptyState() {
        if (taskList.isEmpty()) {
            tvEmptyState.setVisibility(View.VISIBLE);
            listViewTasks.setVisibility(View.GONE);
        } else {
            tvEmptyState.setVisibility(View.GONE);
            listViewTasks.setVisibility(View.VISIBLE);
        }
    }

    public void onAddTaskClick(View v) {
        Intent intent = new Intent(this, AddTaskActivity.class);
        taskActivityResultLauncher.launch(intent);
    }

    @Override
    public void onEditClick(Task task) {
        Intent intent = new Intent(this, AddTaskActivity.class);
        intent.putExtra(AddTaskActivity.EXTRA_TASK_TO_EDIT, task);
        taskActivityResultLauncher.launch(intent);
    }

    @Override
    public void onDeleteClick(Task task) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Task")
                .setMessage("Are you sure you want to delete \"" + task.getName() + "\"?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    dbHelper.deleteTask(task.getId());
                    Toast.makeText(this, R.string.task_deleted_success, Toast.LENGTH_SHORT).show();
                    loadTasksFromDb();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onCompletedChanged(Task task, boolean isCompleted) {
        task.setCompleted(isCompleted);
        dbHelper.updateTask(task);
    }
}