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

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class Tela_editarAtendimento extends AppCompatActivity {
    Spinner spAluno, spDuracao, spTipo, spModalidade;

    EditText edtData, edtHorario, edtDisciplina, edtLocalLink,
            edtDescricao, edtObservacoes;

    Button btSalvarEdicaoAtendimento;
    Button btVoltar;

    ControllerAluno controllerAluno;
    ControllerAtendimento controllerAtendimento;

    ArrayList<Integer> idsAlunos = new ArrayList<>();

    int idAtendimento;
    int idProfessor;
    int idAlunoAtual;


    private void carregarSpinners() {
        String[] duracoes = {
                "Selecione",
                "30 minutos",
                "45 minutos",
                "1 hora",
                "1 hora e 30 minutos",
                "2 horas"
        };

        String[] tipos = {
                "Selecione",
                "Dúvida",
                "Orientação",
                "Revisão de conteúdo",
                "Outro"
        };

        String[] modalidades = {
                "Selecione",
                "Presencial",
                "Remoto"
        };
        ArrayAdapter<String> adapterDuracao = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, duracoes);
        adapterDuracao.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spDuracao.setAdapter(adapterDuracao);

        ArrayAdapter<String> adapterTipo = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, tipos);
        adapterTipo.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spTipo.setAdapter(adapterTipo);

        ArrayAdapter<String> adapterModalidade = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, modalidades);
        adapterModalidade.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spModalidade.setAdapter(adapterModalidade);
    }

    private void carregarAlunos() {
        ArrayList<String> nomesAlunos = new ArrayList<>();
        idsAlunos.clear();

        Cursor cursor = controllerAluno.consultarAlunos();

        if (cursor != null) {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id_aluno"));
                String nome = cursor.getString(cursor.getColumnIndexOrThrow("nome"));

                idsAlunos.add(id);
                nomesAlunos.add(nome);
            }
            cursor.close();
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, nomesAlunos);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spAluno.setAdapter(adapter);
    }

    private void carregarDadosAtendimento() {
        Cursor cursor = controllerAtendimento.buscarAtendimento(idAtendimento, idProfessor);

        if (cursor == null) {
            Toast.makeText(this, "Erro ao buscar atendimento!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        if (cursor.moveToFirst()) {
            idAlunoAtual = cursor.getInt(cursor.getColumnIndexOrThrow("id_aluno"));

            String data = cursor.getString(cursor.getColumnIndexOrThrow("data"));

            edtData.setText(FormatarData.mostrarData(data));

            edtHorario.setText(cursor.getString(cursor.getColumnIndexOrThrow("horario")));

            edtDisciplina.setText(cursor.getString(cursor.getColumnIndexOrThrow("disciplina")));

            edtLocalLink.setText(cursor.getString(cursor.getColumnIndexOrThrow("local_link")));

            edtDescricao.setText(cursor.getString(cursor.getColumnIndexOrThrow("descricao")));

            edtObservacoes.setText(cursor.getString(cursor.getColumnIndexOrThrow("observacoes")));

            selecionarSpinner(spDuracao, cursor.getString(cursor.getColumnIndexOrThrow("duracao")));

            selecionarSpinner(spTipo, cursor.getString(cursor.getColumnIndexOrThrow("tipo")));

            selecionarSpinner(spModalidade, cursor.getString(cursor.getColumnIndexOrThrow("modalidade")));

            boolean alunoEncontrado = false;
            for (int i = 0; i < idsAlunos.size(); i++) {
                if (idsAlunos.get(i) == idAlunoAtual) {
                    spAluno.setSelection(i);
                    alunoEncontrado = true;
                    break;
                }
            }
            if (!alunoEncontrado) {
                Toast.makeText(this, "Aluno não encontrado!", Toast.LENGTH_SHORT).show();
                cursor.close();
                finish();
                return;
            }
        } else {
            Toast.makeText(this, "Atendimento não encontrado!", Toast.LENGTH_SHORT).show();
            cursor.close();
            finish();
            return;
        }
        cursor.close();
    }

    private void selecionarSpinner(Spinner spinner, String valor) {
        if (valor == null) {
            return;
        }
        for (int i = 0; i < spinner.getCount(); i++) {
            if (spinner.getItemAtPosition(i).toString().equals(valor)) {
                spinner.setSelection(i);
                break;
            }
        }
    }

    private void salvarAlteracoes() {
        if (spAluno.getSelectedItem() == null || idsAlunos.isEmpty()) {
            Toast.makeText(this, "Cadastre ou selecione um estudante!", Toast.LENGTH_SHORT).show();
            return;
        }
        String data = edtData.getText().toString().trim();
        String horario = edtHorario.getText().toString().trim();
        String duracao = spDuracao.getSelectedItem().toString();
        String disciplina = edtDisciplina.getText().toString().trim();
        String tipo = spTipo.getSelectedItem().toString();
        String modalidade = spModalidade.getSelectedItem().toString();
        String localLink = edtLocalLink.getText().toString().trim();
        String descricao = edtDescricao.getText().toString().trim();
        String observacoes = edtObservacoes.getText().toString().trim();


        if (data.isEmpty() || horario.isEmpty() || descricao.isEmpty()) {
            Toast.makeText(this, "Preencha todos os campos obrigatórios!", Toast.LENGTH_SHORT).show();
            return;
        }
        if (duracao.equals("Selecione") || tipo.equals("Selecione") || modalidade.equals("Selecione")) {
            Toast.makeText(this, "Selecione as opções dos campos!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (modalidade.equals("Presencial") && localLink.isEmpty()) {
            edtLocalLink.setError("Informe o local do atendimento!");
            return;
        }

        if (modalidade.equals("Remoto") && localLink.isEmpty()) {
            edtLocalLink.setError("Informe o link do atendimento!");
            return;
        }

        if (!validarData(data)) {
            edtData.setError("Digite uma data válida (DD/MM/AAAA)");
            return;
        }

        if (!validarHorario(horario)) {
            edtHorario.setError("Digite um horário válido (HH:MM)");
            return;
        }
        int idAluno = idsAlunos.get(spAluno.getSelectedItemPosition());

        data = FormatarData.salvarData(data);

        if (data.isEmpty()) {
            edtData.setError("Erro ao converter a data!");
            return;
        }

        boolean alterado = controllerAtendimento.alterar(idAtendimento, idProfessor, idAluno, data, horario, duracao,
                disciplina, tipo, modalidade, localLink, descricao, observacoes);

        if (alterado) {
            Toast.makeText(this, "Atendimento atualizado com sucesso!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this,
                    "Não foi possível editar. Verifique se o atendimento ainda está agendado.", Toast.LENGTH_LONG).show();
        }
    }

    private boolean validarData(String data) {
        try {
            SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            formato.setLenient(false);
            Date dataConvertida = formato.parse(data);
            return dataConvertida != null;

        } catch (Exception e) {
            return false;
        }
    }

    private boolean validarHorario(String horario) {
        try {
            SimpleDateFormat formato = new SimpleDateFormat("HH:mm", Locale.getDefault());
            formato.setLenient(false);
            Date horarioConvertido = formato.parse(horario);
            return horarioConvertido != null;

        } catch (Exception e) {
            return false;
        }
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_tela_editar_atendimento);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        spAluno = findViewById(R.id.spAluno);
        spDuracao = findViewById(R.id.spDuracao);
        spTipo = findViewById(R.id.spTipo);
        spModalidade = findViewById(R.id.spModalidade);
        edtData = findViewById(R.id.edtData);
        edtHorario = findViewById(R.id.edtHorario);
        edtDisciplina = findViewById(R.id.edtDisciplina);
        edtLocalLink = findViewById(R.id.edtLocalLink);
        edtDescricao = findViewById(R.id.edtDescricao);
        edtObservacoes = findViewById(R.id.edtObservacoes);

        btSalvarEdicaoAtendimento = findViewById(R.id.btSalvarEdicaoAtendimento);
        btVoltar = findViewById(R.id.btVoltar);

        controllerAluno = new ControllerAluno(this);
        controllerAtendimento = new ControllerAtendimento(this);

        idAtendimento = getIntent().getIntExtra("id_atendimento", -1);
        idProfessor = getIntent().getIntExtra("id_professor", -1);

        if (idAtendimento == -1 || idProfessor == -1) {
            Toast.makeText(this, "Dados do atendimento não identificados!",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        carregarSpinners();
        carregarAlunos();
        carregarDadosAtendimento();

        btSalvarEdicaoAtendimento.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                salvarAlteracoes();
            }
        });

        btVoltar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Tela_editarAtendimento.this, Tela_consultaAtendimento.class);
                intent.putExtra("id_professor", idProfessor);
                startActivity(intent);
                finish();
            }
        });
    }
}
