package com.alana.kanban.view;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.*;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.alana.kanban.R;
import com.alana.kanban.controller.ItemController;
import com.alana.kanban.model.Item;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;

public class DetalhesActivity extends AppCompatActivity {

    EditText edtTitulo, edtDescricao;
    Spinner spinnerStatus, spinnerMembro;
    ImageView imgPreview;
    Button btnSalvar, btnExcluir, btnCamera, btnGaleria;
    Uri imagemUri;
    ItemController itemController;
    Item item;
    int tarefaId;

    final int REQUEST_IMAGE_CAMERA = 1;
    final int REQUEST_IMAGE_GALLERY = 2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalhes);

        edtTitulo = findViewById(R.id.edtTitulo);
        edtDescricao = findViewById(R.id.edtDescricao);
        spinnerStatus = findViewById(R.id.spinnerStatus);
        spinnerMembro = findViewById(R.id.spinnerMembro);
        imgPreview = findViewById(R.id.imgPreview);
        btnSalvar = findViewById(R.id.btnSalvar);
        btnExcluir = findViewById(R.id.btnExcluir);
        btnCamera = findViewById(R.id.btnCamera);
        btnGaleria = findViewById(R.id.btnGaleria);

        itemController = new ItemController(this);

        ArrayAdapter<CharSequence> statusAdapter = ArrayAdapter.createFromResource(this,
                R.array.status_array, android.R.layout.simple_spinner_item);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatus.setAdapter(statusAdapter);

        ArrayList<String> membros = new ArrayList<>();
        membros.add("Desenvolvedor");
        membros.add("Designer");
        membros.add("QA");
        membros.add("Scrum Master");

        ArrayAdapter<String> membroAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, membros);
        membroAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMembro.setAdapter(membroAdapter);

        tarefaId = getIntent().getIntExtra("tarefa_id", -1);
        if (tarefaId == -1) {
            Toast.makeText(this, "Tarefa inválida", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        item = itemController.buscarPorId(tarefaId);
        if (item == null) {
            Toast.makeText(this, "Tarefa não encontrada", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        carregarDados();

        btnCamera.setOnClickListener(v -> abrirCamera());
        btnGaleria.setOnClickListener(v -> abrirGaleria());

        btnSalvar.setOnClickListener(v -> salvar());
        btnExcluir.setOnClickListener(v -> confirmarExcluir());
    }

    private void carregarDados() {
        edtTitulo.setText(item.getTitulo());
        edtDescricao.setText(item.getDescricao());

        String[] statusArray = getResources().getStringArray(R.array.status_array);
        for (int i = 0; i < statusArray.length; i++) {
            if (statusArray[i].equals(item.getStatus())) {
                spinnerStatus.setSelection(i);
                break;
            }
        }
        for (int i = 0; i < spinnerMembro.getCount(); i++) {
            if (spinnerMembro.getItemAtPosition(i).toString().equals(item.getMembro())) {
                spinnerMembro.setSelection(i);
                break;
            }
        }

        if (item.getImagemUri() != null && !item.getImagemUri().isEmpty()) {
            try {
                Uri uri = Uri.parse(item.getImagemUri());
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), uri);
                imgPreview.setImageBitmap(bitmap);
            } catch (Exception e) {
                e.printStackTrace();
                imgPreview.setImageResource(R.drawable.ic_baseline_note_24);
            }
        } else {
            imgPreview.setImageResource(R.drawable.ic_baseline_note_24);
        }
    }


    private void abrirCamera() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        startActivityForResult(intent, REQUEST_IMAGE_CAMERA);
    }

    private void abrirGaleria() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, REQUEST_IMAGE_GALLERY);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == Activity.RESULT_OK && data != null) {
            if (requestCode == REQUEST_IMAGE_GALLERY) {
                imagemUri = data.getData();
                imgPreview.setImageURI(imagemUri);
            } else if (requestCode == REQUEST_IMAGE_CAMERA && data.getExtras() != null) {
                Bitmap foto = (Bitmap) data.getExtras().get("data");
                imgPreview.setImageBitmap(foto);
                imagemUri = getImageUri(foto);
            }
        }
    }

    private Uri getImageUri(Bitmap bitmap) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, bytes);
        String path = MediaStore.Images.Media.insertImage(getContentResolver(), bitmap, "TarefaFoto", null);
        return Uri.parse(path);
    }

    private void salvar() {
        String titulo = edtTitulo.getText().toString().trim();
        String descricao = edtDescricao.getText().toString().trim();
        String status = spinnerStatus.getSelectedItem().toString();
        String membro = spinnerMembro.getSelectedItem().toString();
        String uri = imagemUri != null ? imagemUri.toString() : "";

        if (titulo.isEmpty()) {
            Toast.makeText(this, "Digite um título", Toast.LENGTH_SHORT).show();
            return;
        }

        item.setTitulo(titulo);
        item.setDescricao(descricao);
        item.setStatus(status);
        item.setMembro(membro);
        item.setImagemUri(uri);

        itemController.atualizar(item);
        Toast.makeText(this, "Tarefa atualizada!", Toast.LENGTH_SHORT).show();
        finish();
    }

    private void confirmarExcluir() {
        new AlertDialog.Builder(this)
                .setTitle("Excluir tarefa")
                .setMessage("Tem certeza que deseja excluir esta tarefa?")
                .setPositiveButton("Sim", (dialog, which) -> {
                    itemController.deletar(item.getId());
                    Toast.makeText(this, "Tarefa excluída", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Não", null)
                .show();
    }
}
