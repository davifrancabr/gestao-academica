package br.edu.instituicao.service;

import br.edu.instituicao.model.Aluno;
import br.edu.instituicao.model.Pessoa;
import br.edu.instituicao.model.Professor;
import br.edu.instituicao.observer.ObservadorCadastro;

import java.util.ArrayList;
import java.util.List;

public class Secretaria {
    private static Secretaria instancia;

    private final List<Pessoa> membros = new ArrayList<>();

    private final List<ObservadorCadastro> observadores = new ArrayList<>();

    private Secretaria() {}

    public static Secretaria getInstance() {
        if (instancia == null) {
            instancia = new Secretaria();
        }
        return instancia;
    }

    public void registrarObservador(ObservadorCadastro obs) {
        observadores.add(obs);
    }

    public void removerObservador(ObservadorCadastro obs) {
        observadores.remove(obs);
    }


    private void notificarObservadores(Pessoa pessoa) {
        for (ObservadorCadastro obs : observadores) {
            obs.atualizar(pessoa);
        }
    }

    public void cadastrarAluno(Aluno aluno) {
        membros.add(aluno);
        System.out.println("✔ Aluno \"" + aluno.getNome() + "\" cadastrado com sucesso.");
        notificarObservadores(aluno);
    }

    public void cadastrarProfessor(Professor professor) {
        membros.add(professor);
        System.out.println("✔ Professor/Coordenador \"" + professor.getNome() + "\" cadastrado com sucesso.");
        notificarObservadores(professor);
    }

    public void listarMembros() {
        System.out.println("\n╔══════════════════════════════════════════╗");
        System.out.println("║        COMUNIDADE ACADÊMICA CADASTRADA    ║");
        System.out.println("╚══════════════════════════════════════════╝");
        if (membros.isEmpty()) {
            System.out.println("  Nenhum membro cadastrado.");
            return;
        }
        for (Pessoa p : membros) {
            System.out.println("  " + p);
        }
        System.out.println("──────────────────────────────────────────────");
        System.out.printf("  Total: %d membro(s)%n", membros.size());
    }

    public Aluno buscarAluno(String chave) {
        for (Pessoa p : membros) {
            if (p instanceof Aluno aluno) {
                if (aluno.getMatricula().equalsIgnoreCase(chave) ||
                        aluno.getNome().toLowerCase().contains(chave.toLowerCase())) {
                    return aluno;
                }
            }
        }
        return null;
    }

    public List<Aluno> listarAlunos() {
        List<Aluno> alunos = new ArrayList<>();
        for (Pessoa p : membros) {
            if (p instanceof Aluno aluno) alunos.add(aluno);
        }
        return alunos;
    }

    public List<Pessoa> getMembros() {
        return membros;
    }
}
