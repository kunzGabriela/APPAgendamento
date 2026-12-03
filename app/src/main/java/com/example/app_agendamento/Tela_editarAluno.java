package com.example.app_agendamento;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class Tela_editarAluno extends AppCompatActivity {

    EditText edtNomeAluno, edtMatricula, edtEmailAluno, edtDataNascimento;
    Spinner spCurso;
    Button btEditarAluno;

    Button btVoltar;

    ControllerAluno controle;
    ControllerCurso controllerCurso;
    ArrayList<Integer> idsCursos = new ArrayList<>();
    int id_aluno;


    private void carregarCursos() {
        ArrayList<String> nomesCursos = new ArrayList<>();
        idsCursos.clear();

        nomesCursos.add("Selecione o curso");
        idsCursos.add(-1);

        Cursor cursor = controllerCurso.consultarCursos();

        if (cursor.moveToFirst()) {
            do {
                int idCurso = cursor.getInt(cursor.getColumnIndexOrThrow("id_curso"));
                String nomeCurso = cursor.getString(cursor.getColumnIndexOrThrow("nome"));

                idsCursos.add(idCurso);
                nomesCursos.add(nomeCurso);

            } while (cursor.moveToNext());
        }
        cursor.close();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, nomesCursos);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        spCurso.setAdapter(adapter);
    }

    private void carregarDadosAluno() {
        Cursor cursor = controle.buscarAluno(id_aluno);

        if (cursor.moveToFirst()) {
            edtNomeAluno.setText(cursor.getString(cursor.getColumnIndexOrThrow("nome")));

            edtMatricula.setText(cursor.getString(cursor.getColumnIndexOrThrow("matricula")));

            edtEmailAluno.setText(cursor.getString(cursor.getColumnIndexOrThrow("email")));

            edtDataNascimento.setText(cursor.getString(cursor.getColumnIndexOrThrow("dataNascimento")));

            int idCursoAtual = cursor.getInt(cursor.getColumnIndexOrThrow("id_curso"));

            for (int i = 0; i < idsCursos.size(); i++) {
                if (idsCursos.get(i) == idCursoAtual) {
                    spCurso.setSelection(i);
                    break;
                }
            }
        } else {
            Toast.makeText(this, "Aluno não encontrado!", Toast.LENGTH_SHORT).show();

            finish();
        }
        cursor.close();
    }


    public void editarAluno() {
        String nome = edtNomeAluno.getText().toString().trim();
        String matricula = edtMatricula.getText().toString().trim();
        String email = edtEmailAluno.getText().toString().trim();
        String dataNascimento = edtDataNascimento.getText().toString().trim();

        if (id_aluno == -1) {
            Toast.makeText(this, "Aluno não identificado!", Toast.LENGTH_SHORT).show();
            return;
        }
        if (nome.isEmpty() || matricula.isEmpty() || email.isEmpty() || dataNascimento.isEmpty()) {
            Toast.makeText(this, "Preencha todos os campos!", Toast.LENGTH_SHORT).show();
            return;
        }
        int posicao = spCurso.getSelectedItemPosition();
        if (posicao == 0) {
            Toast.makeText(this, "Selecione um curso!", Toast.LENGTH_SHORT).show();
            return;
        }
        int idCurso = idsCursos.get(posicao);
        boolean resultado = controle.editar(id_aluno, nome, matricula, email, dataNascimento, idCurso);

        if (resultado) {
            Toast.makeText(this, "Aluno atualizado com sucesso!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Erro ao atualizar aluno!", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_tela_editar_aluno);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        edtNomeAluno = findViewById(R.id.edtNomeAluno);
        edtMatricula = findViewById(R.id.edtMatricula);
        edtEmailAluno = findViewById(R.id.edtEmailAluno);
        edtDataNascimento = findViewById(R.id.edtDataNascimento);

        spCurso = findViewById(R.id.spCurso);
        btEditarAluno = findViewById(R.id.btEditarAluno);
        btVoltar = findViewById(R.id.btVoltar);

        controle = new ControllerAluno(this);
        controllerCurso = new ControllerCurso(this);

        id_aluno = getIntent().getIntExtra("id_aluno", -1);
        if (id_aluno == -1) {
            Toast.makeText(this, "Aluno não identificado!", Toast.LENGTH_SHORT).show();

            finish();
            return;
        }
        carregarCursos();
        carregarDadosAluno();

        btEditarAluno.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                editarAluno();
            }
        });

        btVoltar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
}