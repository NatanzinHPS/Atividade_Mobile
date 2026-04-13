package com.example.tarefasacademicas;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Calendar;

public class MainActivity extends AppCompatActivity {

    EditText edtTitulo, edtDisciplina, edtData, edtDescricao;
    Spinner  spinnerPrioridade;
    CheckBox checkConcluida;
    Button   btnSalvar, btnIrParaLista;

    BancoHelper bancoHelper;

    int idEmEdicao = -1;

    String[] prioridades = {"Baixa", "Média", "Alta"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        try {
            edtTitulo        = findViewById(R.id.edtTitulo);
            edtDisciplina    = findViewById(R.id.edtDisciplina);
            edtData          = findViewById(R.id.edtData);
            edtDescricao     = findViewById(R.id.edtDescricao);
            spinnerPrioridade= findViewById(R.id.spinnerPrioridade);
            checkConcluida   = findViewById(R.id.checkConcluida);
            btnSalvar        = findViewById(R.id.btnSalvar);
            btnIrParaLista   = findViewById(R.id.btnIrParaLista);

            bancoHelper = new BancoHelper(this);

            spinnerPrioridade.setAdapter(new ArrayAdapter<>(this,
                    android.R.layout.simple_spinner_dropdown_item, prioridades));

            edtData.setFocusable(false);
            edtData.setClickable(true);
            edtData.setOnClickListener(v -> {
                Calendar cal = Calendar.getInstance();
                new DatePickerDialog(this,
                        (view, year, month, day) ->
                                edtData.setText(String.format("%02d/%02d/%04d", day, month + 1, year)),
                        cal.get(Calendar.YEAR),
                        cal.get(Calendar.MONTH),
                        cal.get(Calendar.DAY_OF_MONTH)
                ).show();
            });

            Intent intent = getIntent();
            if (intent.hasExtra("id")) {
                idEmEdicao = intent.getIntExtra("id", -1);
                carregarDadosParaEdicao(idEmEdicao);
                btnSalvar.setText("Atualizar");
                setTitle("Editar Tarefa");
            } else {
                setTitle("Cadastrar Tarefa");
            }

            btnSalvar.setOnClickListener(v -> {
                String titulo     = edtTitulo.getText().toString().trim();
                String disciplina = edtDisciplina.getText().toString().trim();
                String data       = edtData.getText().toString().trim();
                String prioridade = spinnerPrioridade.getSelectedItem().toString();
                String descricao  = edtDescricao.getText().toString().trim();
                boolean concluida = checkConcluida.isChecked();

                if (titulo.isEmpty()) {
                    edtTitulo.setError("O título é obrigatório!");
                    edtTitulo.requestFocus();
                    return;
                }
                if (disciplina.isEmpty()) {
                    edtDisciplina.setError("A disciplina é obrigatória!");
                    edtDisciplina.requestFocus();
                    return;
                }
                if (data.isEmpty()) {
                    edtData.setError("A data de entrega é obrigatória!");
                    edtData.requestFocus();
                    return;
                }

                if (idEmEdicao == -1) {
                    long res = bancoHelper.inserirTarefa(titulo, disciplina, data,
                            prioridade, descricao, concluida);
                    if (res != -1) {
                        Toast.makeText(this, "Tarefa salva!", Toast.LENGTH_SHORT).show();
                        limparCampos();
                    } else {
                        Toast.makeText(this, "Erro ao salvar!", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    int res = bancoHelper.atualizarTarefa(idEmEdicao, titulo, disciplina,
                            data, prioridade, descricao, concluida);
                    if (res > 0) {
                        Toast.makeText(this, "Tarefa atualizada!", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(this, "Erro ao atualizar!", Toast.LENGTH_SHORT).show();
                    }
                }
            });

            btnIrParaLista.setOnClickListener(v ->
                    startActivity(new Intent(this, ListaActivity.class)));

        } catch (Exception e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void carregarDadosParaEdicao(int id) {
        Cursor cursor = bancoHelper.buscarPorId(id);
        if (cursor.moveToFirst()) {
            edtTitulo.setText(cursor.getString(1));
            edtDisciplina.setText(cursor.getString(2));
            edtData.setText(cursor.getString(3));
            edtDescricao.setText(cursor.getString(5));
            checkConcluida.setChecked(cursor.getInt(6) == 1);

            String prioridade = cursor.getString(4);
            ArrayAdapter<String> adapter =
                    (ArrayAdapter<String>) spinnerPrioridade.getAdapter();
            int pos = adapter.getPosition(prioridade);
            spinnerPrioridade.setSelection(pos);
        }
        cursor.close();
    }

    private void limparCampos() {
        edtTitulo.setText("");
        edtDisciplina.setText("");
        edtData.setText("");
        edtDescricao.setText("");
        checkConcluida.setChecked(false);
        spinnerPrioridade.setSelection(0);
    }
}
