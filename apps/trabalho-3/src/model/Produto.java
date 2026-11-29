package model;

public class Produto {
    private String id;
    private String nome;
    private String categoria;

    public Produto(String id, String nome, String categoria) {
        this.id = id;
        this.nome = nome;
        this.categoria = categoria;
    }

    public String getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getCategoria() {
        return categoria;
    }

    @Override
    public String toString() {
        return this.id + " - " + this.nome + " (" + this.categoria + ")";
    }
}
