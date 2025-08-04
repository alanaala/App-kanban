package com.alana.kanban.model;

public class Item {

    private int id;
    public String titulo;
    public String descricao;
    public String status;
    public String membro;
    public String imagemUri;

    public Item() {}

    public Item(int id, String titulo, String descricao, String status,String membro, String imagemUri) {
        this.id = id;
        this.titulo = titulo;
        this.descricao = descricao;
        this.status = status;
        this.membro = membro;
        this.imagemUri = imagemUri;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMembro() { return membro; }

    public void setMembro(String membro) { this.membro = membro; }

    public String getImagemUri() {
        return imagemUri;
    }

    public void setImagemUri(String imagemUri) {
        this.imagemUri = imagemUri;
    }
}
