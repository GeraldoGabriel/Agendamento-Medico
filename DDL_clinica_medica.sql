DROP DATABASE IF EXISTS CLINICA_MEDICA;
CREATE DATABASE CLINICA_MEDICA;
USE CLINICA_MEDICA;


CREATE TABLE PACIENTE (
    idPaciente INT AUTO_INCREMENT,
    cpfPaciente VARCHAR(11) NOT NULL,
    nomePaciente VARCHAR(100) NOT NULL,
    dtNascimento DATE NOT NULL,
    sexoPaciente VARCHAR(20),
    telefonePaciente VARCHAR(15) NOT NULL,
    emailPaciente VARCHAR(100),
    enderecoPaciente VARCHAR(150),
    PRIMARY KEY (idPaciente),
    CONSTRAINT ukPacienteCPF UNIQUE (cpfPaciente)
);


CREATE TABLE MEDICO (
    idMedico INT AUTO_INCREMENT,
    crmMedico VARCHAR(20) NOT NULL,
    nomeMedico VARCHAR(100) NOT NULL,
    telefoneMedico VARCHAR(15),
    emailMedico VARCHAR(100),
    PRIMARY KEY (idMedico),
    CONSTRAINT ukMedicoCRM UNIQUE (crmMedico)
);


CREATE TABLE ESPECIALIDADE (
    idEspecialidade INT AUTO_INCREMENT,
    nomeEspecialidade VARCHAR(60) NOT NULL,
    descricaoEspecialidade VARCHAR(255),
    PRIMARY KEY (idEspecialidade),
    CONSTRAINT ukEspecialidadeNome UNIQUE (nomeEspecialidade)
);


CREATE TABLE MEDICO_ESPECIALIDADE (
    idMedico INT NOT NULL,
    idEspecialidade INT NOT NULL,
    PRIMARY KEY (idMedico, idEspecialidade),
    CONSTRAINT fkMedicoEspMedico
        FOREIGN KEY (idMedico)
        REFERENCES MEDICO(idMedico),
    CONSTRAINT fkMedicoEspEspecialidade
        FOREIGN KEY (idEspecialidade)
        REFERENCES ESPECIALIDADE(idEspecialidade)
);


CREATE TABLE USUARIO (
    idUsuario INT AUTO_INCREMENT,
    nomeUsuario VARCHAR(100) NOT NULL,
    loginUsuario VARCHAR(50) NOT NULL,
    senhaHash VARCHAR(255) NOT NULL,
    perfilUsuario VARCHAR(30) NOT NULL,
    emailUsuario VARCHAR(100),
    situacaoUsuario VARCHAR(20) NOT NULL DEFAULT 'Ativo',
    idMedico INT,
    PRIMARY KEY (idUsuario),
    CONSTRAINT ukUsuarioLogin UNIQUE (loginUsuario),
    CONSTRAINT ukUsuarioMedico UNIQUE (idMedico),
    CONSTRAINT fkUsuarioMedico
        FOREIGN KEY (idMedico)
        REFERENCES MEDICO(idMedico),
    CONSTRAINT ckUsuarioPerfil
        CHECK (perfilUsuario IN ('Administrador', 'Atendimento', 'Medico')),
    CONSTRAINT ckUsuarioSituacao
        CHECK (situacaoUsuario IN ('Ativo', 'Inativo'))
);


CREATE TABLE DISPONIBILIDADE_MEDICA (
    idDisponibilidade INT AUTO_INCREMENT,
    diaSemana VARCHAR(15) NOT NULL,
    horaInicio TIME NOT NULL,
    horaFim TIME NOT NULL,
    idMedico INT NOT NULL,
    PRIMARY KEY (idDisponibilidade),
    CONSTRAINT fkDisponibilidadeMedico
        FOREIGN KEY (idMedico)
        REFERENCES MEDICO(idMedico),
    CONSTRAINT ckDisponibilidadeHorario
        CHECK (horaInicio < horaFim),
    CONSTRAINT ckDisponibilidadeDia
        CHECK (diaSemana IN (
            'Segunda', 'Terca', 'Quarta',
            'Quinta', 'Sexta', 'Sabado', 'Domingo'
        ))
);


CREATE TABLE CONSULTA (
    idConsulta INT AUTO_INCREMENT,
    dataHoraConsulta DATETIME NOT NULL,
    dataHoraAgendamento DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    statusConsulta VARCHAR(20) NOT NULL DEFAULT 'Agendada',
    observacaoConsulta VARCHAR(255),
    idPaciente INT NOT NULL,
    idMedico INT NOT NULL,
    dataHoraConsultaAtiva DATETIME NULL,
    PRIMARY KEY (idConsulta),
    CONSTRAINT ukConsultaMedicoHorarioAtivo
        UNIQUE (idMedico, dataHoraConsultaAtiva),
    CONSTRAINT fkConsultaPaciente
        FOREIGN KEY (idPaciente)
        REFERENCES PACIENTE(idPaciente),
    CONSTRAINT fkConsultaMedico
        FOREIGN KEY (idMedico)
        REFERENCES MEDICO(idMedico),
    CONSTRAINT ckConsultaStatus
        CHECK (statusConsulta IN (
            'Agendada', 'Confirmada', 'Realizada',
            'Cancelada', 'Faltou'
        ))
);


CREATE TABLE PRONTUARIO (
    idProntuario INT AUTO_INCREMENT,
    dataAbertura DATE NOT NULL,
    observacaoGeral TEXT,
    idPaciente INT NOT NULL,
    PRIMARY KEY (idProntuario),
    CONSTRAINT ukProntuarioPaciente UNIQUE (idPaciente),
    CONSTRAINT fkProntuarioPaciente
        FOREIGN KEY (idPaciente)
        REFERENCES PACIENTE(idPaciente)
);


CREATE TABLE ATENDIMENTO (
    idAtendimento INT AUTO_INCREMENT,
    dataHoraAtendimento DATETIME NOT NULL,
    queixaPrincipal TEXT,
    diagnostico TEXT,
    condutaMedica TEXT,
    idConsulta INT NOT NULL,
    idProntuario INT NOT NULL,
    PRIMARY KEY (idAtendimento),
    CONSTRAINT ukAtendimentoConsulta UNIQUE (idConsulta),
    CONSTRAINT fkAtendimentoConsulta
        FOREIGN KEY (idConsulta)
        REFERENCES CONSULTA(idConsulta),
    CONSTRAINT fkAtendimentoProntuario
        FOREIGN KEY (idProntuario)
        REFERENCES PRONTUARIO(idProntuario)
);


CREATE TABLE PRESCRICAO (
    idPrescricao INT AUTO_INCREMENT,
    dataPrescricao DATE NOT NULL,
    observacaoPrescricao TEXT,
    idAtendimento INT NOT NULL,
    PRIMARY KEY (idPrescricao),
    CONSTRAINT fkPrescricaoAtendimento
        FOREIGN KEY (idAtendimento)
        REFERENCES ATENDIMENTO(idAtendimento)
);


CREATE TABLE ITEM_PRESCRICAO (
    idItemPrescricao INT AUTO_INCREMENT,
    nomeMedicamento VARCHAR(100) NOT NULL,
    dosagem VARCHAR(50) NOT NULL,
    frequencia VARCHAR(100) NOT NULL,
    duracaoTratamento VARCHAR(50),
    quantidade VARCHAR(30),
    idPrescricao INT NOT NULL,
    PRIMARY KEY (idItemPrescricao),
    CONSTRAINT fkItemPrescricao
        FOREIGN KEY (idPrescricao)
        REFERENCES PRESCRICAO(idPrescricao)
);


CREATE TABLE EXAME (
    idExame INT AUTO_INCREMENT,
    nomeExame VARCHAR(100) NOT NULL,
    dataSolicitacao DATE NOT NULL,
    dataRealizacao DATE,
    resultadoExame TEXT,
    statusExame VARCHAR(20) NOT NULL DEFAULT 'Solicitado',
    idAtendimento INT NOT NULL,
    PRIMARY KEY (idExame),
    CONSTRAINT fkExameAtendimento
        FOREIGN KEY (idAtendimento)
        REFERENCES ATENDIMENTO(idAtendimento),
    CONSTRAINT ckExameStatus
        CHECK (statusExame IN (
            'Solicitado', 'Agendado', 'Realizado', 'Cancelado'
        ))
);


CREATE TABLE CONVENIO (
    idConvenio INT AUTO_INCREMENT,
    nomeConvenio VARCHAR(100) NOT NULL,
    cnpjConvenio VARCHAR(14),
    telefoneConvenio VARCHAR(15),
    situacaoConvenio VARCHAR(20) NOT NULL DEFAULT 'Ativo',
    PRIMARY KEY (idConvenio),
    CONSTRAINT ukConvenioCNPJ UNIQUE (cnpjConvenio),
    CONSTRAINT ckConvenioSituacao
        CHECK (situacaoConvenio IN ('Ativo', 'Inativo'))
);


CREATE TABLE PACIENTE_CONVENIO (
    idPacienteConvenio INT AUTO_INCREMENT,
    numeroCarteira VARCHAR(40) NOT NULL,
    dataValidade DATE,
    idPaciente INT NOT NULL,
    idConvenio INT NOT NULL,
    PRIMARY KEY (idPacienteConvenio),
    CONSTRAINT ukPacienteConvenioCarteira
        UNIQUE (idConvenio, numeroCarteira),
    CONSTRAINT fkPacienteConvenioPaciente
        FOREIGN KEY (idPaciente)
        REFERENCES PACIENTE(idPaciente),
    CONSTRAINT fkPacienteConvenioConvenio
        FOREIGN KEY (idConvenio)
        REFERENCES CONVENIO(idConvenio)
);


CREATE TABLE PAGAMENTO (
    idPagamento INT AUTO_INCREMENT,
    dataPagamento DATETIME,
    valorPagamento DECIMAL(10,2) NOT NULL,
    formaPagamento VARCHAR(30) NOT NULL,
    statusPagamento VARCHAR(20) NOT NULL DEFAULT 'Pendente',
    idConsulta INT NOT NULL,
    PRIMARY KEY (idPagamento),
    CONSTRAINT fkPagamentoConsulta
        FOREIGN KEY (idConsulta)
        REFERENCES CONSULTA(idConsulta),
    CONSTRAINT ckPagamentoValor
        CHECK (valorPagamento >= 0),
    CONSTRAINT ckPagamentoForma
        CHECK (formaPagamento IN (
            'Dinheiro', 'Pix', 'Cartao', 'Transferencia', 'Convenio'
        )),
    CONSTRAINT ckPagamentoStatus
        CHECK (statusPagamento IN (
            'Pendente', 'Pago', 'Cancelado', 'Estornado'
        ))
);


DELIMITER $$


CREATE TRIGGER trgPacienteCriarProntuario
AFTER INSERT ON PACIENTE
FOR EACH ROW
BEGIN
    INSERT INTO PRONTUARIO (
        dataAbertura,
        idPaciente
    )
    VALUES (
        CURDATE(),
        NEW.idPaciente
    );
END$$


CREATE TRIGGER trgPacienteConvenioAtivoInsert
BEFORE INSERT ON PACIENTE_CONVENIO
FOR EACH ROW
BEGIN
    DECLARE v_convenio_ativo INT DEFAULT 0;

    SELECT COUNT(*)
    INTO v_convenio_ativo
    FROM CONVENIO
    WHERE idConvenio = NEW.idConvenio
      AND situacaoConvenio = 'Ativo';

    IF v_convenio_ativo = 0 THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Nao e permitido associar paciente a convenio inativo.';
    END IF;
END$$


CREATE TRIGGER trgPacienteConvenioAtivoUpdate
BEFORE UPDATE ON PACIENTE_CONVENIO
FOR EACH ROW
BEGIN
    DECLARE v_convenio_ativo INT DEFAULT 0;

    SELECT COUNT(*)
    INTO v_convenio_ativo
    FROM CONVENIO
    WHERE idConvenio = NEW.idConvenio
      AND situacaoConvenio = 'Ativo';

    IF v_convenio_ativo = 0 THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Nao e permitido associar paciente a convenio inativo.';
    END IF;
END$$


CREATE TRIGGER trgConsultaDisponibilidadeInsert
BEFORE INSERT ON CONSULTA
FOR EACH ROW
BEGIN
    DECLARE v_disponibilidade INT DEFAULT 0;

    IF NEW.statusConsulta <> 'Cancelada' THEN
        SET NEW.dataHoraConsultaAtiva = NEW.dataHoraConsulta;

        SELECT COUNT(*)
        INTO v_disponibilidade
        FROM DISPONIBILIDADE_MEDICA d
        WHERE d.idMedico = NEW.idMedico
          AND d.diaSemana = CASE DAYOFWEEK(NEW.dataHoraConsulta)
                WHEN 1 THEN 'Domingo'
                WHEN 2 THEN 'Segunda'
                WHEN 3 THEN 'Terca'
                WHEN 4 THEN 'Quarta'
                WHEN 5 THEN 'Quinta'
                WHEN 6 THEN 'Sexta'
                WHEN 7 THEN 'Sabado'
          END
          AND TIME(NEW.dataHoraConsulta) >= d.horaInicio
          AND TIME(NEW.dataHoraConsulta) < d.horaFim;

        IF v_disponibilidade = 0 THEN
            SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Medico sem disponibilidade para o dia e horario informado.';
        END IF;
    ELSE
        SET NEW.dataHoraConsultaAtiva = NULL;
    END IF;
END$$


CREATE TRIGGER trgConsultaDisponibilidadeUpdate
BEFORE UPDATE ON CONSULTA
FOR EACH ROW
BEGIN
    DECLARE v_disponibilidade INT DEFAULT 0;

    IF NEW.statusConsulta <> 'Cancelada' THEN
        SET NEW.dataHoraConsultaAtiva = NEW.dataHoraConsulta;

        SELECT COUNT(*)
        INTO v_disponibilidade
        FROM DISPONIBILIDADE_MEDICA d
        WHERE d.idMedico = NEW.idMedico
          AND d.diaSemana = CASE DAYOFWEEK(NEW.dataHoraConsulta)
                WHEN 1 THEN 'Domingo'
                WHEN 2 THEN 'Segunda'
                WHEN 3 THEN 'Terca'
                WHEN 4 THEN 'Quarta'
                WHEN 5 THEN 'Quinta'
                WHEN 6 THEN 'Sexta'
                WHEN 7 THEN 'Sabado'
          END
          AND TIME(NEW.dataHoraConsulta) >= d.horaInicio
          AND TIME(NEW.dataHoraConsulta) < d.horaFim;

        IF v_disponibilidade = 0 THEN
            SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Medico sem disponibilidade para o dia e horario informado.';
        END IF;
    ELSE
        SET NEW.dataHoraConsultaAtiva = NULL;
    END IF;
END$$


CREATE TRIGGER trgConsultaPacienteAtendimentoUpdate
BEFORE UPDATE ON CONSULTA
FOR EACH ROW
BEGIN
    DECLARE v_inconsistencia INT DEFAULT 0;

    SELECT COUNT(*)
    INTO v_inconsistencia
    FROM ATENDIMENTO a
    INNER JOIN PRONTUARIO p
        ON p.idProntuario = a.idProntuario
    WHERE a.idConsulta = OLD.idConsulta
      AND p.idPaciente <> NEW.idPaciente;

    IF v_inconsistencia > 0 THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'A alteracao do paciente causaria inconsistencia com o prontuario do atendimento.';
    END IF;
END$$


CREATE TRIGGER trgProntuarioPacienteAtendimentoUpdate
BEFORE UPDATE ON PRONTUARIO
FOR EACH ROW
BEGIN
    DECLARE v_inconsistencia INT DEFAULT 0;

    SELECT COUNT(*)
    INTO v_inconsistencia
    FROM ATENDIMENTO a
    INNER JOIN CONSULTA c
        ON c.idConsulta = a.idConsulta
    WHERE a.idProntuario = OLD.idProntuario
      AND c.idPaciente <> NEW.idPaciente;

    IF v_inconsistencia > 0 THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'A alteracao do paciente causaria inconsistencia com a consulta do atendimento.';
    END IF;
END$$


CREATE TRIGGER trgAtendimentoProntuarioInsert
BEFORE INSERT ON ATENDIMENTO
FOR EACH ROW
BEGIN
    DECLARE v_vinculo INT DEFAULT 0;

    SELECT COUNT(*)
    INTO v_vinculo
    FROM CONSULTA c
    INNER JOIN PRONTUARIO p
        ON p.idPaciente = c.idPaciente
    WHERE c.idConsulta = NEW.idConsulta
      AND p.idProntuario = NEW.idProntuario;

    IF v_vinculo = 0 THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'O prontuario informado nao pertence ao paciente da consulta.';
    END IF;
END$$


CREATE TRIGGER trgAtendimentoProntuarioUpdate
BEFORE UPDATE ON ATENDIMENTO
FOR EACH ROW
BEGIN
    DECLARE v_vinculo INT DEFAULT 0;

    SELECT COUNT(*)
    INTO v_vinculo
    FROM CONSULTA c
    INNER JOIN PRONTUARIO p
        ON p.idPaciente = c.idPaciente
    WHERE c.idConsulta = NEW.idConsulta
      AND p.idProntuario = NEW.idProntuario;

    IF v_vinculo = 0 THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'O prontuario informado nao pertence ao paciente da consulta.';
    END IF;
END$$


DELIMITER ;