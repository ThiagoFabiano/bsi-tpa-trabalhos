package controller;

import grafo.Visita;
import java.io.IOException;
import listaencadeada.ListaEncadeada;
import model.Produto;
import service.RecomendacaoService;
import view.RecomendacaoView;

public class RecomendacaoController {

    private static final String ARQUIVO_PRODUTOS = "dados/produtos.csv";
    private static final String ARQUIVO_LIGACOES = "dados/arestas.csv";

    private final RecomendacaoService service;
    private final RecomendacaoView view;

    public RecomendacaoController(RecomendacaoService service, RecomendacaoView view) {
        this.service = service;
        this.view = view;
    }

    public void executar() {
        if (!carregarArquivos()) {
            view.fechar();
            return;
        }
        int opcao;
        do {
            opcao = view.mostrarMenu();
            switch (opcao) {
                case 1 -> adicionarProduto();
                case 2 -> adicionarLigacao();
                case 3 -> mostrarVizinhanca();
                case 4 -> recomendar();
                case 5 -> view.mostrar("Saindo...");
                default -> view.mostrar("Opção inválida!");
            }
        } while (opcao != 5);
        view.fechar();
    }

    private boolean carregarArquivos() {
        try {
            service.carregar(ARQUIVO_PRODUTOS, ARQUIVO_LIGACOES);
        } catch (IOException | NumberFormatException e) {
            view.mostrar("Erro ao ler os dados: " + e.getMessage());
            view.mostrar("Gere as ligações antes com: make preprocessar-trabalho-3");
            return false;
        }
        view.mostrar("Grafo montado: " + service.quantidadeProdutos() + " produtos e "
                + service.quantidadeLigacoes() + " ligações.");
        return true;
    }

    private void adicionarProduto() {
        String id = view.lerTexto("Id do produto: ").trim();
        String nome = view.lerTexto("Nome: ").trim();
        String categoria = view.lerTexto("Categoria: ").trim();
        if (id.isEmpty() || nome.isEmpty() || categoria.isEmpty()) {
            view.mostrar("Erro: id, nome e categoria não podem ficar em branco!");
        } else if (service.adicionarProduto(id, nome, categoria)) {
            view.mostrar("Produto adicionado!");
        } else {
            view.mostrar("Erro: já existe um produto com esse id!");
        }
    }

    private void adicionarLigacao() {
        String origem = view.lerTexto("Id do produto de origem: ").trim();
        String destino = view.lerTexto("Id do produto de destino: ").trim();
        String texto = view.lerTexto("Confiança (entre 0 e 1, ex: 0,45): ").trim().replace(',', '.');
        float confianca;
        try {
            confianca = Float.parseFloat(texto);
        } catch (NumberFormatException e) {
            view.mostrar("Erro: confiança inválida!");
            return;
        }
        if (confianca <= 0 || confianca > 1) {
            view.mostrar("Erro: a confiança deve ser maior que 0 e no máximo 1!");
        } else if (service.adicionarLigacao(origem, destino, confianca)) {
            view.mostrar("Ligação adicionada!");
        } else {
            view.mostrar("Erro: origem e destino devem ser produtos existentes e diferentes!");
        }
    }

    private void mostrarVizinhanca() {
        String id = view.lerTexto("Id do produto: ").trim();
        String camadas = service.vizinhanca(id);
        view.mostrar(camadas != null ? camadas : "Produto não existe.");
    }

    private void recomendar() {
        String id = view.lerTexto("Id do produto: ").trim();
        ListaEncadeada<Visita<Produto>> recomendados = service.recomendar(id);
        if (recomendados == null) {
            view.mostrar("Produto não existe.");
            return;
        }
        view.mostrar("Quem leva " + service.buscarProduto(id).getNome() + " também leva:");
        if (recomendados.quantidadeNos() == 0) {
            view.mostrar("Nenhuma recomendação para este produto.");
        }
        int posicao = 1;
        for (Visita<Produto> visita : recomendados) {
            view.mostrar(posicao++ + ". " + visita.getValor() + " - " + visita.getVisitas() + " visitas");
        }
    }
}
