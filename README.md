# Sistema de Gestão de Clínica Médica

Projeto desenvolvido para a disciplina **COM10129 – Banco de Dados (Turma SI1)** do Departamento de Computação da **Universidade Federal do Espírito Santo (UFES – CCENS)**, semestre **2026/2**.

## Integrantes do Grupo

* Flavia dos Santos Lira
* Geraldo Gabriel Maulaz Brandão
* Isabella Silveira Barbosa
* Pedro Henrik De Souza Martins
* Raoni Barbosa Salvato

---

## Estrutura do Repositório

* **`Projeto Técnico - Sistema de Clínica Médica.pdf`**: Especificação de requisitos funcionais e não-funcionais (padrão Wazlawick, Cap. 2), Modelo Relacional (EER), Matriz de Rastreabilidade e Dicionário de Dados (padrão Puga, França e Goya, Cap. 6).
* **`modelo_clinica_medica.mwb`**: Arquivo original do modelo relacional desenvolvido no MySQL Workbench.
* **`DDL_clinica_medica.sql`**: Script de criação do banco `CLINICA_MEDICA`, suas 15 tabelas, restrições (`PRIMARY KEY`, `FOREIGN KEY`, `UNIQUE`, `CHECK`) e 9 triggers de integridade e automação.
* **`DML_clinica_medica.sql`**: Script transacional (`popular_clinica_medica`) que popula todas as 15 tabelas com no mínimo 100 registros cada, incluindo consulta final de verificação de contagem.
* **`Relatório-bd.pdf`**: Registro detalhado das atividades realizadas por cada integrante do grupo.
* **`app/`**: Aplicação Web desenvolvida em Java com Spring Boot, Thymeleaf e Spring Data JPA implementando as operações CRUD do **Módulo de Agendamento** (`Médicos`, `Disponibilidades Médicas`, `Pacientes` e `Consultas`).

---

## Como Executar o Projeto

### 1. Pré-requisitos

- JDK 21.
- Maven instalado ou Maven Wrapper (requer acesso ao repositório Maven no primeiro uso).
- Servidor MariaDB disponível para o projeto e cliente `mariadb`. Use dados fictícios.

### 2. Preparação do banco

**O DDL oficial começa com `DROP DATABASE IF EXISTS CLINICA_MEDICA`. Executá-lo integralmente apaga o schema existente com esse nome, incluindo os dados.**

Em uma instância dedicada ao trabalho, confirme que `CLINICA_MEDICA` ainda não existe. Execute o DDL sem a instrução de descarte. O `CREATE DATABASE` deve falhar se o schema já existir. Se houver erro, pare antes da carga. Use o usuário e a porta da instância de desenvolvimento:

```sh
sed '/^DROP DATABASE IF EXISTS CLINICA_MEDICA;$/d' DDL_clinica_medica.sql | mariadb -h 127.0.0.1 -P 3306 -u seu_usuario -p
mariadb -h 127.0.0.1 -P 3306 -u seu_usuario -p < DML_clinica_medica.sql
```

No Fish, para a carga DML, use `cat DML_clinica_medica.sql | mariadb -h 127.0.0.1 -P 3306 -u seu_usuario -p`. A carga foi preparada para um schema vazio. Confira as 15 contagens apresentadas ao final.

### 3. Configuração e execução

1. Defina `DB_URL`, `DB_USER` e `DB_PASSWORD` no ambiente. Use as credenciais de um usuário de aplicação com acesso somente ao schema de desenvolvimento. A URL padrão é `jdbc:mariadb://localhost:3306/CLINICA_MEDICA?allowPublicKeyRetrieval=true`. No Fish, use `set -x DB_USER seu_usuario` e `read -sx -P 'Senha do banco: ' DB_PASSWORD`. Informe a porta em `DB_URL` se usar outra instância.
2. Entre em `app/` e rode `./mvnw spring-boot:run` ou `mvn spring-boot:run`. No Windows, use `mvnw.cmd spring-boot:run`.
3. Abra `http://localhost:8080`. A página inicial redireciona para Consultas.

O Hibernate valida o esquema existente com `ddl-auto=validate`. Instale as triggers com o DDL antes de executar a aplicação. Para compilar sem inicializar o Spring ou acessar o banco, use `./mvnw -Dmaven.test.skip=true compile` em `app/`. O teste de contexto exige uma instância preparada. A aplicação usa o driver MariaDB do POM.

### 4. Integridade de agenda

A aplicação só oferece blocos completos de 30 minutos em pontos da grade `:00` e `:30`. As operações de escrita da agenda usam transações e bloqueiam a linha do médico antes das verificações de conflito. Quando há troca de médico, as duas linhas são bloqueadas por ordem de ID. Edições concorrentes da mesma consulta ou disponibilidade também são serializadas. A proteção de expediente considera consultas históricas não canceladas, de acordo com a exigência de cobertura do RNF6.2.

Os scripts oficiais foram preservados. O DDL continua protegendo a unicidade do mesmo médico no mesmo instante. As regras de grade, duração e concorrência entre operações da aplicação dependem dos serviços Java. Se o grupo precisar impor essas mesmas regras para gravações SQL diretas, será necessário revisar separadamente o DDL e o modelo e validar a alteração com a carga oficial.

---

## Funcionalidades Implementadas no Módulo Web (CRUD)

* **Pacientes (`RF01` / `RF07`):** Cadastro, listagem, edição e exclusão com validação de CPF único e criação automática de prontuário via trigger no banco.
* **Especialidades (`RF03`):** associação a especialidades cadastradas no banco. As telas de gerenciamento próprio de especialidades estão fora da entrega web, conforme o projeto técnico.
* **Médicos (`RF02`):** CRUD completo de médicos com validação de CRM único e associação N:N com especialidades (`MEDICO_ESPECIALIDADE`).
* **Disponibilidade Médica (`RF05`):** Gerenciamento de dias e horários de atendimento por médico, impedindo intervalos inválidos, sobreposição de horários e alteração/exclusão de expedientes com consultas ativas.
* **Consultas (`RF06`):** Agendamento com cálculo dinâmico de horários livres em intervalos de 30 minutos, bloqueio de choque de horário via trigger e coluna `dataHoraConsultaAtiva`, transição de status (`Agendada`, `Confirmada`, `Realizada`, `Cancelada`, `Faltou`) e exclusão protegida por vínculos no backend.
