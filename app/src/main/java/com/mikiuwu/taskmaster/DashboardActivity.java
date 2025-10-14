package com.mikiuwu.taskmaster;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mikiuwu.taskmaster.adapters.TaskAdapter;
import com.mikiuwu.taskmaster.models.Task;

import java.util.ArrayList;
import java.util.List;

public class DashboardActivity extends AppCompatActivity {

    public static List<Task> taskList = new ArrayList<>();
    private TaskAdapter adapter;
    private RecyclerView recyclerView;
    private Spinner filterSpinner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        recyclerView = findViewById(R.id.taskRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        filterSpinner = findViewById(R.id.filterSpinner);
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                new String[]{"Todas", "Pendientes", "Completadas"}
        );
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        filterSpinner.setAdapter(spinnerAdapter);

        filterSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                applyFilter(position);
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
                applyFilter(0);
            }
        });

        Button addButton = findViewById(R.id.addTaskButton);
        addButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, TaskFormActivity.class);
            startActivity(intent);
        });

        adapter = new TaskAdapter(taskList, this);
        recyclerView.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        applyFilter(filterSpinner.getSelectedItemPosition());
    }

    private void applyFilter(int filterType) {
        List<Task> filtered = new ArrayList<>();
        for (Task task : taskList) {
            if (filterType == 0) {
                filtered.add(task); // Todas
            } else if (filterType == 1 && !task.isCompleted()) {
                filtered.add(task); // Pendientes
            } else if (filterType == 2 && task.isCompleted()) {
                filtered.add(task); // Completadas
            }
        }
        adapter = new TaskAdapter(filtered, this);
        recyclerView.setAdapter(adapter);
    }
}