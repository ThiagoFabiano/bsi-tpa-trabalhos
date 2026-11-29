package util;

import listaencadeada.ListaEncadeada;

public class Pedido {
    private final String id;
    private final ListaEncadeada<ContagemProduto> itens;

    public Pedido(String id) {
        this.id = id;
        this.itens = new ListaEncadeada<>((a, b) -> a.getId().compareTo(b.getId()), false);
    }

    public String getId() {
        return id;
    }

    public ListaEncadeada<ContagemProduto> getItens() {
        return itens;
    }

    // Um produto repetido no mesmo pedido conta uma vez só
    public void adicionarItem(ContagemProduto produto) {
        if (itens.pesquisar(produto) == null) {
            itens.adicionar(produto);
        }
    }
}
