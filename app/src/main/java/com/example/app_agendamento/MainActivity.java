package com.example.app_agendamento;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {
    EditText edtUsuario, edtSenha;
    Button btEntrar, btCadastrarProfessor;

    ControllerUsuario controllerUsuario;

    public void validarLogin() {
        String login = edtUsuario.getText().toString().trim();
        String senha = edtSenha.getText().toString().trim();

        if (login.isEmpty() || senha.isEmpty()) {
            Toast.makeText(this, "Preencha o usuário e a senha!", Toast.LENGTH_SHORT).show();
            return;
        }
        int idProfessor = controllerUsuario.validarLogin(login, senha);

        if (idProfessor != -1) {
            Toast.makeText(this, "Login realizado com sucesso!", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(MainActivity.this, Tela_dashboardProfessor.class);
            intent.putExtra("id_professor", idProfessor);

            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Usuário ou senha incorretos!", Toast.LENGTH_SHORT).show();
        }
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        edtUsuario = findViewById(R.id.edtUsuario);
        edtSenha = findViewById(R.id.edtSenha);
        btEntrar = findViewById(R.id.btEntrar);
        btCadastrarProfessor = findViewById(R.id.btCadastrarProfessor);

        controllerUsuario = new ControllerUsuario(this);

        btCadastrarProfessor.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, Tela_cadastroProfessor.class);
                startActivity(intent);
            }
        });

        btEntrar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                validarLogin();
            }
        });
    }
}