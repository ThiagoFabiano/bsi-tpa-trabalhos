package view;

import java.util.Scanner;

public class RecomendacaoView {

    private final Scanner scanner;

    public RecomendacaoView() {
        this.scanner = new Scanner(System.in);
    }

    public int mostrarMenu() {
        System.out.println("\n========== MENU ==========");
        System.out.println("1 - Adicionar produto");
        System.out.println("2 - Adicionar ligação entre produtos");
        System.out.println("3 - Ver vizinhança de um produto (caminhamento em largura)");
        System.out.println("4 - Recomendar produtos");
        System.out.println("5 - Sair");
        System.out.print("Escolha uma opcao: ");
        return lerNumero();
    }

    public String lerTexto(String rotulo) {
        System.out.print(rotulo);
        return scanner.hasNextLine() ? scanner.nextLine() : "";
    }

    public void mostrar(String mensagem) {
        System.out.println(mensagem);
    }

    public void fechar() {
        scanner.close();
    }

    private int lerNumero() {
        while (!scanner.hasNextInt()) {
            if (!scanner.hasNext()) {
                return 5;
            }
            scanner.next();
            System.out.print("Digite um número: ");
        }
        int numero = scanner.nextInt();
        scanner.nextLine();
        return numero;
    }
}
