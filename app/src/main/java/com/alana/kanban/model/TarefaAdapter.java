package com.alana.kanban.model;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.alana.kanban.R;
import com.alana.kanban.view.DetalhesActivity;

import java.util.List;

public class TarefaAdapter extends RecyclerView.Adapter<TarefaAdapter.ViewHolder> {

    private final List<Item> lista;
    private final Activity activity;

    public TarefaAdapter(List<Item> lista, Activity activity) {
        this.lista = lista;
        this.activity = activity;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(activity).inflate(R.layout.item_tarefa, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Item item = lista.get(position);

        holder.txtTitulo.setText(item.getTitulo());
        holder.txtMembro.setText(item.getMembro());
        holder.txtDescricao.setText(item.getDescricao());

        switch (item.getStatus()) {
            case "A FAZER":
                holder.itemView.setBackgroundColor(activity.getResources().getColor(R.color.rosa));
                break;
            case "EM ANDAMENTO":
                holder.itemView.setBackgroundColor(activity.getResources().getColor(R.color.azul));
                break;
            case "CONCLUÍDO":
                holder.itemView.setBackgroundColor(activity.getResources().getColor(R.color.verde));
                break;
            default:
                holder.itemView.setBackgroundColor(activity.getResources().getColor(R.color.cinza));
        }

        if (item.getImagemUri() != null && !item.getImagemUri().isEmpty()) {
            try {
                holder.imgPreview.setImageURI(Uri.parse(item.getImagemUri()));
            } catch (Exception e) {
                holder.imgPreview.setImageResource(R.drawable.ic_baseline_note_24);
            }
        } else {
            holder.imgPreview.setImageResource(R.drawable.ic_baseline_note_24);
        }

        holder.itemView.setOnClickListener(v -> {
            if (item != null && item.getId() != -1) {
                Intent intent = new Intent(activity, DetalhesActivity.class);
                intent.putExtra("tarefa_id", item.getId());
                activity.startActivity(intent);
            } else {
                Toast.makeText(activity, "Tarefa inválida", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtTitulo, txtDescricao, txtMembro;
        ImageView imgPreview;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtTitulo = itemView.findViewById(R.id.txtTitulo);
            txtMembro = itemView.findViewById(R.id.txtMembro);
            txtDescricao = itemView.findViewById(R.id.txtDescricao);
            imgPreview = itemView.findViewById(R.id.imgPreview);
        }
    }
}
