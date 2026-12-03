package com.example.app_agendamento;

import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.content.Intent;

public class Tela_dashboardProfessor extends AppCompatActivity {
    Button btNovoAgendamento;
    Button btCadastrarAluno, btCancelarAtendimento, btConsultarAtendimento;
    Button btDetalhesAtendimento, btEditarAluno, btEditarAtendimento;
    Button btEditarCadastro, btRegistroPosAtendimento;

    AppCompatButton btAtendimentosHoje, btProximosAtendimentos, btAtendimentosRealizados, btEncaminhamentosPendentes, btAtendimentosCancelados, btPendenciasAtrasadas, btEstudantesAcompanhados;
    TextView tvVerTodos;
    TextView tvDataAtendimento1, tvAlunoAtendimento1, tvDescricaoAtendimento1;
    TextView tvDataAtendimento2, tvAlunoAtendimento2, tvDescricaoAtendimento2;

    TextView tvSaudacao;

    LinearLayout cardAtendimento1, cardAtendimento2;
    ControllerDashboard controller;
    int idProfessor;
    int idAtendimento1 = -1;
    int idAtendimento2 = -1;


    private void carregarDados() {
        int hoje = controller.atendimentosHoje(idProfessor);
        Cursor cursorProximos = controller.proximosAtendimentos(idProfessor);
        int proximos = 0;

        if (cursorProximos.moveToFirst()) {
            proximos = cursorProximos.getInt(0);
        }
        cursorProximos.close();

        int realizados = controller.atendimentosRealizados(idProfessor);
        int encaminhamentos = controller.encaminhamentosPendentes(idProfessor);
        int cancelados = controller.atendimentosCancelados(idProfessor);
        int atrasadas = controller.pendenciasAtrasadas(idProfessor);
        int estudantes = controller.estudantesAcompanhados(idProfessor);

        btAtendimentosHoje.setText("Atendimentos hoje: " + hoje);
        btProximosAtendimentos.setText("Próximos atendimentos: " + proximos);
        btAtendimentosRealizados.setText("Atendimentos realizados: " + realizados);
        btEncaminhamentosPendentes.setText("Encaminhamentos pendentes: " + encaminhamentos);
        btAtendimentosCancelados.setText("Atendimentos cancelados: " + cancelados);
        btPendenciasAtrasadas.setText("Pendências atrasadas: " + atrasadas);
        btEstudantesAcompanhados.setText("Estudantes acompanhados: " + estudantes);

        carregarCards();
    }

    private void preencherCard(Cursor cursor, TextView tvData, TextView tvAluno, TextView tvDescricao) {
        String data = cursor.getString(cursor.getColumnIndexOrThrow("data"));
        String horario = cursor.getString(cursor.getColumnIndexOrThrow("horario"));
        String duracao = cursor.getString(cursor.getColumnIndexOrThrow("duracao"));
        String nomeAluno = cursor.getString(cursor.getColumnIndexOrThrow("nome_aluno"));
        String disciplina = cursor.getString(cursor.getColumnIndexOrThrow("disciplina"));
        String modalidade = cursor.getString(cursor.getColumnIndexOrThrow("modalidade"));

        if (data != null && data.length() >= 10) {
            data = data.substring(8, 10) + "/" + data.substring(5, 7) + "/" + data.substring(0, 4);
        }
        tvData.setText(data + " · " + horario + " · " + duracao);
        tvAluno.setText(nomeAluno);

        if (disciplina == null || disciplina.isEmpty()) {
            disciplina = "Sem disciplina definida";
        }
        tvDescricao.setText(disciplina + " · " + modalidade);
    }

    private void carregarCards() {
        Cursor cursor = controller.consultarProximosAtendimentos(idProfessor);
        idAtendimento1 = -1;
        idAtendimento2 = -1;

        if (cursor.moveToFirst()) {
            idAtendimento1 = cursor.getInt(cursor.getColumnIndexOrThrow("id_atendimento"));
            preencherCard(cursor, tvDataAtendimento1, tvAlunoAtendimento1, tvDescricaoAtendimento1);
            cardAtendimento1.setVisibility(View.VISIBLE);

            if (cursor.moveToNext()) {
                idAtendimento2 = cursor.getInt(cursor.getColumnIndexOrThrow("id_atendimento"));
                preencherCard(cursor, tvDataAtendimento2, tvAlunoAtendimento2, tvDescricaoAtendimento2);
                cardAtendimento2.setVisibility(View.VISIBLE);
            } else {
                cardAtendimento2.setVisibility(View.GONE);
            }
        } else {
            cardAtendimento1.setVisibility(View.GONE);
            cardAtendimento2.setVisibility(View.GONE);
        }
        cursor.close();
    }

    private void abrirConsulta(String filtro) {
        Intent intent = new Intent(this, Tela_consultaAtendimento.class);
        intent.putExtra("id_professor", idProfessor);
        intent.putExtra("filtro_dashboard", filtro);

        startActivity(intent);
    }

    private void abrirConsulta(String filtro, String acao) {
        Intent intent = new Intent(Tela_dashboardProfessor.this, Tela_consultaAtendimento.class);
        intent.putExtra("id_professor", idProfessor);
        intent.putExtra("filtro_dashboard", filtro);
        intent.putExtra("acao_lista", acao);
        startActivity(intent);
    }

    private void abrirDetalhes(int idAtendimento) {
        Intent intent = new Intent(this, Tela_detalhesAtendimento.class);
        intent.putExtra("id_atendimento", idAtendimento);
        intent.putExtra("id_professor", idProfessor);

        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarDados();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_tela_dashboard_professor);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        btNovoAgendamento = findViewById(R.id.btNovoAgendamento);
        btCadastrarAluno = findViewById(R.id.btCadastrarAluno);
        btCancelarAtendimento = findViewById(R.id.btCancelarAtendimento);
        btConsultarAtendimento = findViewById(R.id.btConsultarAtendimento);
        btDetalhesAtendimento = findViewById(R.id.btDetalhesAtendimento);
        btEditarAluno = findViewById(R.id.btEditarAluno);
        btEditarAtendimento = findViewById(R.id.btEditarAtendimento);
        btEditarCadastro = findViewById(R.id.btEditarCadastro);
        btRegistroPosAtendimento = findViewById(R.id.btRegistroPosAtendimento);

        btAtendimentosHoje = findViewById(R.id.btAtendimentosHoje);
        btProximosAtendimentos = findViewById(R.id.btProximosAtendimentos);
        btAtendimentosRealizados = findViewById(R.id.btAtendimentosRealizados);
        btEncaminhamentosPendentes = findViewById(R.id.btEncaminhamentosPendentes);
        btAtendimentosCancelados = findViewById(R.id.btAtendimentosCancelados);
        btPendenciasAtrasadas = findViewById(R.id.btPendenciasAtrasadas);
        btEstudantesAcompanhados = findViewById(R.id.btEstudantesAcompanhados);

        tvVerTodos = findViewById(R.id.tvVerTodos);

        cardAtendimento1 = findViewById(R.id.cardAtendimento1);
        cardAtendimento2 = findViewById(R.id.cardAtendimento2);

        tvDataAtendimento1 = findViewById(R.id.tvDataAtendimento1);
        tvAlunoAtendimento1 = findViewById(R.id.tvAlunoAtendimento1);
        tvDescricaoAtendimento1 = findViewById(R.id.tvDescricaoAtendimento1);

        tvDataAtendimento2 = findViewById(R.id.tvDataAtendimento2);
        tvAlunoAtendimento2 = findViewById(R.id.tvAlunoAtendimento2);
        tvDescricaoAtendimento2 = findViewById(R.id.tvDescricaoAtendimento2);



        idProfessor = getIntent().getIntExtra("id_professor", -1);
        if (idProfessor == -1) {
            Toast.makeText(this, "Professor não identificado.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        ControllerUsuario controllerUsuario = new ControllerUsuario(this);
        if (!controllerUsuario.verificarProfessor(idProfessor)) {
            Toast.makeText(this, "Acesso não autorizado!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        controller = new ControllerDashboard(this);

        tvSaudacao = findViewById(R.id.tvSaudacao);

        ControllerProfessor controllerProfessor = new ControllerProfessor(this);
        String nome = controllerProfessor.buscarNomeProfessor(idProfessor);
        tvSaudacao.setText("Olá, professora " + nome + "!");

        btNovoAgendamento.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Tela_dashboardProfessor.this, Tela_agendamentoAtendimento.class);
                intent.putExtra("id_professor", idProfessor);
                startActivity(intent);
            }
        });

        btCadastrarAluno.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent( Tela_dashboardProfessor.this, Tela_cadastroAluno.class);
                intent.putExtra("id_professor", idProfessor);
                startActivity(intent);
            }
        });

        btCancelarAtendimento.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Tela_dashboardProfessor.this, Tela_cancelarAtendimento.class);
                intent.putExtra("id_professor", idProfessor);
                startActivity(intent);
            }
        });

        btConsultarAtendimento.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                abrirConsulta("todos");
            }
        });

        btDetalhesAtendimento.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                abrirConsulta("todos", "detalhes");
            }
        });

        btEditarAtendimento.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                abrirConsulta("todos", "editar_atendimento");
            }
        });

        btRegistroPosAtendimento.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                abrirConsulta("todos", "pos_atendimento");
            }
        });

        btEditarAluno.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                abrirConsulta("estudantes", "editar_aluno");
            }
        });

        btEditarCadastro.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Tela_dashboardProfessor.this, Tela_editarCadastro.class);
                intent.putExtra("id_professor", idProfessor);
                startActivity(intent);
            }
        });

        btAtendimentosHoje.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                abrirConsulta("hoje");
            }
        });

        btProximosAtendimentos.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                abrirConsulta("proximos");
            }
        });

        btAtendimentosRealizados.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                abrirConsulta("realizados");
            }
        });

        btEncaminhamentosPendentes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                abrirConsulta("encaminhamentos");
            }
        });

        btAtendimentosCancelados.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                abrirConsulta("cancelados");
            }
        });

        btPendenciasAtrasadas.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                abrirConsulta("pendencias");
            }
        });

        btEstudantesAcompanhados.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                abrirConsulta("estudantes");
            }
        });

        tvVerTodos.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                abrirConsulta("todos");
            }
        });

        cardAtendimento1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (idAtendimento1 != -1) {
                    abrirDetalhes(idAtendimento1);
                }
            }
        });

        cardAtendimento2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (idAtendimento2 != -1) {
                    abrirDetalhes(idAtendimento2);
                }
            }
        });
    }
}
