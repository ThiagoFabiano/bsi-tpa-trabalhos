package grafo;

import java.util.Comparator;
import java.util.Random;
import listaencadeada.ListaEncadeada;

// Dígrafo ponderado representado por listas de adjacências
public class Grafo<T> {
    private ListaEncadeada<Vertice<T>> vertices;
    private final Comparator<T> comparador;

    public Grafo(Comparator<T> comparador) {
        this.comparador = comparador;
        this.vertices = new ListaEncadeada<>((a, b) -> comparador.compare(a.getValor(), b.getValor()), false);
    }

    // Só cria o vértice se ainda não existir um com o mesmo valor
    public Vertice<T> adicionarVertice(T valor) {
        Vertice<T> existente = obterVertice(valor);
        if (existente != null) {
            return existente;
        }
        Vertice<T> novo = new Vertice<>(valor, this.vertices.quantidadeNos(), this.comparador);
        this.vertices.adicionar(novo);
        return novo;
    }

    public void adicionarAresta(T origem, T destino, float peso) {
        Vertice<T> verticeOrigem = adicionarVertice(origem);
        Vertice<T> verticeDestino = adicionarVertice(destino);
        verticeOrigem.adicionarDestino(new Aresta<>(verticeDestino, peso));
    }

    // Retorna o valor guardado no grafo igual ao passado, ou null se não houver
    public T pesquisar(T valor) {
        Vertice<T> v = obterVertice(valor);
        return v == null ? null : v.getValor();
    }

    public int quantidadeVertices() {
        return this.vertices.quantidadeNos();
    }

    private Vertice<T> obterVertice(T valor) {
        return this.vertices.pesquisar(new Vertice<>(valor, -1, this.comparador));
    }

    // Caminhamento em largura até maxCamadas, uma linha por camada (null se a origem não existir)
    public String caminharEmLargura(T origem, int maxCamadas) {
        Vertice<T> inicio = obterVertice(origem);
        if (inicio == null) {
            return null;
        }
        boolean[] marcados = new boolean[this.vertices.quantidadeNos()];
        ListaEncadeada<Vertice<T>> camada = novaListaVertices();
        camada.adicionar(inicio);
        marcados[inicio.getIndice()] = true;

        StringBuilder s = new StringBuilder();
        for (int c = 0; c <= maxCamadas && camada.quantidadeNos() > 0; c++) {
            if (c > 0) {
                s.append("\n");
            }
            s.append("Camada ").append(c).append(": ").append(camada);
            // Os vizinhos ainda não marcados da camada atual formam a próxima
            ListaEncadeada<Vertice<T>> proxima = novaListaVertices();
            for (Vertice<T> atual : camada) {
                for (Aresta<T> aresta : atual.getDestinos()) {
                    Vertice<T> vizinho = aresta.getDestino();
                    if (!marcados[vizinho.getIndice()]) {
                        marcados[vizinho.getIndice()] = true;
                        proxima.adicionar(vizinho);
                    }
                }
            }
            camada = proxima;
        }
        return s.toString();
    }

    // Passeio aleatório com reinício; devolve os visitados (sem a origem) do mais para o menos visitado
    public ListaEncadeada<Visita<T>> passeioAleatorio(T origem, float probReinicio, int passos, long semente) {
        Vertice<T> inicio = obterVertice(origem);
        if (inicio == null) {
            return null;
        }
        int[] visitas = new int[this.vertices.quantidadeNos()];
        Random sorteio = new Random(semente);
        Vertice<T> atual = inicio;
        for (int i = 0; i < passos; i++) {
            // Sumidouro (sem arestas de saída) também força o reinício
            if (sorteio.nextFloat() < probReinicio || atual.getDestinos().quantidadeNos() == 0) {
                atual = inicio;
            } else {
                atual = sortearVizinho(atual, sorteio);
                visitas[atual.getIndice()]++;
            }
        }

        ListaEncadeada<Visita<T>> resultado = new ListaEncadeada<>(
                (a, b) -> Integer.compare(b.getVisitas(), a.getVisitas()), true);
        for (Vertice<T> v : this.vertices) {
            if (v != inicio && visitas[v.getIndice()] > 0) {
                resultado.adicionar(new Visita<>(v.getValor(), visitas[v.getIndice()]));
            }
        }
        return resultado;
    }

    // Roleta: sorteia um número em [0, soma dos pesos) e acha a aresta em que ele cai
    private Vertice<T> sortearVizinho(Vertice<T> atual, Random sorteio) {
        float soma = 0;
        for (Aresta<T> aresta : atual.getDestinos()) {
            soma += aresta.getPeso();
        }
        float alvo = sorteio.nextFloat() * soma;
        Vertice<T> escolhido = null;
        for (Aresta<T> aresta : atual.getDestinos()) {
            escolhido = aresta.getDestino();
            alvo -= aresta.getPeso();
            if (alvo < 0) {
                break;
            }
        }
        return escolhido;
    }

    private ListaEncadeada<Vertice<T>> novaListaVertices() {
        return new ListaEncadeada<>((a, b) -> comparador.compare(a.getValor(), b.getValor()), false);
    }
}
