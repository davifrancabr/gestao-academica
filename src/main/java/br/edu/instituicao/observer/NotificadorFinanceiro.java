package br.edu.instituicao.observer;

import br.edu.instituicao.model.Aluno;
import br.edu.instituicao.model.Pessoa;
import br.edu.instituicao.model.Professor;

public class NotificadorFinanceiro implements ObservadorCadastro {
    @Override
    public void atualizar(Pessoa novaPessoa) {
        System.out.println("  [Financeiro] Notificação recebida para: " + novaPessoa.getNome());

        if (novaPessoa instanceof Aluno aluno) {
            System.out.printf("  [Financeiro] >> Conta de mensalidade aberta para matrícula %s.%n",
                    aluno.getMatricula());
        } else if (novaPessoa instanceof Professor prof) {
            System.out.printf("  [Financeiro] >> Ficha salarial criada para SIAPE %s (%s).%n",
                    prof.getSiape(), novaPessoa.getClass().getSimpleName());
        }
    }
}
