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

* **`Projeto Técnico.pdf`**: Especificação de requisitos funcionais e não-funcionais (padrão Wazlawick, Cap. 2), Modelo Relacional (EER), Matriz de Rastreabilidade e Dicionário de Dados (padrão Puga, França e Goya, Cap. 6).
* **`modelo_clinica_medica.mwb`**: Arquivo original do modelo relacional desenvolvido no MySQL Workbench.
* **`DDL_clinica_medica.sql`**: Script de criação do banco `CLINICA_MEDICA`, suas 15 tabelas, restrições (`PRIMARY KEY`, `FOREIGN KEY`, `UNIQUE`, `CHECK`) e 9 triggers de integridade e automação.
* **`DML_clinica_medica.sql`**: Script transacional (`popular_clinica_medica`) que popula todas as 15 tabelas com no mínimo 100 registros cada, incluindo consulta final de verificação de contagem.
* **`Relatório de Desenvolvimento.pdf`**: Registro detalhado das atividades realizadas por cada integrante do grupo.
* **`app/`**: Aplicação Web desenvolvida em Java com Spring Boot, Thymeleaf e Spring Data JPA implementando as operações CRUD do **Módulo de Agendamento** (`Especialidades`, `Médicos`, `Disponibilidades Médicas`, `Pacientes` e `Consultas`).

---

## Como Executar o Projeto

### 1. Preparação do Banco de Dados

1. Abra o **MySQL Workbench** (ou cliente compatível com MariaDB/MySQL) conectado ao servidor local.
2. Execute integralmente o script **`DDL_clinica_medica.sql`** para criar o schema `CLINICA_MEDICA`, as 15 tabelas e as triggers.
3. Em seguida, execute integralmente o script **`DML_clinica_medica.sql`** para popular os 100 registros em cada tabela e conferir o resultado da contagem exibido ao final.

### 2. Configuração e Execução da Aplicação Web

O projeto está configurado em `app/src/main/resources/application.properties` com `spring.jpa.hibernate.ddl-auto=validate`, preservando integralmente a estrutura e as triggers criadas pelo script DDL.

* **Padrão configurado (MariaDB):**
  * URL: `jdbc:mariadb://localhost:3306/CLINICA_MEDICA?allowPublicKeyRetrieval=true`
  * Usuário padrão: `root` (senha vazia por padrão)
  * É possível sobrescrever os parâmetros via variáveis de ambiente: `DB_URL`, `DB_USER` e `DB_PASSWORD`.

* **Caso utilize MySQL Server localmente:**
  * Ajuste o driver no `pom.xml` para `com.mysql:mysql-connector-j` e defina `DB_URL=jdbc:mysql://localhost:3306/CLINICA_MEDICA?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC` e `spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver`.

* **Inicialização:**
  1. Certifique-se de ter o **Java 23** e o **Maven** instalados (ou utilize o Maven Wrapper `./mvnw`).
  2. Dentro da pasta `app/`, execute:
```bash
mvn spring-boot:run
```
     *(Ou execute diretamente a classe `clinicaMedica.ufes.UfesApplication` pela IDE.)*
  3. Acesse no navegador: **`http://localhost:8080`**

---

## Funcionalidades Implementadas no Módulo Web (CRUD)

* **Pacientes (`RF01` / `RF07`):** Cadastro, listagem, edição e exclusão com validação de CPF único e criação automática de prontuário via trigger no banco.
* **Especialidades (`RF03`):** CRUD completo de especialidades médicas com bloqueio de duplicidade e proteção contra exclusão quando vinculada a médicos.
* **Médicos (`RF02`):** CRUD completo de médicos com validação de CRM único e associação N:N com especialidades (`MEDICO_ESPECIALIDADE`).
* **Disponibilidade Médica (`RF05`):** Gerenciamento de dias e horários de atendimento por médico, impedindo intervalos inválidos, sobreposição de horários e alteração/exclusão de expedientes com consultas ativas.
* **Consultas (`RF06`):** Agendamento com cálculo dinâmico de horários livres em intervalos de 30 minutos, bloqueio de choque de horário via trigger e coluna `dataHoraConsultaAtiva`, transição de status (`Agendada`, `Confirmada`, `Realizada`, `Cancelada`, `Faltou`) e exclusão segura.
