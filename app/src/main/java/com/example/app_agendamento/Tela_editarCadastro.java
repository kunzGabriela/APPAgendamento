package com.example.app_agendamento;

import android.content.Intent;
import android.database.Cursor;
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

public class Tela_editarCadastro extends AppCompatActivity {
    EditText edtNomeEditar, edtSiapeEditar, edtEmailEditar;
    EditText edtNovaSenha, edtConfirmarSenha;
    Button btSalvarAlteracao;

    Button btVoltarInicio;

    ControllerProfessor controllerProfessor;
    ControllerUsuario controllerUsuario;

    int idProfessor;


    public void carregarDadosProfessor() {
        Cursor cursor = controllerProfessor.buscarProfessor(idProfessor);

        if (cursor.moveToFirst()) {
            edtNomeEditar.setText(cursor.getString(cursor.getColumnIndexOrThrow("nome")));

            edtSiapeEditar.setText(cursor.getString(cursor.getColumnIndexOrThrow("siape")));

            edtEmailEditar.setText(cursor.getString(cursor.getColumnIndexOrThrow("email")));
        }
        cursor.close();
    }

    public void salvarAlteracoes() {
        String nome = edtNomeEditar.getText().toString().trim();
        String siape = edtSiapeEditar.getText().toString().trim();
        String email = edtEmailEditar.getText().toString().trim();
        String senha = edtNovaSenha.getText().toString().trim();
        String confirmarSenha = edtConfirmarSenha.getText().toString().trim();

        if (nome.isEmpty() || siape.isEmpty()) {
            Toast.makeText(this, "Preencha o nome e o SIAPE!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!email.contains("@") || !email.contains(".")) {
            Toast.makeText(this, "Digite um e-mail válido!", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!senha.isEmpty() || !confirmarSenha.isEmpty()) {
            if (senha.isEmpty() || confirmarSenha.isEmpty()) {
                Toast.makeText(this, "Preencha os dois campos de senha!", Toast.LENGTH_SHORT).show();
                return;
            }
            if (senha.length() < 6) {
                Toast.makeText(this, "A senha deve ter pelo menos 6 caracteres!", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!senha.equals(confirmarSenha)) {
                Toast.makeText(this, "As senhas não são iguais!", Toast.LENGTH_SHORT).show();
                return;
            }
        }
        boolean resultado = controllerProfessor.alterar(idProfessor, nome, siape, email);
        if (!resultado) {
            Toast.makeText(this, "SIAPE já cadastrado ou erro ao alterar os dados!", Toast.LENGTH_LONG).show();
            return;
        }
        if (!senha.isEmpty()) {
            boolean senhaAlterada = controllerUsuario.alterarSenha(idProfessor, senha);

            if (!senhaAlterada) {
                Toast.makeText(this, "Dados alterados, mas ocorreu um erro ao atualizar a senha.", Toast.LENGTH_LONG).show();
                return;
            }
        }
        Toast.makeText(this, "Cadastro atualizado com sucesso!", Toast.LENGTH_LONG).show();
        finish();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_tela_editar_cadastro);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        edtNomeEditar = findViewById(R.id.edtNomeEditar);
        edtSiapeEditar = findViewById(R.id.edtSiapeEditar);
        edtEmailEditar = findViewById(R.id.edtEmailEditar);
        edtNovaSenha = findViewById(R.id.edtNovaSenha);
        edtConfirmarSenha = findViewById(R.id.edtConfirmarSenha);
        btSalvarAlteracao = findViewById(R.id.btSalvarAlteracao);
        btVoltarInicio = findViewById(R.id.btVoltarInicio);


        controllerProfessor = new ControllerProfessor(this);
        controllerUsuario = new ControllerUsuario(this);

        idProfessor = getIntent().getIntExtra("id_professor", -1);

        if (idProfessor != -1) {
            carregarDadosProfessor();
        } else {
            Toast.makeText(this, "Professor não identificado!", Toast.LENGTH_SHORT).show();
            finish();
        }

        btSalvarAlteracao.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                salvarAlteracoes();
            }
        });

        btVoltarInicio.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
}