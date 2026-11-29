package service;

import grafo.Grafo;
import grafo.Visita;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import listaencadeada.ListaEncadeada;
import model.ComparatorProdutoPorId;
import model.Produto;

public class RecomendacaoService {

    // Parâmetros do passeio aleatório com reinício e da vizinhança
    private static final float PROB_REINICIO = 0.3f;
    private static final int PASSOS = 100000;
    private static final long SEMENTE = 42;
    private static final int QUANTIDADE_RECOMENDADOS = 5;
    private static final int CAMADAS_VIZINHANCA = 2;

    private final Grafo<Produto> grafo;
    private int quantidadeLigacoes;

    public RecomendacaoService() {
        this.grafo = new Grafo<>(new ComparatorProdutoPorId());
        this.quantidadeLigacoes = 0;
    }

    // Lê os produtos (id;nome;categoria) e as ligações (origem;destino;confiança); a 1ª linha é o cabeçalho
    public void carregar(String arquivoProdutos, String arquivoLigacoes) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(arquivoProdutos))) {
            String linha = br.readLine();
            while ((linha = br.readLine()) != null) {
                String[] partes = linha.split(";");
                if (partes.length == 3) {
                    adicionarProduto(partes[0].trim(), partes[1].trim(), partes[2].trim());
                }
            }
        }
        try (BufferedReader br = new BufferedReader(new FileReader(arquivoLigacoes))) {
            String linha = br.readLine();
            while ((linha = br.readLine()) != null) {
                String[] partes = linha.split(";");
                if (partes.length == 3) {
                    adicionarLigacao(partes[0].trim(), partes[1].trim(), Float.parseFloat(partes[2].trim()));
                }
            }
        }
    }

    public boolean adicionarProduto(String id, String nome, String categoria) {
        if (buscarProduto(id) != null) {
            return false;
        }
        grafo.adicionarVertice(new Produto(id, nome, categoria));
        return true;
    }

    // Só liga produtos que já existem no grafo
    public boolean adicionarLigacao(String idOrigem, String idDestino, float confianca) {
        Produto origem = buscarProduto(idOrigem);
        Produto destino = buscarProduto(idDestino);
        if (origem == null || destino == null || origem == destino) {
            return false;
        }
        grafo.adicionarAresta(origem, destino, confianca);
        quantidadeLigacoes++;
        return true;
    }

    public Produto buscarProduto(String id) {
        return grafo.pesquisar(new Produto(id, "", ""));
    }

    public String vizinhanca(String id) {
        return grafo.caminharEmLargura(new Produto(id, "", ""), CAMADAS_VIZINHANCA);
    }

    // Produtos mais visitados no passeio, sem os da mesma categoria da origem (substitutos)
    public ListaEncadeada<Visita<Produto>> recomendar(String id) {
        Produto origem = buscarProduto(id);
        if (origem == null) {
            return null;
        }
        ListaEncadeada<Visita<Produto>> visitados = grafo.passeioAleatorio(origem, PROB_REINICIO, PASSOS, SEMENTE);
        ListaEncadeada<Visita<Produto>> recomendados = new ListaEncadeada<>(
                (a, b) -> Integer.compare(b.getVisitas(), a.getVisitas()), false);
        for (Visita<Produto> visita : visitados) {
            if (recomendados.quantidadeNos() == QUANTIDADE_RECOMENDADOS) {
                break;
            }
            if (!visita.getValor().getCategoria().equals(origem.getCategoria())) {
                recomendados.adicionar(visita);
            }
        }
        return recomendados;
    }

    public int quantidadeProdutos() {
        return grafo.quantidadeVertices();
    }

    public int quantidadeLigacoes() {
        return quantidadeLigacoes;
    }
}
