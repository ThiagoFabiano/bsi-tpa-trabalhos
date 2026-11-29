package listaencadeada;

import colecao.IColecao;
import java.util.Comparator;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class ListaEncadeada<T> implements IColecao<T>, Iterable<T> {

    private No<T> prim;
    private No<T> ult;
    private int quant;
    private final Comparator<T> comparador;
    private final boolean ehOrdenada;

    public ListaEncadeada(Comparator<T> comparador, boolean ehOrdenada) {
        this.prim = null;
        this.ult = null;
        this.quant = 0;
        this.comparador = comparador;
        this.ehOrdenada = ehOrdenada;
    }

    @Override
    public boolean adicionar(T novoValor) {
        if (this.ehOrdenada) {
            adicionarOrdenado(novoValor);
        } else {
            adicionarNaoOrdenado(novoValor);
        }
        this.quant++;
        return true;
    }

    private void adicionarNaoOrdenado(T novoValor) {
        No<T> novo = new No<>(novoValor);
        if (this.prim == null) {
            this.prim = novo;
            this.ult = novo;
        } else {
            this.ult.setProx(novo);
            this.ult = novo;
        }
    }

    private void adicionarOrdenado(T novoValor) {
        No<T> novo = new No<>(novoValor);
        if (this.prim == null) {
            this.prim = novo;
            this.ult = novo;
            return;
        }
        No<T> ant = null;
        No<T> atual = this.prim;
        while (atual != null && this.comparador.compare(atual.getValor(), novoValor) < 0) {
            ant = atual;
            atual = atual.getProx();
        }
        if (ant == null) {
            novo.setProx(this.prim);
            this.prim = novo;
        } else if (atual == null) {
            this.ult.setProx(novo);
            this.ult = novo;
        } else {
            ant.setProx(novo);
            novo.setProx(atual);
        }
    }

    @Override
    public T pesquisar(T valor) {
        if (valor == null || this.prim == null) {
            return null;
        }

        No<T> atual = this.prim;

        while (atual != null){
            int comp = this.comparador.compare(atual.getValor(), valor);

            if (comp == 0) {
                return atual.getValor();
            }

            if (this.ehOrdenada && comp > 0){
                return null;
            }

            atual = atual.getProx();
        }

        return null;
        
    }

    @Override
    public boolean remover(T valor) {
        return remover(valor, this.comparador);
    }

    public boolean remover(T valor, Comparator<T> criterio) {
        if (valor == null || this.prim == null){
            return false;
        }

        No<T> ant = null;
        No<T> atual = this.prim;

        while (atual != null) {
            int comp = criterio.compare(atual.getValor(), valor);

            if(comp == 0){
                if (ant == null){
                    this.prim = atual.getProx();
                    if (this.prim == null){
                        this.ult = null;
                    }
                } else{
                    ant.setProx(atual.getProx());
                    if (atual == this.ult){
                        this.ult = ant;
                    }
                }
                
                this.quant--;
                return true;
            }

            ant = atual;
            atual = atual.getProx();
        }
        
        return false;
    }

    @Override
    public int quantidadeNos() {
        return this.quant;
    }

    // Percorre a lista do primeiro ao último nó (usado no for-each)
    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private No<T> atual = prim;

            @Override
            public boolean hasNext() {
                return atual != null;
            }

            @Override
            public T next() {
                if (atual == null) {
                    throw new NoSuchElementException();
                }
                T valor = atual.getValor();
                atual = atual.getProx();
                return valor;
            }
        };
    }

    @Override
    public String toString() {
        StringBuilder s = new StringBuilder("[");
        No<T> aux = this.prim;
        while (aux != null) {
            s.append(aux.getValor());
            if (aux != this.ult) {
                s.append(",");
            }
            aux = aux.getProx();
        }
        s.append("]");
        return s.toString();
    }
}
