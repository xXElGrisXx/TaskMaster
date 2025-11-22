package com.mikiuwu.taskmaster;

import com.mikiuwu.taskmaster.models.Task;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.mikiuwu.taskmaster.models.Task;
import com.mikiuwu.taskmaster.repositories.TaskRepository;

public class TaskFormActivity extends AppCompatActivity {

    private EditText titleInput, descriptionInput;
    private TaskRepository repository;
    private Task currentTask = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_form);

        titleInput = findViewById(R.id.titleInput);
        descriptionInput = findViewById(R.id.descriptionInput);
        Button saveButton = findViewById(R.id.saveButton);

        repository = new TaskRepository(this);

        // Si viene desde "Editar", cargamos la tarea desde la base de datos
        if (getIntent().hasExtra("taskId")) {
            int taskId = getIntent().getIntExtra("taskId", -1);
            for (Task task : repository.getAllTasks()) {
                if (task.getId() == taskId) {
                    currentTask = task;
                    titleInput.setText(task.getTitle());
                    descriptionInput.setText(task.getDescription());
                    break;
                }
            }
        }

        saveButton.setOnClickListener(v -> {
            String title = titleInput.getText().toString().trim();
            String description = descriptionInput.getText().toString().trim();

            if (title.isEmpty()) {
                titleInput.setError("El título es obligatorio");
                return;
            }

            if (currentTask != null) {
                currentTask.setTitle(title);
                currentTask.setDescription(description);
                repository.updateTask(currentTask);
                Toast.makeText(this, "Tarea actualizada", Toast.LENGTH_SHORT).show();
            } else {
                Task newTask = new Task();
                newTask.setTitle(title);
                newTask.setDescription(description);
                newTask.setDueDate(""); // Puedes agregar un DatePicker si lo deseas
                newTask.setCompleted(false);
                repository.insertTask(newTask);
                Toast.makeText(this, "Tarea creada", Toast.LENGTH_SHORT).show();
            }
            setResult(RESULT_OK);

            finish(); // Volver al dashboard
        });
    }
}