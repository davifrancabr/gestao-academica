package br.edu.instituicao.service;

import br.edu.instituicao.interfaces.Avaliavel;

import java.util.ArrayList;
import java.util.List;

public class RelatorioAcademico {
    private final List<Avaliavel> avaliaveis = new ArrayList<>();

    public void adicionarDados(Avaliavel obj) {
        avaliaveis.add(obj);
    }

    public double calcularMediaGeral() {
        if (avaliaveis.isEmpty()) return 0.0;
        double soma = 0;
        for (Avaliavel a : avaliaveis) soma += a.getMediaFinal();
        return soma / avaliaveis.size();
    }

    public void exibirEstatisticas() {
        System.out.println("\n╔══════════════════════════════════════════╗");
        System.out.println("║       RELATÓRIO ACADÊMICO — ESTATÍSTICAS ║");
        System.out.println("╚══════════════════════════════════════════╝");

        if (avaliaveis.isEmpty()) {
            System.out.println("  Nenhum dado disponível para análise.");
            return;
        }

        double maior = Double.MIN_VALUE;
        double menor = Double.MAX_VALUE;

        for (Avaliavel a : avaliaveis) {
            double media = a.getMediaFinal();
            if (media > maior) maior = media;
            if (media < menor) menor = media;
        }

        System.out.printf("  Total de avaliados : %d%n", avaliaveis.size());
        System.out.printf("  Média Geral        : %.2f%n", calcularMediaGeral());
        System.out.printf("  Maior média        : %.2f%n", maior);
        System.out.printf("  Menor média        : %.2f%n", menor);
        System.out.println("──────────────────────────────────────────────");
    }

    public void limpar() {
        avaliaveis.clear();
    }
}
