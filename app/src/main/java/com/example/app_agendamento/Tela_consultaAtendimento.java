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
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class Tela_consultaAtendimento extends AppCompatActivity {
    EditText edtPesquisaAtendimento;
    Button btPesquisarAtendimento;
    Button btVoltarInicio;
    Spinner spFiltroSituacao;
    TextView txtQuantidadeAtendimentos;
    ListView listAtendimentos;
    ControllerAtendimento controller;
    ControllerEncaminhamento controllerEncaminhamento;
    ControllerPendencia controllerPendencia;
    ControllerDashboard controllerDashboard;
    int idProfessor;
    String filtroDashboard;
    String acaoLista;

    ArrayList<Integer> idsAtendimentos = new ArrayList<>();
    ArrayList<Integer> idsAlunos = new ArrayList<>();
    ArrayList<String> listaAtendimentos = new ArrayList<>();
    ArrayList<Integer> idsRegistros = new ArrayList<>();


    private void consultarEncaminhamentos() {
        Cursor cursor = controllerEncaminhamento.consultarPendenciasProfessor(idProfessor);
        String pesquisa = edtPesquisaAtendimento.getText().toString().toLowerCase().trim();

        idsAtendimentos.clear();
        idsRegistros.clear();
        listaAtendimentos.clear();

        if (cursor.moveToFirst()) {
            do {
                int idAtendimento = cursor.getInt(cursor.getColumnIndexOrThrow("id_atendimento"));

                String nome = cursor.getString(cursor.getColumnIndexOrThrow("nome_aluno"));

                String descricao = cursor.getString(cursor.getColumnIndexOrThrow("descricao"));

                String data = cursor.getString(cursor.getColumnIndexOrThrow("data"));
                data = FormatarData.mostrarData(data);

                String situacao = cursor.getString(cursor.getColumnIndexOrThrow("situacao"));

                String textoPesquisa = (nome + " " + descricao + " " + data).toLowerCase();

                if (textoPesquisa.contains(pesquisa)) {
                    int idEncaminhamento = cursor.getInt(cursor.getColumnIndexOrThrow("id_encaminhamento"));
                    idsAtendimentos.add(idAtendimento);
                    idsRegistros.add(idEncaminhamento);

                    listaAtendimentos.add("Estudante: " + nome +
                            "\nDescrição: " + descricao +
                            "\nData: " + data +
                            "\nSituação: " + situacao);

                }
            } while (cursor.moveToNext());
        }
        cursor.close();
        atualizarLista();
    }

    private void consultarPendencias() {
        Cursor cursor = controllerPendencia.consultarAtrasosProfessor(idProfessor);
        String pesquisa = edtPesquisaAtendimento.getText().toString().toLowerCase().trim();

        idsAtendimentos.clear();
        idsRegistros.clear();
        listaAtendimentos.clear();

        if (cursor.moveToFirst()) {
            do {
                int idAtendimento = cursor.getInt(cursor.getColumnIndexOrThrow("id_atendimento"));
                String nome = cursor.getString(cursor.getColumnIndexOrThrow("nome_aluno"));

                String descricao = cursor.getString(cursor.getColumnIndexOrThrow("descricao"));

                String dataLimite = cursor.getString(cursor.getColumnIndexOrThrow("data_limite"));
                dataLimite = FormatarData.mostrarData(dataLimite);

                String textoPesquisa = (nome + " " + descricao + " " + dataLimite).toLowerCase();

                if (textoPesquisa.contains(pesquisa)) {
                    int idPendencia = cursor.getInt(cursor.getColumnIndexOrThrow("id_pendencia"));
                    idsAtendimentos.add(idAtendimento);
                    idsRegistros.add(idPendencia);

                    listaAtendimentos.add("Estudante: " + nome +
                            "\nPendência: " + descricao +
                            "\nData limite: " + dataLimite +
                            "\nSituação: Atrasada");

                }
            } while (cursor.moveToNext());
        }
        cursor.close();
        atualizarLista();
    }

    private void consultarEstudantes() {
        Cursor cursor = controllerDashboard.consultarEstudantesAcompanhados(idProfessor);

        idsAtendimentos.clear();
        idsAlunos.clear();
        listaAtendimentos.clear();

        while (cursor.moveToNext()) {
            int idAluno = cursor.getInt(cursor.getColumnIndexOrThrow("id_aluno"));
            int idAtendimento = cursor.getInt(cursor.getColumnIndexOrThrow("id_atendimento"));

            String nome = cursor.getString(cursor.getColumnIndexOrThrow("nome"));
            String matricula = cursor.getString(cursor.getColumnIndexOrThrow("matricula"));

            int total = cursor.getInt(cursor.getColumnIndexOrThrow("total_atendimentos"));

            idsAlunos.add(idAluno);
            idsAtendimentos.add(idAtendimento);

            listaAtendimentos.add("Aluno: " + nome +
                    "\nMatrícula: " + matricula +
                    "\nAtendimentos: " + total);
        }
        cursor.close();
        atualizarLista();

    }

    private void atualizarLista() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, listaAtendimentos);
        listAtendimentos.setAdapter(adapter);
        txtQuantidadeAtendimentos.setText("Registros encontrados: " + listaAtendimentos.size());

        if (listaAtendimentos.isEmpty()) {
            Toast.makeText(this, "Nenhum registro encontrado.", Toast.LENGTH_SHORT).show();
        }
    }


    private void pesquisarAtendimentos() {
        if (filtroDashboard.equals("encaminhamentos")) {
            consultarEncaminhamentos();
            return;
        }

        if (filtroDashboard.equals("pendencias")) {
            consultarPendencias();
            return;
        }

        if (filtroDashboard.equals("estudantes")) {
            consultarEstudantes();
            return;
        }

        String pesquisa = edtPesquisaAtendimento.getText().toString();
        String situacao = spFiltroSituacao.getSelectedItem().toString();

        Cursor cursor = controller.consultarTela(idProfessor, filtroDashboard, situacao, pesquisa);
        idsAtendimentos.clear();
        listaAtendimentos.clear();

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id_atendimento"));

                String data = cursor.getString(cursor.getColumnIndexOrThrow("data"));

                String horario = cursor.getString(cursor.getColumnIndexOrThrow("horario"));

                String nomeAluno = cursor.getString(cursor.getColumnIndexOrThrow("nome_aluno"));

                String disciplina = cursor.getString(cursor.getColumnIndexOrThrow("disciplina"));

                String tipo = cursor.getString(cursor.getColumnIndexOrThrow("tipo"));

                String situacaoAtendimento = cursor.getString(cursor.getColumnIndexOrThrow("situacao"));

                if (data != null && data.length() >= 10) {
                    data = FormatarData.mostrarData(data);

                }
                if (disciplina == null || disciplina.trim().isEmpty()) {
                    disciplina = "Sem disciplina definida";
                }
                String item = "Estudante: " + nomeAluno +
                        "\nData: " + data + " às " + horario +
                        "\nDisciplina: " + disciplina + "\nTipo: " + tipo +
                        "\nSituação: " + situacaoAtendimento;

                idsAtendimentos.add(id);
                listaAtendimentos.add(item);
            } while (cursor.moveToNext());
        }
        cursor.close();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, listaAtendimentos);
        listAtendimentos.setAdapter(adapter);

        txtQuantidadeAtendimentos.setText("Atendimentos encontrados: " + listaAtendimentos.size());

        if (listaAtendimentos.isEmpty()) {
            Toast.makeText(this, "Nenhum atendimento encontrado.", Toast.LENGTH_SHORT).show();
        }
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_tela_consulta_atendimento);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        edtPesquisaAtendimento = findViewById(R.id.edtPesquisaAtendimento);
        btPesquisarAtendimento = findViewById(R.id.btPesquisarAtendimento);
        spFiltroSituacao = findViewById(R.id.spFiltroSituacao);
        txtQuantidadeAtendimentos = findViewById(R.id.txtQuantidadeAtendimentos);
        listAtendimentos = findViewById(R.id.listAtendimentos);
        btVoltarInicio = findViewById(R.id.btVoltarInicio);

        idProfessor = getIntent().getIntExtra("id_professor", -1);
        filtroDashboard = getIntent().getStringExtra("filtro_dashboard");

        if (idProfessor == -1) {
            Toast.makeText(this, "Professor não identificado.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        if (filtroDashboard == null) {
            filtroDashboard = "todos";
        }

        acaoLista = getIntent().getStringExtra("acao_lista");
        if (acaoLista == null) {
            acaoLista = "detalhes";
        }

        controller = new ControllerAtendimento(this);
        controllerEncaminhamento = new ControllerEncaminhamento(this);
        controllerPendencia = new ControllerPendencia(this);
        controllerDashboard = new ControllerDashboard(this);

        String[] situacoes = {
                "Todas",
                "Agendado",
                "Realizado conforme o previsto",
                "Realizado parcialmente",
                "Estudante não compareceu",
                "Atendimento não realizado",
                "Cancelado"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, situacoes);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        spFiltroSituacao.setAdapter(adapter);

        spFiltroSituacao.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                pesquisarAtendimentos();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });


        btPesquisarAtendimento.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pesquisarAtendimentos();

            }
        });
        listAtendimentos.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Intent intent;

                if (acaoLista.equals("editar_atendimento")) {
                    int idAtendimento = idsAtendimentos.get(position);
                    intent = new Intent(Tela_consultaAtendimento.this, Tela_editarAtendimento.class);
                    intent.putExtra("id_atendimento", idAtendimento);

                } else if (acaoLista.equals("editar_aluno")) {
                    int idAluno = idsAlunos.get(position);
                    intent = new Intent(Tela_consultaAtendimento.this, Tela_editarAluno.class);
                    intent.putExtra("id_aluno", idAluno);

                } else if (acaoLista.equals("pos_atendimento")) {
                    int idAtendimento = idsAtendimentos.get(position);
                    intent = new Intent(Tela_consultaAtendimento.this, Tela_registroPosAtendimento.class);
                    intent.putExtra("id_atendimento", idAtendimento);

                } else {
                    int idAtendimento = idsAtendimentos.get(position);
                    intent = new Intent(Tela_consultaAtendimento.this, Tela_detalhesAtendimento.class);
                    intent.putExtra("id_atendimento", idAtendimento);

                    if (filtroDashboard.equals("encaminhamentos")) {
                        intent.putExtra("tipo_detalhe", "encaminhamento");
                        intent.putExtra("id_registro", idsRegistros.get(position));

                    } else if (filtroDashboard.equals("pendencias")) {
                        intent.putExtra("tipo_detalhe", "pendencia");
                        intent.putExtra("id_registro", idsRegistros.get(position));

                    } else if (filtroDashboard.equals("estudantes")) {
                        intent.putExtra("tipo_detalhe", "estudante");
                        intent.putExtra("id_aluno", idsAlunos.get(position));

                    } else {
                        intent.putExtra("tipo_detalhe", "atendimento");
                    }
                }
                intent.putExtra("id_professor", idProfessor);
                startActivity(intent);
            }
        });
        pesquisarAtendimentos();

        btVoltarInicio.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Tela_consultaAtendimento.this, Tela_dashboardProfessor.class);
                intent.putExtra("id_professor", idProfessor);
                startActivity(intent);
                finish();
            }
        });
    }
}
