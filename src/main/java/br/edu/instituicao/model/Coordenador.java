package br.edu.instituicao.model;

public class Coordenador extends Professor {

    private static final int BONUS_HORAS = 20;

    private String departamento;

    public Coordenador(String nome, String cpf, String email, String siape, String senha, String departamento) {
        super(nome, cpf, email, siape, senha);
        this.departamento = departamento;
    }

    public String getDepartamento()                  { return departamento; }
    public void   setDepartamento(String dep)        { this.departamento = dep; }

    @Override
    public int calcularHorasComBonus() {
        return super.getHorasAtividade() + BONUS_HORAS;
    }

    @Override
    public String toString() {
        return String.format("[COORDENADOR]  %s | Depto: %s | Horas (c/ bônus): %d",
                // Chama o toString de Pessoa diretamente para evitar duplicar "Professor"
                getNome() + " | CPF: " + getCpf() + " | E-mail: " + getEmail(),
                departamento, calcularHorasComBonus());
    }
}
