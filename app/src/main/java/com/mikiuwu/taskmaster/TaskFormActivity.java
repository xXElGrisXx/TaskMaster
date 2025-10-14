package com.mikiuwu.taskmaster;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import com.mikiuwu.taskmaster.models.Task;

public class TaskFormActivity extends AppCompatActivity {

    private EditText titleInput, descriptionInput;
    private int editIndex = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_form);

        titleInput = findViewById(R.id.titleInput);
        descriptionInput = findViewById(R.id.descriptionInput);
        Button saveButton = findViewById(R.id.saveButton);

        // Si viene desde "Editar", cargamos los datos
        if (getIntent().hasExtra("index")) {
            editIndex = getIntent().getIntExtra("index", -1);
            titleInput.setText(getIntent().getStringExtra("title"));
            descriptionInput.setText(getIntent().getStringExtra("description"));
        }

        saveButton.setOnClickListener(this::onClick);
    }

    private void onClick(View v) {
        String title = titleInput.getText().toString().trim();
        String description = descriptionInput.getText().toString().trim();

        if (!title.isEmpty()) {
            if (editIndex >= 0) {
                // Editar tarea existente
                DashboardActivity.taskList.get(editIndex).setTitle(title);
                DashboardActivity.taskList.get(editIndex).setDescription(description);
            } else {
                // Crear nueva tarea
                DashboardActivity.taskList.add(new Task(title, description));
            }
            finish(); // Volver al dashboard
        } else {
            titleInput.setError("El título es obligatorio");
        }
    }
}