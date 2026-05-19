# Sistema Acadêmico

---

## Estrutura do Projeto

```
gestao-academica/
└── src/
    └── br/edu/instituicao/
        ├── interfaces/
        │   ├── Avaliavel.java
        │   └── Autenticavel.java
        ├── model/
        │   ├── Pessoa.java           ← classe abstrata
        │   ├── Aluno.java
        │   ├── Professor.java
        │   └── Coordenador.java
        ├── observer/                 ← [NOVO] pacote do padrão Observer
        │   ├── ObservadorCadastro.java
        │   ├── NotificadorFinanceiro.java
        │   └── NotificadorBiblioteca.java
        ├── service/
        │   ├── Secretaria.java       ← refatorada: Singleton + Subject
        │   └── RelatorioAcademico.java
        └── Main.java             ← refatorado: getInstance() + registro de observers
```

---

## Como Rodar o Projeto

### Pré-requisitos
- **Java 17+** instalado (`java -version` para verificar)

### Compilação (pelo terminal, na raiz do projeto)

```bash
# Compilar todos os arquivos
javac -d out -sourcepath src $(find src -name "*.java")

# Executar
java -cp out br.edu.instituicao.main.Main
```

### Via IDE (IntelliJ IDEA / Eclipse / VS Code)
1. Abra a pasta `gestao-academica/` como projeto Java.
2. Marque `src/` como **Source Root**.
3. Execute `Main.java`.

O sistema já inicia com **dados de exemplo** pré-cadastrados para facilitar os testes. Credenciais de login:
- Professor: SIAPE `SIAPE001` / Senha `prof123`
- Coordenador: SIAPE `SIAPE002` / Senha `coord456`

---

## Por que `Pessoa` é Abstrata?

A classe `Pessoa` foi definida como **abstrata** porque ela representa um conceito genérico que não existe de forma independente no contexto da instituição. No mundo real, ninguém é simplesmente uma "pessoa" dentro de uma instituição de ensino — toda pessoa é, concretamente, um **Aluno**, um **Professor** ou um **Coordenador**. Tornar `Pessoa` abstrata faz com que o compilador impeça a criação de objetos genéricos (`new Pessoa()` gera erro de compilação), garantindo que apenas tipos concretos e com semântica bem definida sejam instanciados. Além disso, a abstração permite que todos os tipos compartilhem os atributos comuns (`nome`, `cpf`, `email`) e o `toString()` base, evitando duplicação de código — um princípio central da herança em POO.

---

## Padrões de Projeto Implementados

Esta versão do sistema incorpora dois padrões de projeto clássicos do catálogo **GoF (Gang of Four)**, selecionados por resolverem problemas reais e latentes na arquitetura original: um de natureza **criacional** (como os objetos são criados e acessados) e outro **comportamental** (como os objetos se comunicam em tempo de execução).

---

### Padrão 1 — Singleton (Criacional)

#### O problema que ele resolve

Na versão original, `Main.java` instanciava a `Secretaria` com `new Secretaria()`. Isso parece inofensivo em um sistema pequeno, mas é uma bomba-relógio em qualquer cenário de crescimento. Se amanhã uma segunda classe precisasse acessar os dados de cadastro — um módulo de relatórios avançado, uma API REST, um painel administrativo — ela criaria sua **própria** instância de `Secretaria`, com seu **próprio** `ArrayList<Pessoa>` vazio. Qualquer aluno cadastrado em uma instância seria invisível para a outra. Esse tipo de inconsistência de estado é um dos bugs mais difíceis de rastrear, pois o código compila e executa sem erros — ele simplesmente produz dados errados.

Além disso, a `Secretaria` é semanticamente única: uma instituição tem **um** registro central, não vários. Criar múltiplas instâncias viola essa regra de negócio fundamental.

#### Como foi implementado

A solução canônica do Singleton envolve três mudanças na classe `Secretaria`:

**1. Construtor privado** — bloqueia qualquer tentativa de `new Secretaria()` fora da própria classe:
```java
private Secretaria() {}
```

**2. Atributo estático privado** — armazena a única instância que pode existir:
```java
private static Secretaria instancia;
```

**3. Método de acesso global com lazy initialization** — cria o objeto apenas na primeira chamada, economizando memória se a classe nunca for usada:
```java
public static Secretaria getInstance() {
    if (instancia == null) {
        instancia = new Secretaria();
    }
    return instancia;
}
```

Em `Main.java`, a linha `new Secretaria()` foi substituída pelo ponto de acesso global:
```java
// Antes (problemático):
private static final Secretaria secretaria = new Secretaria();

// Depois (Singleton):
private static final Secretaria secretaria = Secretaria.getInstance();
```

#### Participantes do padrão

| Participante GoF | Classe no projeto | Responsabilidade |
|---|---|---|
| **Singleton** | `Secretaria` | Controla sua própria instanciação e oferece o ponto de acesso `getInstance()` |
| **Client** | `Main` | Obtém a instância via `getInstance()` em vez de instanciar diretamente |

#### Impacto na arquitetura

A interface de linha de comando (CLI) permanece **idêntica** para o usuário final — a refatoração é totalmente interna. O ganho é estrutural: não importa quantas classes futuras acessem `Secretaria.getInstance()`, todas falarão com o mesmo objeto e, portanto, com o mesmo conjunto de dados. A consistência de estado deixa de ser uma responsabilidade do programador e passa a ser uma **garantia da linguagem**.

> **Observação sobre thread-safety:** a implementação escolhida (lazy initialization simples) é adequada para aplicações single-thread como esta. Em sistemas concorrentes, o método `getInstance()` deveria ser `synchronized` ou utilizar o idioma *initialization-on-demand holder* para evitar condições de corrida na criação da instância.

---

### Padrão 2 — Observer (Comportamental)

#### O problema que ele resolve

Após cada cadastro, o sistema precisa notificar outros módulos: o Financeiro precisa abrir uma conta ou ficha salarial, a Biblioteca precisa provisionar acesso ao acervo. A solução ingênua seria chamar esses módulos diretamente dentro dos métodos `cadastrarAluno()` e `cadastrarProfessor()` da `Secretaria`:

```java
// Abordagem ingênua — alto acoplamento:
public void cadastrarAluno(Aluno aluno) {
    membros.add(aluno);
    sistemaFinanceiro.abrirConta(aluno);  // Secretaria conhece Financeiro
    biblioteca.gerarCarteirinha(aluno);   // Secretaria conhece Biblioteca
    sistemaRH.registrar(aluno);           // e RH, e Comunicação, e...
}
```

Esse design tem dois problemas graves. Primeiro, a `Secretaria` acumula responsabilidades que não são dela — ela vira uma classe que sabe de tudo e muda por qualquer motivo. Segundo, adicionar um novo módulo interessado no evento de cadastro **obriga a modificar o código da `Secretaria`**, violando diretamente o **Princípio Aberto/Fechado (OCP)**: classes devem estar abertas para extensão, mas fechadas para modificação.

#### Como foi implementado

O Observer divide a responsabilidade em três camadas bem definidas.

**Interface `ObservadorCadastro`** — define o contrato que qualquer módulo ouvinte deve cumprir. Criada no pacote `br.edu.instituicao.observer`:
```java
public interface ObservadorCadastro {
    void atualizar(Pessoa novaPessoa);
}
```

**`Secretaria` como Subject** — passa a manter uma lista de observadores e a notificá-los após cada cadastro. Ela não conhece nenhuma classe concreta — só conhece a interface:
```java
private final List<ObservadorCadastro> observadores = new ArrayList<>();

public void registrarObservador(ObservadorCadastro obs) {
    observadores.add(obs);
}

private void notificarObservadores(Pessoa pessoa) {
    for (ObservadorCadastro obs : observadores) {
        obs.atualizar(pessoa);  // delega sem saber quem está do outro lado
    }
}

public void cadastrarAluno(Aluno aluno) {
    membros.add(aluno);
    notificarObservadores(aluno);  // dispara o evento automaticamente
}
```

**`NotificadorFinanceiro` e `NotificadorBiblioteca`** — implementam `ObservadorCadastro` e reagem ao evento cada um à sua maneira, usando polimorfismo interno para distinguir `Aluno` de `Professor`:
```java
public class NotificadorFinanceiro implements ObservadorCadastro {
    @Override
    public void atualizar(Pessoa novaPessoa) {
        if (novaPessoa instanceof Aluno aluno) {
            // abre conta de mensalidade
        } else if (novaPessoa instanceof Professor prof) {
            // cria ficha salarial
        }
    }
}
```

Os observadores são registrados em `Main.java` antes de qualquer cadastro:
```java
secretaria.registrarObservador(new NotificadorFinanceiro());
secretaria.registrarObservador(new NotificadorBiblioteca());
```

#### Participantes do padrão

| Participante GoF | Classe/Interface no projeto | Responsabilidade |
|---|---|---|
| **Subject** | `Secretaria` | Mantém a lista de observers; notifica todos ao cadastrar |
| **Observer** | `ObservadorCadastro` | Contrato (interface) que todo ouvinte deve implementar |
| **ConcreteObserver** | `NotificadorFinanceiro` | Reage ao evento com lógica do módulo financeiro |
| **ConcreteObserver** | `NotificadorBiblioteca` | Reage ao evento com lógica do módulo de biblioteca |
| **Client** | `Main` | Instancia os observers e os registra no Subject |

#### Impacto na arquitetura

A `Secretaria` **não importa nem referencia** nenhuma das classes `NotificadorFinanceiro` ou `NotificadorBiblioteca`. O acoplamento entre elas é literalmente zero. Para adicionar um terceiro módulo — digamos, um `NotificadorRH` — o processo inteiro é:

1. Criar `NotificadorRH implements ObservadorCadastro` com a lógica desejada.
2. Adicionar `secretaria.registrarObservador(new NotificadorRH())` em `Main.java`.

Nenhuma linha da `Secretaria` é tocada. O sistema se torna extensível por natureza, não por coincidência.

#### Fluxo de execução (diagrama textual)

```
Main.java
  │
  ├─ secretaria.registrarObservador(new NotificadorFinanceiro())
  ├─ secretaria.registrarObservador(new NotificadorBiblioteca())
  │
  └─ secretaria.cadastrarAluno(aluno)
         │
         ├─ membros.add(aluno)
         └─ notificarObservadores(aluno)
                  │
                  ├─► NotificadorFinanceiro.atualizar(aluno)
                  │       └─ abre conta de mensalidade
                  │
                  └─► NotificadorBiblioteca.atualizar(aluno)
                          └─ gera carteirinha de empréstimo
```

---

## Exemplo de Saída do Console

```
✔ Aluno "Maria Silva" cadastrado com sucesso.
  [Financeiro] Notificação recebida para: Maria Silva
  [Financeiro] >> Conta de mensalidade aberta para matrícula 2024001.
  [Biblioteca] Notificação recebida para: Maria Silva
  [Biblioteca] >> Carteirinha de empréstimo gerada (matrícula: 2024001).

✔ Professor/Coordenador "Lucia Ferreira" cadastrado com sucesso.
  [Financeiro] Notificação recebida para: Lucia Ferreira
  [Financeiro] >> Ficha salarial criada para SIAPE SIAPE002 (Coordenador).
  [Biblioteca] Notificação recebida para: Lucia Ferreira
  [Biblioteca] >> Perfil de pesquisador criado para Lucia Ferreira.

  ✔ Sistema iniciado com dados de exemplo.
  Dica: Use SIAPE001/prof123 ou SIAPE002/coord456 para testar o login.

╔══════════════════════════════════════════╗
║     SISTEMA ACADÊMICO — MENU PRINCIPAL    ║
╠══════════════════════════════════════════╣
║  1. Cadastrar Aluno                       ║
║  2. Cadastrar Professor / Coordenador     ║
║  3. Lançar Notas de Aluno                 ║
║  4. Listar Comunidade Acadêmica           ║
║  5. Exibir Estatísticas (Média Geral)     ║
║  6. Acesso Administrativo (Login)         ║
║  7. Sair                                  ║
╚══════════════════════════════════════════╝
Opção: 5

╔══════════════════════════════════════════╗
║       RELATÓRIO ACADÊMICO — ESTATÍSTICAS ║
╚══════════════════════════════════════════╝
  Total de avaliados : 3
  Média Geral        : 8,03
  Maior média        : 9,75
  Menor média        : 6,17
──────────────────────────────────────────────

Opção: 6

── ACESSO ADMINISTRATIVO ────────────────────
SIAPE  : SIAPE002
Senha  : coord456

  ✔ Bem-vindo(a), Lucia Ferreira!
  Tipo: Coordenador
  Horas de atividade (com bônus): 60
```

---

## Conceitos Aplicados

| Conceito | Critério | Onde |
|---|---|---|
| **Abstração** | `Pessoa` não pode ser instanciada | `Pessoa.java` — `abstract class` |
| **Herança** | Coordenador aproveita atributos de Professor | `Coordenador extends Professor extends Pessoa` |
| **Encapsulamento** | Todos os atributos são `private` | Getters/Setters em todas as classes de modelo |
| **Polimorfismo** | Relatório opera sobre `Avaliavel`; login usa `Autenticavel` | `RelatorioAcademico`, `acessoAdministrativo()` |
| **Interfaces** | Contratos de comportamento | `Avaliavel`, `Autenticavel`, `ObservadorCadastro` |
| **Estruturas Dinâmicas** | Lista redimensionável de membros | `ArrayList<Pessoa>` em `Secretaria` |
| **Singleton** | Instância única e ponto de acesso global | `Secretaria.getInstance()` |
| **Observer** | Notificação automática sem acoplamento direto | `Secretaria` → `NotificadorFinanceiro`, `NotificadorBiblioteca` |
| **Bônus** | Coordenador sobrescreve cálculo de horas | `calcularHorasComBonus()` — +20h via polimorfismo |