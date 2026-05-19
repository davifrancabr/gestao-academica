package br.edu.instituicao.model;

import br.edu.instituicao.interfaces.Avaliavel;

import java.util.ArrayList;
import java.util.List;

public class Aluno extends Pessoa implements Avaliavel {

    private String matricula;
    private List<Double> notas;

    public Aluno(String nome, String cpf, String email, String matricula) {
        super(nome, cpf, email);

        this.matricula = matricula;
        this.notas = new ArrayList<>();
    }

    public String getMatricula()               { return matricula; }
    public void   setMatricula(String m)       { this.matricula = m; }

    public List<Double> getNotas()             { return notas; }

    public void adicionarNota(double nota) {
        if (nota < 0 || nota > 10) {
            throw new IllegalArgumentException("Nota deve estar entre 0 e 10.");
        }
        notas.add(nota);
    }

    @Override
    public double getMediaFinal() {
        if (notas.isEmpty()) return 0.0;

        double soma = 0;
        for (Double nota : notas) soma += nota;
        return soma / notas.size();
    }

    @Override
    public String toString() {
        return String.format("[ALUNO]  %s | Matrícula: %s | Média: %.2f",
                super.toString(), matricula, getMediaFinal());
    }
}
