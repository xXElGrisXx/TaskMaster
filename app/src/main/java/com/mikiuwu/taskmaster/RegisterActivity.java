package com.mikiuwu.taskmaster;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.mikiuwu.taskmaster.models.User;
import com.mikiuwu.taskmaster.repositories.UserRepository;

public class RegisterActivity extends AppCompatActivity {

    private EditText usernameInput, passwordInput;
    private UserRepository repository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        usernameInput = findViewById(R.id.username);
        passwordInput = findViewById(R.id.password);
        Button registerButton = findViewById(R.id.registerButton);

        repository = new UserRepository(this);

        registerButton.setOnClickListener(v -> {
            String username = usernameInput.getText().toString().trim();
            String password = passwordInput.getText().toString().trim();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                if (repository.userExists(username)) {
                    Toast.makeText(this, "El usuario ya existe", Toast.LENGTH_SHORT).show();
                    return;
                }

                long result = repository.registerUser(new User(username, password));
                if (result != -1) {
                    Toast.makeText(this, "Usuario registrado", Toast.LENGTH_SHORT).show();
                    finish(); // volver al login
                } else {
                    Toast.makeText(this, "Error al registrar", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(this, "Error inesperado: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}