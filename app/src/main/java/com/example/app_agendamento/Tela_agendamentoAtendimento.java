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

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class Tela_agendamentoAtendimento extends AppCompatActivity {

    Spinner spAluno, spDuracao, spTipo, spModalidade;

    EditText edtData, edtHorario, edtDisciplina, edtLocalLink;
    EditText edtDescricao, edtObservacoes;

    Button btConfirmarAgendamento;

    Button btVoltarInicio;

    ControllerAluno controllerAluno;
    ControllerAtendimento controllerAtendimento;

    ArrayList<Integer> idsAlunos = new ArrayList<>();


    public void carregarAlunos() {
        ArrayList<String> nomesAlunos = new ArrayList<>();

        nomesAlunos.add("Selecione um estudante");
        idsAlunos.add(-1);

        Cursor cursor = controllerAluno.consultarAlunos();
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id_aluno"));
                String nome = cursor.getString(cursor.getColumnIndexOrThrow("nome"));

                idsAlunos.add(id);
                nomesAlunos.add(nome);
            } while (cursor.moveToNext());
        }
        cursor.close();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, nomesAlunos);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        spAluno.setAdapter(adapter);
    }

    public void carregarSpinners() {
        String[] duracoes = {
                "Selecione a duração",
                "30 minutos",
                "45 minutos",
                "1 hora",
                "1 hora e 30 minutos",
                "2 horas"
        };

        String[] tipos = {
                "Selecione o tipo",
                "Dúvida",
                "Orientação",
                "Revisão de conteúdo",
                "Outro"
        };

        String[] modalidades = {
                "Selecione a modalidade",
                "Presencial",
                "Remoto"
        };

        ArrayAdapter<String> adapterDuracao = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, duracoes);

        ArrayAdapter<String> adapterTipo = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, tipos);

        ArrayAdapter<String> adapterModalidade = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, modalidades);

        adapterDuracao.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        adapterTipo.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        adapterModalidade.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        spDuracao.setAdapter(adapterDuracao);
        spTipo.setAdapter(adapterTipo);
        spModalidade.setAdapter(adapterModalidade);

    }


    public boolean validarData(String data) {
        SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        formato.setLenient(false);

        try {
            Date dataConvertida = formato.parse(data);
            return dataConvertida != null;

        } catch (Exception e) {
            return false;
        }

    }

    public boolean validarHorario(String horario) {
        SimpleDateFormat formato = new SimpleDateFormat("HH:mm", Locale.getDefault());
        formato.setLenient(false);

        try {
            Date horarioConvertido = formato.parse(horario);
            return horarioConvertido != null;

        } catch (Exception e) {
            return false;
        }
    }

    public void limparCampos() {
        spAluno.setSelection(0);
        spDuracao.setSelection(0);
        spTipo.setSelection(0);
        spModalidade.setSelection(0);

        edtData.setText("");
        edtHorario.setText("");
        edtDisciplina.setText("");
        edtLocalLink.setText("");
        edtDescricao.setText("");
        edtObservacoes.setText("");
    }

    public void cadastrarAtendimento() {
        if (spAluno.getSelectedItemPosition() == 0 || idsAlunos.size() <= 1) {
            Toast.makeText(this, "Selecione um estudante!", Toast.LENGTH_SHORT).show();
            return;
        }
        String data = edtData.getText().toString().trim();
        String horario = edtHorario.getText().toString().trim();

        String disciplina = edtDisciplina.getText().toString().trim();
        String localLink = edtLocalLink.getText().toString().trim();
        String descricao = edtDescricao.getText().toString().trim();
        String observacoes = edtObservacoes.getText().toString().trim();

        if (data.isEmpty() || horario.isEmpty() || descricao.isEmpty()) {
            Toast.makeText(this, "Preencha os campos obrigatórios!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!validarData(data)) {
            Toast.makeText(this, "Digite uma data válida no formato DD/MM/AAAA!", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!validarHorario(horario)) {
            Toast.makeText(this, "Digite um horário válido no formato HH:MM!", Toast.LENGTH_SHORT).show();
            return;
        }
        if (spDuracao.getSelectedItemPosition() == 0 || spTipo.getSelectedItemPosition() == 0 || spModalidade.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Selecione duração, tipo e modalidade!", Toast.LENGTH_SHORT).show();
            return;
        }

        int idAluno = idsAlunos.get(spAluno.getSelectedItemPosition());

        String duracao = spDuracao.getSelectedItem().toString();
        String tipo = spTipo.getSelectedItem().toString();
        String modalidade = spModalidade.getSelectedItem().toString();

        if (localLink.isEmpty()) {
            if (modalidade.equals("Presencial")) {
                Toast.makeText(this, "Informe o local do atendimento!", Toast.LENGTH_SHORT).show();
                return;
            } else {
                Toast.makeText(this, "Informe o link do atendimento!", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        data = FormatarData.salvarData(data);

        if (data.isEmpty()) {
            Toast.makeText(this, "Erro ao converter a data!", Toast.LENGTH_SHORT).show();
            return;
        }

        int resultado = controllerAtendimento.cadastrar(idProfessor, idAluno, data, horario, duracao, disciplina,
                tipo, modalidade, localLink, descricao, observacoes);

        if (resultado != -1) {
            Toast.makeText(this, "Atendimento agendado com sucesso!", Toast.LENGTH_LONG).show();
            limparCampos();
        } else {
            Toast.makeText(this, "Erro ao cadastrar o atendimento!", Toast.LENGTH_LONG).show();
        }
    }

    int idProfessor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_tela_agendamento_atendimento);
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

        btConfirmarAgendamento = findViewById(R.id.btConfirmarAgendamento);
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
        carregarSpinners();

        btConfirmarAgendamento.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                cadastrarAtendimento();
            }
        });

        btVoltarInicio.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Tela_agendamentoAtendimento.this, Tela_dashboardProfessor.class);
                intent.putExtra("id_professor", idProfessor);
                startActivity(intent);
                finish();
            }
        });
    }
}
