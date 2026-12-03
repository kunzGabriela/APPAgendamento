package com.example.app_agendamento;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class Tela_cancelarAtendimento extends AppCompatActivity {
    Spinner spAluno;
    ListView listAtendimentosCancelamento;
    EditText edtMotivoCancelamento;
    Button btConfirmarCancelamento;

    Button btVoltarInicio;


    ControllerAluno controllerAluno;
    ControllerAtendimento controllerAtendimento;

    ArrayList<Integer> idsAlunos = new ArrayList<>();
    ArrayList<Integer> idsAtendimentos = new ArrayList<>();
    ArrayList<String> listaAtendimentos = new ArrayList<>();

    int idProfessor;
    int idAlunoSelecionado = -1;
    int idAtendimentoSelecionado = -1;


    private void carregarAlunos() {
        ArrayList<String> nomesAlunos = new ArrayList<>();
        idsAlunos.clear();

        Cursor cursor = controllerAluno.consultarAlunos();
        if (cursor.moveToFirst()) {
            do {
                int idAluno = cursor.getInt(cursor.getColumnIndexOrThrow("id_aluno"));
                String nome = cursor.getString(cursor.getColumnIndexOrThrow("nome"));

                idsAlunos.add(idAluno);
                nomesAlunos.add(nome);
            } while (cursor.moveToNext());

        }
        cursor.close();
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, nomesAlunos);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spAluno.setAdapter(adapter);

        if (nomesAlunos.isEmpty()) {
            Toast.makeText(this, "Nenhum estudante cadastrado", Toast.LENGTH_SHORT).show();
        }
    }

    private void carregarAtendimentos() {
        idsAtendimentos.clear();
        listaAtendimentos.clear();
        idAtendimentoSelecionado = -1;

        Cursor cursor = controllerAtendimento.consultarAgendamentosAluno(idAlunoSelecionado, idProfessor);
        if (cursor.moveToFirst()) {
            do {
                int idAtendimento = cursor.getInt(cursor.getColumnIndexOrThrow("id_atendimento"));

                String data = cursor.getString(cursor.getColumnIndexOrThrow("data"));

                String horario = cursor.getString(cursor.getColumnIndexOrThrow("horario"));

                String disciplina = cursor.getString(cursor.getColumnIndexOrThrow("disciplina"));

                String tipo = cursor.getString(cursor.getColumnIndexOrThrow("tipo"));

                idsAtendimentos.add(idAtendimento);

                listaAtendimentos.add("Data: " + data +
                        "\nHorário: " + horario +
                        "\nDisciplina: " + disciplina +
                        "\nTipo: " + tipo
                );
            } while (cursor.moveToNext());
        }
        cursor.close();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, listaAtendimentos);
        listAtendimentosCancelamento.setAdapter(adapter);

        if (listaAtendimentos.isEmpty()) {
            Toast.makeText(this, "Esse estudante não possui atendimentos agendados", Toast.LENGTH_SHORT).show();
        }
    }

    private void cancelarAtendimento() {
        if (idAtendimentoSelecionado == -1) {
            Toast.makeText(this, "Selecione um atendimento", Toast.LENGTH_SHORT).show();
            return;
        }
        String motivo = edtMotivoCancelamento.getText().toString().trim();
        if (motivo.isEmpty()) {
            edtMotivoCancelamento.setError("Informe o motivo do cancelamento");
            edtMotivoCancelamento.requestFocus();
            return;
        }
        boolean cancelado = controllerAtendimento.cancelar(idAtendimentoSelecionado, idProfessor, motivo);

        if (cancelado) {
            Toast.makeText(this, "Atendimento cancelado com sucesso", Toast.LENGTH_SHORT).show();
            edtMotivoCancelamento.setText("");
            idAtendimentoSelecionado = -1;
            carregarAtendimentos();
        } else {
            Toast.makeText(this, "Não foi possível cancelar o atendimento.", Toast.LENGTH_SHORT).show();
        }
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_tela_cancelar_atendimento);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        spAluno = findViewById(R.id.spAluno);
        listAtendimentosCancelamento = findViewById(R.id.listAtendimentosCancelamento);
        edtMotivoCancelamento = findViewById(R.id.edtMotivoCancelamento);
        btConfirmarCancelamento = findViewById(R.id.btConfirmarCancelamento);
        btVoltarInicio = findViewById(R.id.btVoltarInicio);

        controllerAluno = new ControllerAluno(this);
        controllerAtendimento = new ControllerAtendimento(this);

        idProfessor = getIntent().getIntExtra("id_professor", -1);

        if (idProfessor == -1) {
            Toast.makeText(this, "Professor não identificado!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        carregarAlunos();

        spAluno.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (!idsAlunos.isEmpty()) {
                    idAlunoSelecionado = idsAlunos.get(position);
                    carregarAtendimentos();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                idAlunoSelecionado = -1;
            }
        });

        listAtendimentosCancelamento.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                idAtendimentoSelecionado = idsAtendimentos.get(position);
                Toast.makeText(Tela_cancelarAtendimento.this, "Atendimento selecionado", Toast.LENGTH_SHORT).show();
            }
        });

        btConfirmarCancelamento.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                cancelarAtendimento();
            }
        });

        btVoltarInicio.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Tela_cancelarAtendimento.this, Tela_dashboardProfessor.class);
                intent.putExtra("id_professor", idProfessor);
                startActivity(intent);
                finish();
            }
        });
    }
}
