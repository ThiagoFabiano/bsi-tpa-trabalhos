package util;

// Dados de um produto e em quantos pedidos ele aparece
public class ContagemProduto {
    private final String id;
    private final String nome;
    private final String categoria;
    private int pedidos;
    // Posição na matriz de pares (-1 enquanto o produto não tem o suporte mínimo)
    private int indice;

    public ContagemProduto(String id, String nome, String categoria) {
        this.id = id;
        this.nome = nome;
        this.categoria = categoria;
        this.pedidos = 0;
        this.indice = -1;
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

    public int getPedidos() {
        return pedidos;
    }

    public int getIndice() {
        return indice;
    }

    public void setIndice(int indice) {
        this.indice = indice;
    }

    public void incrementarPedidos() {
        pedidos++;
    }
}
