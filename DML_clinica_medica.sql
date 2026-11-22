USE CLINICA_MEDICA;

DELIMITER $$

CREATE PROCEDURE popular_clinica_medica()
BEGIN
    DECLARE i INT DEFAULT 1;
    DECLARE v_prontuario INT;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    WHILE i <= 100 DO
        INSERT INTO ESPECIALIDADE (nomeEspecialidade, descricaoEspecialidade)
        VALUES (CONCAT('Especialidade ', i), CONCAT('Descricao da especialidade ', i));
        SET i = i + 1;
    END WHILE;

    SET i = 1;
    WHILE i <= 100 DO
        INSERT INTO MEDICO (crmMedico, nomeMedico, telefoneMedico, emailMedico)
        VALUES (
            LPAD(i, 7, '0'),
            CONCAT('Medico ', i),
            CONCAT('28999', LPAD(i, 6, '0')),
            CONCAT('medico', i, '@clinica.com.br')
        );
        SET i = i + 1;
    END WHILE;

    SET i = 1;
    WHILE i <= 100 DO
        INSERT INTO PACIENTE (cpfPaciente, nomePaciente, dtNascimento, sexoPaciente, telefonePaciente, emailPaciente, enderecoPaciente)
        VALUES (
            LPAD(i, 11, '0'),
            CONCAT('Paciente ', i),
            DATE_SUB('2000-01-01', INTERVAL (i % 50) YEAR),
            CASE MOD(i, 2)
                WHEN 0 THEN 'Feminino'
                ELSE 'Masculino'
            END,
            CONCAT('28988', LPAD(i, 6, '0')),
            CONCAT('paciente', i, '@email.com'),
            CONCAT('Endereco ', i)
        );
        SET i = i + 1;
    END WHILE;

    SET i = 1;
    WHILE i <= 100 DO
        INSERT INTO MEDICO_ESPECIALIDADE (idMedico, idEspecialidade)
        VALUES (i, i);
        SET i = i + 1;
    END WHILE;

    SET i = 1;
    WHILE i <= 100 DO
        INSERT INTO USUARIO (nomeUsuario, loginUsuario, senhaHash, perfilUsuario, emailUsuario, situacaoUsuario, idMedico)
        VALUES (
            CONCAT('Usuario ', i),
            CONCAT('usuario', i),
            SHA2(CONCAT('senha', i), 256),
            CASE MOD(i, 3)
                WHEN 0 THEN 'Administrador'
                WHEN 1 THEN 'Atendimento'
                ELSE 'Medico'
            END,
            CONCAT('usuario', i, '@clinica.com.br'),
            'Ativo',
            i
        );
        SET i = i + 1;
    END WHILE;

    SET i = 1;
    WHILE i <= 100 DO
        INSERT INTO DISPONIBILIDADE_MEDICA (diaSemana, horaInicio, horaFim, idMedico)
        VALUES ('Segunda', '08:00:00', '18:00:00', i);
        SET i = i + 1;
    END WHILE;

    SET i = 1;
    WHILE i <= 100 DO
        INSERT INTO CONSULTA (dataHoraConsulta, statusConsulta, observacaoConsulta, idPaciente, idMedico)
        VALUES (
            DATE_ADD('2027-01-04 09:00:00', INTERVAL i WEEK),
            'Agendada',
            CONCAT('Observacao da consulta ', i),
            i,
            i
        );
        SET i = i + 1;
    END WHILE;

    SET i = 1;
    WHILE i <= 100 DO
        INSERT INTO CONVENIO (nomeConvenio, cnpjConvenio, telefoneConvenio, situacaoConvenio)
        VALUES (
            CONCAT('Convenio ', i),
            LPAD(i, 14, '0'),
            CONCAT('28355', LPAD(i, 6, '0')),
            'Ativo'
        );
        SET i = i + 1;
    END WHILE;

    SET i = 1;
    WHILE i <= 100 DO
        INSERT INTO PACIENTE_CONVENIO (numeroCarteira, dataValidade, idPaciente, idConvenio)
        VALUES (
            CONCAT('CARTEIRA', LPAD(i, 6, '0')),
            DATE_ADD('2028-01-01', INTERVAL i MONTH),
            i,
            i
        );
        SET i = i + 1;
    END WHILE;

    SET i = 1;
    WHILE i <= 100 DO
        SELECT p.idProntuario
        INTO v_prontuario
        FROM PRONTUARIO p
        INNER JOIN CONSULTA c ON c.idPaciente = p.idPaciente
        WHERE c.idConsulta = i;

        INSERT INTO ATENDIMENTO (dataHoraAtendimento, queixaPrincipal, diagnostico, condutaMedica, idConsulta, idProntuario)
        VALUES (
            DATE_ADD('2027-01-04 09:15:00', INTERVAL i WEEK),
            CONCAT('Queixa principal ', i),
            CONCAT('Diagnostico ', i),
            CONCAT('Conduta medica ', i),
            i,
            v_prontuario
        );
        SET i = i + 1;
    END WHILE;

    SET i = 1;
    WHILE i <= 100 DO
        INSERT INTO PRESCRICAO (dataPrescricao, observacaoPrescricao, idAtendimento)
        VALUES (
            DATE_ADD('2027-01-04', INTERVAL i WEEK),
            CONCAT('Observacao prescricao ', i),
            i
        );
        SET i = i + 1;
    END WHILE;

    SET i = 1;
    WHILE i <= 100 DO
        INSERT INTO ITEM_PRESCRICAO (nomeMedicamento, dosagem, frequencia, duracaoTratamento, quantidade, idPrescricao)
        VALUES (
            CONCAT('Medicamento ', i),
            '500 mg',
            '8 em 8 horas',
            '7 dias',
            '21 comprimidos',
            i
        );
        SET i = i + 1;
    END WHILE;

    SET i = 1;
    WHILE i <= 100 DO
        INSERT INTO EXAME (nomeExame, dataSolicitacao, dataRealizacao, resultadoExame, statusExame, idAtendimento)
        VALUES (
            CONCAT('Exame ', i),
            DATE_ADD('2027-01-04', INTERVAL i WEEK),
            DATE_ADD('2027-01-05', INTERVAL i WEEK),
            CONCAT('Resultado ', i),
            'Realizado',
            i
        );
        SET i = i + 1;
    END WHILE;

    SET i = 1;
    WHILE i <= 100 DO
        INSERT INTO PAGAMENTO (dataPagamento, valorPagamento, formaPagamento, statusPagamento, idConsulta)
        VALUES (
            DATE_ADD('2027-01-04 10:00:00', INTERVAL i WEEK),
            150.00,
            CASE MOD(i, 4)
                WHEN 0 THEN 'Dinheiro'
                WHEN 1 THEN 'Pix'
                WHEN 2 THEN 'Cartao'
                ELSE 'Transferencia'
            END,
            'Pago',
            i
        );
        SET i = i + 1;
    END WHILE;

    COMMIT;
END$$

DELIMITER ;

CALL popular_clinica_medica();
DROP PROCEDURE IF EXISTS popular_clinica_medica;

SELECT 'PACIENTE' AS tabela, COUNT(*) AS total FROM PACIENTE
UNION ALL SELECT 'MEDICO', COUNT(*) FROM MEDICO
UNION ALL SELECT 'ESPECIALIDADE', COUNT(*) FROM ESPECIALIDADE
UNION ALL SELECT 'MEDICO_ESPECIALIDADE', COUNT(*) FROM MEDICO_ESPECIALIDADE
UNION ALL SELECT 'USUARIO', COUNT(*) FROM USUARIO
UNION ALL SELECT 'DISPONIBILIDADE_MEDICA', COUNT(*) FROM DISPONIBILIDADE_MEDICA
UNION ALL SELECT 'CONSULTA', COUNT(*) FROM CONSULTA
UNION ALL SELECT 'PRONTUARIO', COUNT(*) FROM PRONTUARIO
UNION ALL SELECT 'ATENDIMENTO', COUNT(*) FROM ATENDIMENTO
UNION ALL SELECT 'PRESCRICAO', COUNT(*) FROM PRESCRICAO
UNION ALL SELECT 'ITEM_PRESCRICAO', COUNT(*) FROM ITEM_PRESCRICAO
UNION ALL SELECT 'EXAME', COUNT(*) FROM EXAME
UNION ALL SELECT 'CONVENIO', COUNT(*) FROM CONVENIO
UNION ALL SELECT 'PACIENTE_CONVENIO', COUNT(*) FROM PACIENTE_CONVENIO
UNION ALL SELECT 'PAGAMENTO', COUNT(*) FROM PAGAMENTO;