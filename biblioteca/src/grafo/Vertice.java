package grafo;

import java.util.Comparator;
import listaencadeada.ListaEncadeada;

public class Vertice<T> {
    private T valor;
    // Posição do vértice no grafo (0 a V-1), usada para marcar visitas em vetores
    private int indice;
    // Estratégia de armazenamento: lista de adjacências (arestas que saem do vértice)
    private ListaEncadeada<Aresta<T>> destinos;

    public Vertice(T valor, int indice, Comparator<T> comparador) {
        this.valor = valor;
        this.indice = indice;
        this.destinos = new ListaEncadeada<>(
                (a, b) -> comparador.compare(a.getDestino().getValor(), b.getDestino().getValor()), false);
    }

    public T getValor() {
        return valor;
    }

    public int getIndice() {
        return indice;
    }

    public ListaEncadeada<Aresta<T>> getDestinos() {
        return destinos;
    }

    public void adicionarDestino(Aresta<T> aresta) {
        this.destinos.adicionar(aresta);
    }

    @Override
    public String toString() {
        return valor.toString();
    }
}
