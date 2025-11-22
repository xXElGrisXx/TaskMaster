package com.mikiuwu.taskmaster;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mikiuwu.taskmaster.adapters.TaskAdapter;
import com.mikiuwu.taskmaster.models.Task;
import com.mikiuwu.taskmaster.repositories.TaskRepository;

import java.util.ArrayList;
import java.util.List;

public class DashboardActivity extends AppCompatActivity implements TaskAdapter.OnTaskActionListener {

    private static final int TASK_FORM_REQUEST_CODE = 1001;

    private TaskRepository repository;
    private TaskAdapter adapter;
    private List<Task> taskList;
    private RecyclerView recyclerView;
    private Button addTaskButton;
    private Spinner filterSpinner;

    private String filtroActual = "Todas";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // Inicializar vistas
        recyclerView = findViewById(R.id.taskRecyclerView);
        addTaskButton = findViewById(R.id.addTaskButton);
        filterSpinner = findViewById(R.id.filterSpinner);

        // Inicializar repositorio y datos
        repository = new TaskRepository(this);
        taskList = new ArrayList<>();

        // Configurar RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TaskAdapter(taskList, this);
        recyclerView.setAdapter(adapter);

        // Configurar opciones del Spinner
        String[] opciones = {"Todas", "Completadas", "Pendientes"};
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                opciones
        );
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        filterSpinner.setAdapter(spinnerAdapter);

        // Listener del Spinner
        filterSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                filtroActual = parent.getItemAtPosition(position).toString();
                filtrarTareas(filtroActual);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // No hacer nada
            }
        });

        // Acción del botón para agregar tarea
        addTaskButton.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, TaskFormActivity.class);
            startActivityForResult(intent, TASK_FORM_REQUEST_CODE);
        });

        // Cargar tareas iniciales
        filtrarTareas(filtroActual);
    }

    private void filtrarTareas(String filtro) {
        List<Task> todas = repository.getAllTasks();
        taskList.clear();

        switch (filtro) {
            case "Completadas":
                for (Task t : todas) {
                    if (t.isCompleted()) taskList.add(t);
                }
                break;
            case "Pendientes":
                for (Task t : todas) {
                    if (!t.isCompleted()) taskList.add(t);
                }
                break;
            default: // "Todas"
                taskList.addAll(todas);
                break;
        }

        adapter.notifyDataSetChanged();
    }

    @Override
    public void onTaskToggleCompleted(Task task) {
        repository.updateTask(task);
        filtrarTareas(filtroActual); // Actualizar vista según filtro activo
    }

    @Override
    public void onTaskDelete(Task task) {
        repository.deleteTask(task.getId());
        taskList.remove(task);
        adapter.notifyDataSetChanged();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == TASK_FORM_REQUEST_CODE && resultCode == RESULT_OK) {
            filtrarTareas(filtroActual); // Recargar tareas según filtro activo
        }
    }
}