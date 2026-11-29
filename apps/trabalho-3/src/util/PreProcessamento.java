package util;

import arvorebinaria.ArvoreAVL;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Locale;
import listaencadeada.ListaEncadeada;

// Conta os pares de produtos comprados juntos e grava os produtos e as ligações (arestas) do grafo
public class PreProcessamento {

    // Arquivos recebidos do parceiro (CSV com vírgula) e arquivos lidos pelo app (CSV com ;)
    private static final String ORIGEM_PRODUTOS = "dados-reais/produtos.csv";
    private static final String ORIGEM_ITENS = "dados-reais/produtos_pedidos.csv";
    private static final String ARQUIVO_PRODUTOS = "dados/produtos.csv";
    private static final String ARQUIVO_ARESTAS = "dados/arestas.csv";
    // Número mínimo de pedidos com o par para a ligação não ser coincidência
    private static final int SUPORTE_MINIMO = 7;
    // A ligação só existe se o par sai junto pelo menos LIFT_MINIMO vezes mais que o acaso
    private static final int LIFT_MINIMO = 3;

    public static void main(String[] args) throws IOException {
        // Árvore para achar um produto/pedido pelo id e lista para percorrer todos
        ArvoreAVL<ContagemProduto> produtosPorId = new ArvoreAVL<>((a, b) -> a.getId().compareTo(b.getId()));
        ListaEncadeada<ContagemProduto> produtos = new ListaEncadeada<>((a, b) -> a.getId().compareTo(b.getId()), false);
        ArvoreAVL<Pedido> pedidosPorId = new ArvoreAVL<>((a, b) -> a.getId().compareTo(b.getId()));
        ListaEncadeada<Pedido> pedidos = new ListaEncadeada<>((a, b) -> a.getId().compareTo(b.getId()), false);

        // produtos.csv: id_produto,nome,marca,categoria,...
        try (BufferedReader br = new BufferedReader(new FileReader(ORIGEM_PRODUTOS))) {
            String linha = br.readLine();
            while ((linha = br.readLine()) != null) {
                String[] campos = separarCampos(linha);
                ContagemProduto produto = new ContagemProduto(campos[0].trim(), campos[1].trim(), campos[3].trim());
                if (produtosPorId.adicionar(produto)) {
                    produtos.adicionar(produto);
                }
            }
        }

        // produtos_pedidos.csv: id_pedido,id_produto,...
        int itensIgnorados = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(ORIGEM_ITENS))) {
            String linha = br.readLine();
            while ((linha = br.readLine()) != null) {
                String[] campos = linha.split(",");
                ContagemProduto produto = produtosPorId.pesquisar(new ContagemProduto(campos[1].trim(), "", ""));
                if (produto == null) {
                    itensIgnorados++;
                    continue;
                }
                Pedido pedido = pedidosPorId.pesquisar(new Pedido(campos[0].trim()));
                if (pedido == null) {
                    pedido = new Pedido(campos[0].trim());
                    pedidosPorId.adicionar(pedido);
                    pedidos.adicionar(pedido);
                }
                pedido.adicionarItem(produto);
            }
        }

        for (Pedido pedido : pedidos) {
            for (ContagemProduto a : pedido.getItens()) {
                a.incrementarPedidos();
            }
        }

        // Só um produto com o suporte mínimo de pedidos pode ter um par com o suporte mínimo
        ListaEncadeada<ContagemProduto> frequentes = new ListaEncadeada<>((a, b) -> a.getId().compareTo(b.getId()), false);
        try (PrintWriter saida = new PrintWriter(ARQUIVO_PRODUTOS, "UTF-8")) {
            saida.println("id;nome;categoria");
            for (ContagemProduto p : produtos) {
                if (p.getPedidos() >= SUPORTE_MINIMO) {
                    p.setIndice(frequentes.quantidadeNos());
                    frequentes.adicionar(p);
                    saida.println(p.getId() + ";" + p.getNome() + ";" + p.getCategoria());
                }
            }
        }

        // juntos[a][b] = pedidos com A e B
        int[][] juntos = new int[frequentes.quantidadeNos()][frequentes.quantidadeNos()];
        for (Pedido pedido : pedidos) {
            for (ContagemProduto a : pedido.getItens()) {
                for (ContagemProduto b : pedido.getItens()) {
                    if (a != b && a.getIndice() >= 0 && b.getIndice() >= 0) {
                        juntos[a.getIndice()][b.getIndice()]++;
                    }
                }
            }
        }

        int total = pedidos.quantidadeNos();
        int arestas = 0, pares = 0, cortadasSuporte = 0, cortadasLift = 0;
        try (PrintWriter saida = new PrintWriter(ARQUIVO_ARESTAS, "UTF-8")) {
            saida.println("origem;destino;confianca");
            for (ContagemProduto a : frequentes) {
                for (ContagemProduto b : frequentes) {
                    int j = juntos[a.getIndice()][b.getIndice()];
                    if (j == 0) {
                        continue;
                    }
                    pares++;
                    // lift > LIFT_MINIMO equivale a juntos * total > LIFT_MINIMO * pedidos(A) * pedidos(B), sem arredondamento
                    if (j < SUPORTE_MINIMO) {
                        cortadasSuporte++;
                    } else if ((long) j * total <= (long) LIFT_MINIMO * a.getPedidos() * b.getPedidos()) {
                        cortadasLift++;
                    } else {
                        float confianca = (float) j / a.getPedidos();
                        saida.println(String.format(Locale.ROOT, "%s;%s;%.4f", a.getId(), b.getId(), confianca));
                        arestas++;
                    }
                }
            }
        }

        System.out.println("Pedidos: " + total + " | Produtos: " + produtos.quantidadeNos()
                + " | Itens com produto desconhecido: " + itensIgnorados);
        System.out.println(frequentes.quantidadeNos() + " produtos com pelo menos " + SUPORTE_MINIMO
                + " pedidos gravados em " + ARQUIVO_PRODUTOS);
        System.out.println("Pares dirigidos: " + pares + " | cortados pelo suporte: " + cortadasSuporte
                + " | cortados pelo lift: " + cortadasLift);
        System.out.println(arestas + " arestas gravadas em " + ARQUIVO_ARESTAS);
    }

    // Separa os campos por vírgula; vírgulas dentro de aspas fazem parte do campo
    private static String[] separarCampos(String linha) {
        ListaEncadeada<String> campos = new ListaEncadeada<>(String::compareTo, false);
        StringBuilder atual = new StringBuilder();
        boolean entreAspas = false;
        for (int i = 0; i < linha.length(); i++) {
            char c = linha.charAt(i);
            if (c == '"' && entreAspas && i + 1 < linha.length() && linha.charAt(i + 1) == '"') {
                atual.append('"');
                i++;
            } else if (c == '"') {
                entreAspas = !entreAspas;
            } else if (c == ',' && !entreAspas) {
                campos.adicionar(atual.toString());
                atual.setLength(0);
            } else {
                atual.append(c);
            }
        }
        campos.adicionar(atual.toString());
        String[] vetor = new String[campos.quantidadeNos()];
        int i = 0;
        for (String campo : campos) {
            vetor[i++] = campo;
        }
        return vetor;
    }
}
