package br.edu.instituicao.model;

import br.edu.instituicao.interfaces.Autenticavel;

public class Professor extends Pessoa implements Autenticavel {

    private String siape;
    private String senha;
    private int horasAtividade;

    public Professor(String nome, String cpf, String email, String siape, String senha) {
        super(nome, cpf, email);

        this.senha = senha;
        this.siape = siape;
        this.horasAtividade = 0;

    }

    public String getSiape()              { return siape; }
    public void   setSiape(String siape)  { this.siape = siape; }

    public void setSenha(String senha)    { this.senha = senha; }

    public int  getHorasAtividade()           { return horasAtividade; }
    public void setHorasAtividade(int horas)  { this.horasAtividade = horas; }

    public int calcularHorasComBonus() {
        return horasAtividade;
    }

    @Override
    public boolean login(String senha) {
        return this.senha != null && this.senha.equals(senha);
    }

    @Override
    public String toString() {
        return String.format("[PROFESSOR]  %s | SIAPE: %s | Horas: %d",
                super.toString(), siape, calcularHorasComBonus());
    }
}
