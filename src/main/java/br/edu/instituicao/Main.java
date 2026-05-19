package br.edu.instituicao;

import br.edu.instituicao.interfaces.Autenticavel;
import br.edu.instituicao.model.Aluno;
import br.edu.instituicao.model.Coordenador;
import br.edu.instituicao.model.Professor;
import br.edu.instituicao.observer.NotificadorBiblioteca;
import br.edu.instituicao.observer.NotificadorFinanceiro;
import br.edu.instituicao.service.RelatorioAcademico;
import br.edu.instituicao.service.Secretaria;

import java.util.Scanner;

public class Main {
    private static final Scanner sc        = new Scanner(System.in);
    private static final Secretaria secretaria = Secretaria.getInstance();
    private static final RelatorioAcademico relatorio = new RelatorioAcademico();

    public static void main(String[] args) {
        secretaria.registrarObservador(new NotificadorFinanceiro());
        secretaria.registrarObservador(new NotificadorBiblioteca());

        popularDadosIniciais();

        int opcao;
        do {
            exibirMenu();
            opcao = lerInt("Opção: ");
            switch (opcao) {
                case 1 -> cadastrarAluno();
                case 2 -> cadastrarProfessorOuCoordenador();
                case 3 -> lancarNotas();
                case 4 -> secretaria.listarMembros();
                case 5 -> exibirEstatisticas();
                case 6 -> acessoAdministrativo();
                case 7 -> System.out.println("\n  Encerrando o sistema. Até logo!");
                default -> System.out.println("  ⚠ Opção inválida. Tente novamente.");
            }
        } while (opcao != 7);

        sc.close();
    }



    private static void exibirMenu() {
        System.out.println("\n╔══════════════════════════════════════════╗");
        System.out.println("║     SISTEMA ACADÊMICO — MENU PRINCIPAL    ║");
        System.out.println("╠══════════════════════════════════════════╣");
        System.out.println("║  1. Cadastrar Aluno                       ║");
        System.out.println("║  2. Cadastrar Professor / Coordenador     ║");
        System.out.println("║  3. Lançar Notas de Aluno                 ║");
        System.out.println("║  4. Listar Comunidade Acadêmica           ║");
        System.out.println("║  5. Exibir Estatísticas (Média Geral)     ║");
        System.out.println("║  6. Acesso Administrativo (Login)         ║");
        System.out.println("║  7. Sair                                  ║");
        System.out.println("╚══════════════════════════════════════════╝");
    }


    private static void cadastrarAluno() {
        System.out.println("\n── CADASTRAR ALUNO ──────────────────────────");
        String nome      = lerTexto("Nome       : ");
        String cpf       = lerTexto("CPF        : ");
        String email     = lerTexto("E-mail     : ");
        String matricula = lerTexto("Matrícula  : ");

        Aluno aluno = new Aluno(nome, cpf, email, matricula);
        secretaria.cadastrarAluno(aluno);
    }


    private static void cadastrarProfessorOuCoordenador() {
        System.out.println("\n── CADASTRAR PROFESSOR / COORDENADOR ────────");
        System.out.println("  Tipo: [1] Professor  [2] Coordenador");
        int tipo = lerInt("Tipo: ");

        String nome  = lerTexto("Nome       : ");
        String cpf   = lerTexto("CPF        : ");
        String email = lerTexto("E-mail     : ");
        String siape = lerTexto("SIAPE      : ");
        String senha = lerTexto("Senha      : ");

        if (tipo == 2) {
            String depto = lerTexto("Departamento: ");
            Coordenador coord = new Coordenador(nome, cpf, email, siape, senha, depto);
            int horas = lerInt("Horas de atividade: ");
            coord.setHorasAtividade(horas);
            secretaria.cadastrarProfessor(coord);
        } else {
            Professor prof = new Professor(nome, cpf, email, siape, senha);
            int horas = lerInt("Horas de atividade: ");
            prof.setHorasAtividade(horas);
            secretaria.cadastrarProfessor(prof);
        }
    }


    private static void lancarNotas() {
        System.out.println("\n── LANÇAR NOTAS ─────────────────────────────");
        String chave = lerTexto("Matrícula ou nome do aluno: ");
        Aluno aluno  = secretaria.buscarAluno(chave);

        if (aluno == null) {
            System.out.println("  ⚠ Aluno não encontrado.");
            return;
        }

        System.out.println("  Aluno encontrado: " + aluno.getNome()
                + " (Matrícula: " + aluno.getMatricula() + ")");
        System.out.println("  Notas atuais: " + aluno.getNotas());

        int qtd = lerInt("Quantas notas deseja lançar? ");
        for (int i = 1; i <= qtd; i++) {
            try {
                double nota = lerDouble("  Nota " + i + " (0 a 10): ");
                aluno.adicionarNota(nota);
            } catch (IllegalArgumentException e) {
                System.out.println("  ⚠ " + e.getMessage());
                i--;
            }
        }
        System.out.printf("  ✔ Notas lançadas. Média atual: %.2f%n", aluno.getMediaFinal());
    }


    private static void exibirEstatisticas() {
        relatorio.limpar();
        for (Aluno aluno : secretaria.listarAlunos()) {
            relatorio.adicionarDados(aluno);
        }
        relatorio.exibirEstatisticas();
    }


    private static void acessoAdministrativo() {
        System.out.println("\n── ACESSO ADMINISTRATIVO ────────────────────");
        String siape = lerTexto("SIAPE  : ");
        String senha = lerTexto("Senha  : ");

        boolean autenticado = false;
        for (var membro : secretaria.getMembros()) {
            if (membro instanceof Professor prof && prof.getSiape().equals(siape)) {
                Autenticavel auth = (Autenticavel) prof;
                if (auth.login(senha)) {
                    System.out.println("\n  ✔ Bem-vindo(a), " + prof.getNome() + "!");
                    System.out.println("  Tipo: " + membro.getClass().getSimpleName());
                    System.out.println("  Horas de atividade (com bônus): "
                            + prof.calcularHorasComBonus());
                    autenticado = true;
                }
                break;
            }
        }

        if (!autenticado) {
            System.out.println("  ✘ SIAPE ou senha incorretos. Acesso negado.");
        }
    }


    private static void popularDadosIniciais() {
        Aluno a1 = new Aluno("Maria Silva",    "111.111.111-11", "maria@edu.br",  "2024001");
        Aluno a2 = new Aluno("João Pereira",   "222.222.222-22", "joao@edu.br",   "2024002");
        Aluno a3 = new Aluno("Ana Costa",      "333.333.333-33", "ana@edu.br",    "2024003");
        a1.adicionarNota(8.5); a1.adicionarNota(7.0); a1.adicionarNota(9.0);
        a2.adicionarNota(6.0); a2.adicionarNota(5.5); a2.adicionarNota(7.0);
        a3.adicionarNota(10.0); a3.adicionarNota(9.5);
        secretaria.cadastrarAluno(a1);
        secretaria.cadastrarAluno(a2);
        secretaria.cadastrarAluno(a3);

        Professor prof = new Professor("Carlos Mendes", "444.444.444-44",
                "carlos@edu.br", "SIAPE001", "prof123");
        prof.setHorasAtividade(40);
        secretaria.cadastrarProfessor(prof);

        Coordenador coord = new Coordenador("Lucia Ferreira", "555.555.555-55",
                "lucia@edu.br", "SIAPE002", "coord456",
                "Ciências da Computação");
        coord.setHorasAtividade(40);
        secretaria.cadastrarProfessor(coord);

        System.out.println("\n  ✔ Sistema iniciado com dados de exemplo.");
        System.out.println("  Dica: Use SIAPE001/prof123 ou SIAPE002/coord456 para testar o login.\n");
    }


    private static String lerTexto(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    private static int lerInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int v = Integer.parseInt(sc.nextLine().trim());
                return v;
            } catch (NumberFormatException e) {
                System.out.println("  ⚠ Digite um número inteiro válido.");
            }
        }
    }

    private static double lerDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Double.parseDouble(sc.nextLine().trim().replace(",", "."));
            } catch (NumberFormatException e) {
                System.out.println("  ⚠ Digite um número decimal válido (ex: 7.5).");
            }
        }
    }
}
