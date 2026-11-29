package app;

import controller.RecomendacaoController;
import service.RecomendacaoService;
import view.RecomendacaoView;

public class Main {
    public static void main(String[] args) {
        new RecomendacaoController(new RecomendacaoService(), new RecomendacaoView()).executar();
    }
}
