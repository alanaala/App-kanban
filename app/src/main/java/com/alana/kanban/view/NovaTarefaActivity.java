package com.alana.kanban.view;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.*;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.alana.kanban.R;
import com.alana.kanban.controller.ItemController;
import com.alana.kanban.model.Item;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;

public class NovaTarefaActivity extends AppCompatActivity {

    EditText edtTitulo, edtDescricao;
    Spinner spinnerStatus, spinnerMembro;
    ImageView imgPreview;
    Button btnSalvar, btnCamera, btnGaleria, btnVoltar;
    Uri imagemUri;
    ItemController itemController;

    final int REQUEST_IMAGE_CAMERA = 1;
    final int REQUEST_IMAGE_GALLERY = 2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nova_tarefa);

        edtTitulo = findViewById(R.id.edtTitulo);
        edtDescricao = findViewById(R.id.edtDescricao);
        spinnerStatus = findViewById(R.id.spinnerStatus);
        spinnerMembro = findViewById(R.id.spinnerMembro);
        imgPreview = findViewById(R.id.imgPreview);
        btnSalvar = findViewById(R.id.btnSalvar);
        btnCamera = findViewById(R.id.btnCamera);
        btnGaleria = findViewById(R.id.btnGaleria);
        btnVoltar = findViewById(R.id.btnVoltar);

        itemController = new ItemController(this);

        // Status
        ArrayAdapter<CharSequence> statusAdapter = ArrayAdapter.createFromResource(this,
                R.array.status_array, android.R.layout.simple_spinner_item);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatus.setAdapter(statusAdapter);

        // Membros - exemplo dinâmico
        ArrayList<String> membros = new ArrayList<>();
        membros.add("Desenvolvedor");
        membros.add("Designer");
        membros.add("QA");
        membros.add("Scrum Master");

        ArrayAdapter<String> membroAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, membros);
        membroAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMembro.setAdapter(membroAdapter);

        btnCamera.setOnClickListener(v -> abrirCamera());
        btnGaleria.setOnClickListener(v -> abrirGaleria());
        btnVoltar.setOnClickListener(v -> finish());

        btnSalvar.setOnClickListener(v -> salvarTarefa());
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

    private void salvarTarefa() {
        String titulo = edtTitulo.getText().toString().trim();
        String descricao = edtDescricao.getText().toString().trim();
        String status = spinnerStatus.getSelectedItem().toString();
        String membro = spinnerMembro.getSelectedItem().toString();
        String uri = imagemUri != null ? imagemUri.toString() : "";

        if (titulo.isEmpty()) {
            Toast.makeText(this, "Digite um título", Toast.LENGTH_SHORT).show();
            return;
        }

        Item item = new Item();
        item.setTitulo(titulo);
        item.setDescricao(descricao);
        item.setStatus(status);
        item.setMembro(membro);
        item.setImagemUri(uri);

        itemController.inserir(item);
        Toast.makeText(this, "Tarefa salva!", Toast.LENGTH_SHORT).show();
        finish();
    }
}
