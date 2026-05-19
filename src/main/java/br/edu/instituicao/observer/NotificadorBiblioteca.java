package br.edu.instituicao.observer;

import br.edu.instituicao.model.Aluno;
import br.edu.instituicao.model.Pessoa;
import br.edu.instituicao.model.Professor;

public class NotificadorBiblioteca   implements ObservadorCadastro {
    @Override
    public void atualizar(Pessoa novaPessoa) {
        System.out.println("  [Biblioteca] Notificação recebida para: " + novaPessoa.getNome());

        if (novaPessoa instanceof Aluno aluno) {
            System.out.printf("  [Biblioteca] >> Carteirinha de empréstimo gerada (matrícula: %s).%n",
                    aluno.getMatricula());
        } else if (novaPessoa instanceof Professor) {
            System.out.printf("  [Biblioteca] >> Perfil de pesquisador criado para %s.%n",
                    novaPessoa.getNome());
        }
    }
}
