package com.example.app_agendamento;

import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class Tela_cadastroAluno extends AppCompatActivity {
    Button btCadastrarAluno, btVoltar;
    Spinner spCurso;

    EditText edtNomeAluno, edtMatricula, edtEmailAluno, edtDataNascimento;

    ControllerAluno controllerAluno;
    ControllerCurso controllerCurso;

    ArrayList<Integer> idsCursos = new ArrayList<>();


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

    private void cadastrarAluno() {
        String nome = edtNomeAluno.getText().toString().trim();
        String matricula = edtMatricula.getText().toString().trim();
        String email = edtEmailAluno.getText().toString().trim();
        String dataNascimento = edtDataNascimento.getText().toString().trim();

        if (nome.isEmpty()) {
            edtNomeAluno.setError("informe o nome");
            edtNomeAluno.requestFocus();
            return;
        }
        if (matricula.isEmpty()) {
            edtMatricula.setError("Informe a matrícula");
            edtMatricula.requestFocus();
            return;
        }
        if (email.isEmpty()) {
            edtEmailAluno.setError("Informe o e-mail");
            edtEmailAluno.requestFocus();
            return;
        }
        if (dataNascimento.isEmpty()) {
            edtDataNascimento.setError("Informe a data de nascimento");
            edtDataNascimento.requestFocus();
            return;
        }
        int posicao = spCurso.getSelectedItemPosition();

        if (posicao == 0) {
            Toast.makeText(this, "Selecione um curso", Toast.LENGTH_SHORT).show();
            return;
        }
        int idCurso = idsCursos.get(posicao);
        boolean resultado = controllerAluno.cadastrar(nome, matricula, email, dataNascimento, idCurso);

        if (resultado) {
            Toast.makeText(this, "Aluno cadastrado com sucesso!", Toast.LENGTH_SHORT).show();

            edtNomeAluno.setText("");
            edtMatricula.setText("");
            edtEmailAluno.setText("");
            edtDataNascimento.setText("");
            spCurso.setSelection(0);
        } else {
            Toast.makeText(this, "Matrícula já cadastrada ou erro ao cadastrar", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_tela_cadastro_aluno);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        btCadastrarAluno = findViewById(R.id.btCadastrarAluno);
        btVoltar = findViewById(R.id.btVoltar);
        spCurso = findViewById(R.id.spCurso);
        edtNomeAluno = findViewById(R.id.edtNomeAluno);
        edtMatricula = findViewById(R.id.edtMatricula);
        edtEmailAluno = findViewById(R.id.edtEmailAluno);
        edtDataNascimento = findViewById(R.id.edtDataNascimento);

        controllerAluno = new ControllerAluno(this);
        controllerCurso = new ControllerCurso(this);

        carregarCursos();

        btCadastrarAluno.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cadastrarAluno();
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