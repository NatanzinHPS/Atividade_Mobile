package com.example.tarefasacademicas;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class ListaActivity extends AppCompatActivity {

    Spinner  spinnerFiltroPrioridade, spinnerOrdem;
    CheckBox checkSoConcluidas;
    ListView listViewTarefas;

    BancoHelper          bancoHelper;
    ArrayAdapter<String> adapter;
    ArrayList<String>    listaTarefas;
    ArrayList<Integer>   listaIds;

    String[] filtros = {"Todas", "Baixa", "Média", "Alta"};
    String[] ordens  = {"Sem ordenação", "Data", "Prioridade"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lista);
        setTitle("Tarefas Cadastradas");

        try {
            spinnerFiltroPrioridade = findViewById(R.id.spinnerFiltroPrioridade);
            spinnerOrdem            = findViewById(R.id.spinnerOrdem);
            checkSoConcluidas       = findViewById(R.id.checkSoConcluidas);
            listViewTarefas         = findViewById(R.id.listViewTarefas);

            bancoHelper = new BancoHelper(this);

            spinnerFiltroPrioridade.setAdapter(new ArrayAdapter<>(this,
                    android.R.layout.simple_spinner_dropdown_item, filtros));

            spinnerOrdem.setAdapter(new ArrayAdapter<>(this,
                    android.R.layout.simple_spinner_dropdown_item, ordens));

            carregarTarefas();

            AdapterView.OnItemSelectedListener recarregar =
                    new AdapterView.OnItemSelectedListener() {
                        @Override
                        public void onItemSelected(AdapterView<?> p,
                                                   android.view.View v, int pos, long id) {
                            carregarTarefas();
                        }
                        @Override
                        public void onNothingSelected(AdapterView<?> p) {}
                    };

            spinnerFiltroPrioridade.setOnItemSelectedListener(recarregar);
            spinnerOrdem.setOnItemSelectedListener(recarregar);
            checkSoConcluidas.setOnCheckedChangeListener(
                    (btn, checked) -> carregarTarefas());

            listViewTarefas.setOnItemClickListener((parent, view, position, id) -> {
                int idTarefa = listaIds.get(position);
                Intent intent = new Intent(this, MainActivity.class);
                intent.putExtra("id", idTarefa);
                startActivity(intent);
            });

            listViewTarefas.setOnItemLongClickListener((parent, view, position, id) -> {
                int idTarefa = listaIds.get(position);
                String titulo = listaTarefas.get(position).split(" \\| ")[0];
                new android.app.AlertDialog.Builder(this)
                        .setTitle("Excluir tarefa")
                        .setMessage("Deseja excluir \"" + titulo + "\"?")
                        .setPositiveButton("Excluir", (dialog, w) -> {
                            bancoHelper.excluirTarefa(idTarefa);
                            Toast.makeText(this, "Tarefa excluída!",
                                    Toast.LENGTH_SHORT).show();
                            carregarTarefas();
                        })
                        .setNegativeButton("Cancelar", null)
                        .show();
                return true;
            });

        } catch (Exception e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarTarefas();
    }

    private void carregarTarefas() {
        String  prioridade    = spinnerFiltroPrioridade.getSelectedItem().toString();
        boolean soConcluidas  = checkSoConcluidas.isChecked();
        String  ordem         = spinnerOrdem.getSelectedItem().toString();

        Cursor cursor = bancoHelper.buscarTarefas(prioridade, soConcluidas, ordem);

        listaTarefas = new ArrayList<>();
        listaIds     = new ArrayList<>();

        if (cursor.moveToFirst()) {
            do {
                int    id         = cursor.getInt(0);
                String titulo     = cursor.getString(1);
                String disciplina = cursor.getString(2);
                String data       = cursor.getString(3);
                String prio       = cursor.getString(4);
                int    concluida  = cursor.getInt(6);

                String status = concluida == 1 ? " ✓ Concluída" : " ⏳ Pendente";
                listaTarefas.add(titulo + " | " + disciplina
                        + " | " + data + " | " + prio + status);
                listaIds.add(id);
            } while (cursor.moveToNext());
        }

        cursor.close();

        adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, listaTarefas);
        listViewTarefas.setAdapter(adapter);
    }
}
