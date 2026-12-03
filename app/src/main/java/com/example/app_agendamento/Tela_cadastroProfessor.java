package com.example.app_agendamento;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class Tela_cadastroProfessor extends AppCompatActivity {

    EditText edtNomeProfessor, edtSiape, edtEmailProfessor;
    EditText edtSenhaProfessor, edtConfirmarSenhaProfessor;

    Button btSalvarProfessor, btVoltarLogin;

    ControllerProfessor controllerProfessor;

    public void cadastrarProfessor() {
        String nome = edtNomeProfessor.getText().toString().trim();
        String siape = edtSiape.getText().toString().trim();
        String email = edtEmailProfessor.getText().toString().trim();
        String senha = edtSenhaProfessor.getText().toString().trim();
        String confirmarSenha = edtConfirmarSenhaProfessor.getText().toString().trim();

        if (nome.isEmpty() || siape.isEmpty() || email.isEmpty() || senha.isEmpty() || confirmarSenha.isEmpty()) {
            Toast.makeText(this, "Preencha todos os campos!", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!email.contains("@") || !email.contains(".")) {
            Toast.makeText(this, "Digite um e-mail válido!", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!senha.equals(confirmarSenha)) {
            Toast.makeText(this, "As senhas não são iguais!", Toast.LENGTH_SHORT).show();
            return;
        }
        boolean resultado = controllerProfessor.cadastrar(nome, siape, email, senha);

        if (resultado) {
            Toast.makeText(this, "Professor cadastrado com sucesso!", Toast.LENGTH_LONG).show();
            finish();
        } else {
            Toast.makeText(this, "Não foi possível cadastrar. Verifique se o SIAPE já está cadastrado.", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_cadastro_professor);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        edtNomeProfessor = findViewById(R.id.edtNomeProfessor);
        edtSiape = findViewById(R.id.edtSiape);
        edtEmailProfessor = findViewById(R.id.edtEmailProfessor);
        edtSenhaProfessor = findViewById(R.id.edtSenhaProfessor);
        edtConfirmarSenhaProfessor = findViewById(R.id.edtConfirmarSenhaProfessor);

        btSalvarProfessor = findViewById(R.id.btSalvarProfessor);
        btVoltarLogin = findViewById(R.id.btVoltarLogin);

        controllerProfessor = new ControllerProfessor(this);

        btSalvarProfessor.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cadastrarProfessor();
            }
        });

        btVoltarLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
}