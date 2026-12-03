package com.example.app_agendamento;

import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class Tela_registroPosAtendimento extends AppCompatActivity {
    ListView listResumoPosAtendimento;

    Spinner spSituacaoAtendimento;

    EditText edtAssuntoTratado, edtObservacoesPosAtendimento;

    RadioGroup rgPresencaAluno;

    RadioButton rbCompareceu, rbNaoCompareceu;

    Button btSalvarPosAtendimento;

    ControllerPos_atendimento controllerPos;
    ControllerAtendimento controllerAtendimento;
    ControllerAtendimento_aluno controllerAtendimentoAluno;

    int idAtendimento;
    int idProfessor;


    public void salvarPosAtendimento() {
        if (idAtendimento == -1 || idProfessor == -1) {
            Toast.makeText(this, "Atendimento não identificado!", Toast.LENGTH_SHORT).show();
            return;
        }
        if (spSituacaoAtendimento.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Selecione a situação do atendimento!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (rgPresencaAluno.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, "Selecione a presença do estudante!", Toast.LENGTH_SHORT).show();
            return;
        }
        String situacao = spSituacaoAtendimento.getSelectedItem().toString();
        String assunto = edtAssuntoTratado.getText().toString().trim();
        String observacoes = edtObservacoesPosAtendimento.getText().toString().trim();

        if (assunto.isEmpty()) {
            Toast.makeText(this, "Informe o assunto tratado!", Toast.LENGTH_SHORT).show();
            return;
        }

        String presenca;

        if (rbCompareceu.isChecked()) {
            presenca = "Compareceu";
        } else {
            presenca = "Não compareceu";
        }

        boolean resultado = controllerPos.registrarResultado(idAtendimento, assunto, observacoes);
        if (!resultado) {
            Toast.makeText(this, "Erro ao salvar o resultado!", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean situacaoAtualizada = controllerAtendimento.atualizarSituacao(idAtendimento, situacao);
        if (!situacaoAtualizada) {
            Toast.makeText(this, "Erro ao atualizar a situação!", Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(this, "ID: " + idAtendimento + " | Presença: " + presenca, Toast.LENGTH_LONG).show();
        boolean presencaAtualizada = controllerAtendimentoAluno.atualizarPresenca(idAtendimento, presenca);
        if (!presencaAtualizada) {
            Toast.makeText(this, "Erro ao atualizar a presença!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (spSituacaoAtendimento.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Selecione a situação do atendimento!", Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(this, "Registro salvo com sucesso!", Toast.LENGTH_SHORT).show();

        finish();
    }

    private void carregarResumoAtendimento() {
        Cursor cursor = controllerAtendimento.buscarAtendimento(idAtendimento, idProfessor);
        ArrayList<String> lista = new ArrayList<>();

        if (cursor.moveToFirst()) {
            String nome = cursor.getString(cursor.getColumnIndexOrThrow("nome_aluno"));

            String matricula = cursor.getString(cursor.getColumnIndexOrThrow("matricula"));

            String data = cursor.getString(cursor.getColumnIndexOrThrow("data"));

            String horario = cursor.getString(cursor.getColumnIndexOrThrow("horario"));

            String disciplina = cursor.getString(cursor.getColumnIndexOrThrow("disciplina"));

            String tipo = cursor.getString(cursor.getColumnIndexOrThrow("tipo"));

            String modalidade = cursor.getString(cursor.getColumnIndexOrThrow("modalidade"));

            lista.add("Estudante: " + nome +
                    "\nMatrícula: " + matricula +
                    "\nData: " + data +
                    "\nHorário: " + horario +
                    "\nDisciplina: " + disciplina +
                    "\nTipo: " + tipo +
                    "\nModalidade: " + modalidade);
        }
        cursor.close();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, lista);
        listResumoPosAtendimento.setAdapter(adapter);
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
        setContentView(R.layout.activity_tela_registro_pos_atendimento);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        listResumoPosAtendimento = findViewById(R.id.listResumoPosAtendimento);
        spSituacaoAtendimento = findViewById(R.id.spSituacaoAtendimento);
        edtAssuntoTratado = findViewById(R.id.edtAssuntoTratado);
        edtObservacoesPosAtendimento = findViewById(R.id.edtObservacoesPosAtendimento);
        rgPresencaAluno = findViewById(R.id.rgPresencaAluno);
        rbCompareceu = findViewById(R.id.rbCompareceu);
        rbNaoCompareceu = findViewById(R.id.rbNaoCompareceu);
        btSalvarPosAtendimento = findViewById(R.id.btSalvarPosAtendimento);

        controllerPos = new ControllerPos_atendimento(this);
        controllerAtendimento = new ControllerAtendimento(this);
        controllerAtendimentoAluno = new ControllerAtendimento_aluno(this);

        idAtendimento = getIntent().getIntExtra("id_atendimento", -1);
        idProfessor = getIntent().getIntExtra("id_professor", -1);

        if (idAtendimento == -1 || idProfessor == -1) {
            Toast.makeText(this, "Atendimento não identificado!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        carregarResumoAtendimento();

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this, R.array.spSituacaoAtendimento, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spSituacaoAtendimento.setAdapter(adapter);


        btSalvarPosAtendimento.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                salvarPosAtendimento();
            }
        });
    }
}
