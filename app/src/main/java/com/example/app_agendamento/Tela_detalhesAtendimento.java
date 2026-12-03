package com.example.app_agendamento;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class Tela_detalhesAtendimento extends AppCompatActivity {
    ListView listDetalhesAtendimentos;
    ControllerAtendimento controllerAtendimento;
    ControllerEncaminhamento controllerEncaminhamento;
    ControllerPendencia controllerPendencia;
    Button btVoltar;


    private void carregarDetalhes(int idAtendimento, int idProfessor) {
        ArrayList<String> detalhes = new ArrayList<>();
        Cursor cursor = controllerAtendimento.buscarAtendimento(idAtendimento, idProfessor);

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                detalhes.add("ESTUDANTE");
                detalhes.add(cursor.getString(cursor.getColumnIndexOrThrow("nome_aluno")));

                detalhes.add("DATA");
                detalhes.add(cursor.getString(cursor.getColumnIndexOrThrow("data")));

                detalhes.add("HORÁRIO");
                detalhes.add(cursor.getString(cursor.getColumnIndexOrThrow("horario")));

                detalhes.add("DURAÇÃO");
                detalhes.add(cursor.getString(cursor.getColumnIndexOrThrow("duracao")));

                detalhes.add("DISCIPLINA");
                detalhes.add(valorOuPadrao(cursor.getString(cursor.getColumnIndexOrThrow("disciplina"))));

                detalhes.add("TIPO DE ATENDIMENTO");
                detalhes.add(cursor.getString(cursor.getColumnIndexOrThrow("tipo")));

                detalhes.add("MODALIDADE");
                detalhes.add(cursor.getString(cursor.getColumnIndexOrThrow("modalidade")));

                detalhes.add("LOCAL OU LINK");
                detalhes.add(valorOuPadrao(cursor.getString(cursor.getColumnIndexOrThrow("local_link"))));

                detalhes.add("DESCRIÇÃO");
                detalhes.add(valorOuPadrao(cursor.getString(cursor.getColumnIndexOrThrow("descricao"))));

                detalhes.add("OBSERVAÇÕES");
                detalhes.add(valorOuPadrao(cursor.getString(cursor.getColumnIndexOrThrow("observacoes"))));

                String situacao = cursor.getString(cursor.getColumnIndexOrThrow("situacao"));

                detalhes.add("SITUAÇÃO");
                detalhes.add(situacao);

                detalhes.add("PRESENÇA DO ESTUDANTE");
                detalhes.add(valorOuPadrao(cursor.getString(cursor.getColumnIndexOrThrow("presenca"))));

                if ("Cancelado".equals(situacao)) {
                    detalhes.add("MOTIVO DO CANCELAMENTO");
                    String motivo = controllerAtendimento.buscarMotivoCancelamento(idAtendimento);
                    detalhes.add(valorOuPadrao(motivo));
                }
            } else {
                Toast.makeText(this, "Atendimento não encontrado.", Toast.LENGTH_SHORT).show();
            }
            cursor.close();
        }
        if (!detalhes.isEmpty()) {
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, detalhes);
            listDetalhesAtendimentos.setAdapter(adapter);
        }
    }

    private void carregarEncaminhamento(int idRegistro, int idProfessor) {
        ArrayList<String> detalhes = new ArrayList<>();

        Cursor cursor = controllerEncaminhamento.buscarEncaminhamento(idRegistro, idProfessor);

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                detalhes.add("ESTUDANTE");
                detalhes.add(cursor.getString(cursor.getColumnIndexOrThrow("nome_aluno")));

                detalhes.add("DATA");
                detalhes.add(cursor.getString(cursor.getColumnIndexOrThrow("data")));

                detalhes.add("DESCRIÇÃO");
                detalhes.add(valorOuPadrao(cursor.getString(cursor.getColumnIndexOrThrow("descricao"))));

                detalhes.add("SITUAÇÃO");
                detalhes.add(cursor.getString(cursor.getColumnIndexOrThrow("situacao")));
            } else {
                Toast.makeText(this, "Encaminhamento não encontrado ou acesso não permitido.", Toast.LENGTH_SHORT).show();
            }
            cursor.close();
        }
        if (!detalhes.isEmpty()) {
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, detalhes);
            listDetalhesAtendimentos.setAdapter(adapter);
        }
    }

    private void carregarPendencia(int idRegistro, int idProfessor) {
        ArrayList<String> detalhes = new ArrayList<>();
        Cursor cursor = controllerPendencia.buscarPendencia(idRegistro, idProfessor);

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                detalhes.add("ESTUDANTE");
                detalhes.add(cursor.getString(cursor.getColumnIndexOrThrow("nome_aluno")));

                detalhes.add("DATA LIMITE");
                detalhes.add(cursor.getString(cursor.getColumnIndexOrThrow("data_limite")));

                detalhes.add("DESCRIÇÃO");
                detalhes.add(valorOuPadrao(cursor.getString(cursor.getColumnIndexOrThrow("descricao"))));

                detalhes.add("SITUAÇÃO");
                detalhes.add(cursor.getString(cursor.getColumnIndexOrThrow("situacao")));
            } else {
                Toast.makeText(this, "Pendência não encontrada ou acesso não permitido.", Toast.LENGTH_SHORT).show();
            }
            cursor.close();
        }
        if (!detalhes.isEmpty()) {
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, detalhes);
            listDetalhesAtendimentos.setAdapter(adapter);
        }
    }

    private String valorOuPadrao(String valor) {
        if (valor == null || valor.trim().isEmpty()) {
            return "Não informado";
        }
        return valor;
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_tela_detalhes_atendimento);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        listDetalhesAtendimentos = findViewById(R.id.listDetalhesAtendimentos);

        controllerAtendimento = new ControllerAtendimento(this);
        controllerEncaminhamento = new ControllerEncaminhamento(this);
        controllerPendencia = new ControllerPendencia(this);

        btVoltar = findViewById(R.id.btVoltar);


        int idAtendimento = getIntent().getIntExtra("id_atendimento", -1);
        int idProfessor = getIntent().getIntExtra("id_professor", -1);

        String tipoDetalhe = getIntent().getStringExtra("tipo_detalhe");
        int idRegistro = getIntent().getIntExtra("id_registro", -1);

        if (idProfessor <= 0 || !new ControllerUsuario(this).verificarProfessor(idProfessor)) {
            Toast.makeText(this, "Acesso não permitido.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        if ("encaminhamento".equals(tipoDetalhe)) {
            if (idRegistro <= 0) {
                Toast.makeText(this, "Encaminhamento não encontrado.", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            carregarEncaminhamento(idRegistro, idProfessor);

        } else if ("pendencia".equals(tipoDetalhe)) {
            if (idRegistro <= 0) {
                Toast.makeText(this, "Pendência não encontrada.", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            carregarPendencia(idRegistro, idProfessor);

        } else {
            if (idAtendimento <= 0) {
                Toast.makeText(this, "Atendimento não encontrado.", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            carregarDetalhes(idAtendimento, idProfessor);
        }

        if ("encaminhamento".equals(tipoDetalhe)) {
            carregarEncaminhamento(idRegistro, idProfessor);

        } else if ("pendencia".equals(tipoDetalhe)) {
            carregarPendencia(idRegistro, idProfessor);

        } else {
            carregarDetalhes(idAtendimento, idProfessor);
        }

        btVoltar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Tela_detalhesAtendimento.this, Tela_dashboardProfessor.class);
                intent.putExtra("id_professor", idProfessor);
                startActivity(intent);
                finish();
            }
        });
    }
}
