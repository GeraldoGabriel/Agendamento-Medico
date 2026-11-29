USE CLINICA_MEDICA;

DROP PROCEDURE IF EXISTS popular_clinica_medica;

DELIMITER $$

CREATE PROCEDURE popular_clinica_medica()
BEGIN
    DECLARE i INT DEFAULT 1;
    DECLARE v_prontuario INT;
    DECLARE v_base_esp INT DEFAULT 0;
    DECLARE v_base_med INT DEFAULT 0;
    DECLARE v_base_pac INT DEFAULT 0;
    DECLARE v_base_con INT DEFAULT 0;
    DECLARE v_base_conv INT DEFAULT 0;
    DECLARE v_base_atend INT DEFAULT 0;
    DECLARE v_base_presc INT DEFAULT 0;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    SELECT COALESCE(MAX(idEspecialidade), 0) INTO v_base_esp FROM ESPECIALIDADE;

    INSERT INTO ESPECIALIDADE (nomeEspecialidade, descricaoEspecialidade) VALUES
        ('Cardiologia', 'Diagnostico e tratamento de doencas do coracao e sistema circulatorio'),
        ('Pediatria', 'Acompanhamento medico preventivo e curativo de criancas e adolescentes'),
        ('Ortopedia e Traumatologia', 'Tratamento de lesoes e doencas do aparelho locomotor, ossos e articulacoes'),
        ('Dermatologia', 'Diagnostico e tratamento clinico-cirurgico de doencas da pele, cabelos e unhas'),
        ('Ginecologia e Obstetricia', 'Saude integral da mulher, acompanhamento ginecologico e pre-natal'),
        ('Neurologia', 'Avaliacao e tratamento de disturbios do sistema nervoso central e periferico'),
        ('Oftalmologia', 'Exames de vista, diagnostico e tratamento de doencas oculares'),
        ('Endocrinologia', 'Tratamento de disturbios hormonais, tireoide, diabetes e metabolismo'),
        ('Otorrinolaringologia', 'Atendimento clinico de ouvido, nariz, garganta e vias aereas superiores'),
        ('Clinica Geral', 'Atendimento medico primario, check-up geral e encaminhamento especializado');

    SET i = 1;
    WHILE i <= 90 DO
        INSERT INTO ESPECIALIDADE (nomeEspecialidade, descricaoEspecialidade)
        VALUES (
            CONCAT('Especialidade Complementar ', v_base_esp + 10 + i),
            CONCAT('Descricao da especialidade complementar ', v_base_esp + 10 + i)
        );
        SET i = i + 1;
    END WHILE;
    
    SELECT COALESCE(MAX(idMedico), 0) INTO v_base_med FROM MEDICO;

    INSERT INTO MEDICO (crmMedico, nomeMedico, telefoneMedico, emailMedico) VALUES
        ('10101-ES', 'Dr. Carlos Eduardo Mendes', '28999110001', 'carlos.mendes@clinica.com.br'),
        ('10102-ES', 'Dra. Mariana Ferreira Lima', '28999110002', 'mariana.lima@clinica.com.br'),
        ('10103-ES', 'Dr. Rafael Augusto Nogueira', '28999110003', 'rafael.nogueira@clinica.com.br'),
        ('10104-ES', 'Dra. Beatriz Almeida Costa', '28999110004', 'beatriz.costa@clinica.com.br'),
        ('10105-ES', 'Dra. Juliana Martins Rocha', '28999110005', 'juliana.rocha@clinica.com.br'),
        ('10106-ES', 'Dr. Fernando Henrique Vasconcelos', '28999110006', 'fernando.vasconcelos@clinica.com.br'),
        ('10107-ES', 'Dra. Camila Ribeiro Duarte', '28999110007', 'camila.duarte@clinica.com.br'),
        ('10108-ES', 'Dr. Lucas Gabriel Santana', '28999110008', 'lucas.santana@clinica.com.br'),
        ('10109-ES', 'Dra. Patricia Soares Monteiro', '28999110009', 'patricia.monteiro@clinica.com.br'),
        ('10110-ES', 'Dr. Thiago Moreira Azevedo', '28999110010', 'thiago.azevedo@clinica.com.br');

    SET i = 1;
    WHILE i <= 90 DO
        INSERT INTO MEDICO (crmMedico, nomeMedico, telefoneMedico, emailMedico)
        VALUES (
            LPAD(v_base_med + 10 + i, 7, '0'),
            CONCAT('Medico ', v_base_med + 10 + i),
            CONCAT('28999', LPAD(v_base_med + 10 + i, 6, '0')),
            CONCAT('medico', v_base_med + 10 + i, '@clinica.com.br')
        );
        SET i = i + 1;
    END WHILE;

    SELECT COALESCE(MAX(idPaciente), 0) INTO v_base_pac FROM PACIENTE;

    INSERT INTO PACIENTE (cpfPaciente, nomePaciente, dtNascimento, sexoPaciente, telefonePaciente, emailPaciente, enderecoPaciente) VALUES
        ('11122233301', 'Ana Clara Souza Oliveira', '1992-04-15', 'Feminino', '28998220001', 'ana.oliveira@email.com', 'Rua Dr. Wanderley, 120 - Centro, Alegre - ES'),
        ('11122233302', 'Bruno Henrique Silva Santos', '1985-09-22', 'Masculino', '28998220002', 'bruno.santos@email.com', 'Av. Jeronimo Monteiro, 450 - Centro, Alegre - ES'),
        ('11122233303', 'Camila Rodrigues Pereira', '1998-11-03', 'Feminino', '28998220003', 'camila.pereira@email.com', 'Rua Sete de Setembro, 88 - Guararema, Alegre - ES'),
        ('11122233304', 'Daniel Costa Carvalho', '1978-02-19', 'Masculino', '28998220004', 'daniel.carvalho@email.com', 'Rua Capitao Teixeira, 310 - Vila do Sul, Alegre - ES'),
        ('11122233305', 'Eduarda Alves Nascimento', '2001-07-30', 'Feminino', '28998220005', 'eduarda.nascimento@email.com', 'Rua Major Caetano, 55 - Centro, Alegre - ES'),
        ('11122233306', 'Felipe Gomes Martins', '1990-12-11', 'Masculino', '28998220006', 'felipe.martins@email.com', 'Rua Quintino Bocaiuva, 214 - Centro, Alegre - ES'),
        ('11122233307', 'Gabriela Lima Fernandes', '1995-05-27', 'Feminino', '28998220007', 'gabriela.fernandes@email.com', 'Av. Olivio Correa Pedrosa, 602 - Campo Acima, Alegre - ES'),
        ('11122233308', 'Henrique Barbosa Araujo', '1969-08-14', 'Masculino', '28998220008', 'henrique.araujo@email.com', 'Rua Muniz Freire, 175 - Centro, Alegre - ES'),
        ('11122233309', 'Isabela Cristina Ribeiro', '1988-03-08', 'Feminino', '28998220009', 'isabela.ribeiro@email.com', 'Rua Demetrio Ribeiro, 92 - Triangulo, Alegre - ES'),
        ('11122233310', 'Joao Pedro Teixeira Dias', '2015-10-25', 'Masculino', '28998220010', 'joao.dias@email.com', 'Rua Coronel Chabudee, 41 - Centro, Alegre - ES');

    -- Enriquece as observacoes gerais dos 10 primeiros prontuarios criados pela trigger
    UPDATE PRONTUARIO SET observacaoGeral = 'Tipo sanguineo O+. Sem alergias medicamentosas relatadas.' WHERE idPaciente = v_base_pac + 1;
    UPDATE PRONTUARIO SET observacaoGeral = 'Tipo sanguineo A+. Historico familiar de hipertensao.' WHERE idPaciente = v_base_pac + 2;
    UPDATE PRONTUARIO SET observacaoGeral = 'Tipo sanguineo B+. Alergia leve a dipirona.' WHERE idPaciente = v_base_pac + 3;
    UPDATE PRONTUARIO SET observacaoGeral = 'Tipo sanguineo O-. Praticante de corrida; acompanhamento ortopedico.' WHERE idPaciente = v_base_pac + 4;
    UPDATE PRONTUARIO SET observacaoGeral = 'Tipo sanguineo A-. Sem comorbidades previas.' WHERE idPaciente = v_base_pac + 5;
    UPDATE PRONTUARIO SET observacaoGeral = 'Tipo sanguineo AB+. Em acompanhamento neurologico preventivo.' WHERE idPaciente = v_base_pac + 6;
    UPDATE PRONTUARIO SET observacaoGeral = 'Tipo sanguineo O+. Uso de lentes corretivas para miopia.' WHERE idPaciente = v_base_pac + 7;
    UPDATE PRONTUARIO SET observacaoGeral = 'Tipo sanguineo A+. Controle periodico de glicemia e tireoide.' WHERE idPaciente = v_base_pac + 8;
    UPDATE PRONTUARIO SET observacaoGeral = 'Tipo sanguineo B-. Rinite alergica sazonal.' WHERE idPaciente = v_base_pac + 9;
    UPDATE PRONTUARIO SET observacaoGeral = 'Tipo sanguineo O+. Calendario vacinal infantil em dia.' WHERE idPaciente = v_base_pac + 10;

    SET i = 1;
    WHILE i <= 90 DO
        INSERT INTO PACIENTE (cpfPaciente, nomePaciente, dtNascimento, sexoPaciente, telefonePaciente, emailPaciente, enderecoPaciente)
        VALUES (
            LPAD(v_base_pac + 10 + i, 11, '0'),
            CONCAT('Paciente ', v_base_pac + 10 + i),
            DATE_SUB('2000-01-01', INTERVAL (i % 50) YEAR),
            CASE MOD(i, 2)
                WHEN 0 THEN 'Feminino'
                ELSE 'Masculino'
            END,
            CONCAT('28988', LPAD(v_base_pac + 10 + i, 6, '0')),
            CONCAT('paciente', v_base_pac + 10 + i, '@email.com'),
            CONCAT('Endereco ', v_base_pac + 10 + i)
        );
        SET i = i + 1;
    END WHILE;

    INSERT INTO MEDICO_ESPECIALIDADE (idMedico, idEspecialidade) VALUES
        (v_base_med + 1, v_base_esp + 1),
        (v_base_med + 2, v_base_esp + 2),
        (v_base_med + 3, v_base_esp + 3),
        (v_base_med + 4, v_base_esp + 4),
        (v_base_med + 5, v_base_esp + 5),
        (v_base_med + 6, v_base_esp + 6),
        (v_base_med + 7, v_base_esp + 7),
        (v_base_med + 8, v_base_esp + 8),
        (v_base_med + 9, v_base_esp + 9),
        (v_base_med + 10, v_base_esp + 10);

    SET i = 1;
    WHILE i <= 90 DO
        INSERT INTO MEDICO_ESPECIALIDADE (idMedico, idEspecialidade)
        VALUES (v_base_med + 10 + i, v_base_esp + 10 + i);
        SET i = i + 1;
    END WHILE;

    INSERT INTO USUARIO (nomeUsuario, loginUsuario, senhaHash, perfilUsuario, emailUsuario, situacaoUsuario, idMedico) VALUES
        ('Administrador Geral', 'admin.clinica', SHA2('admin123', 256), 'Administrador', 'admin@clinica.com.br', 'Ativo', NULL),
        ('Recepcao Central', 'recepcao.central', SHA2('recepcao123', 256), 'Atendimento', 'atendimento@clinica.com.br', 'Ativo', NULL),
        ('Dr. Carlos Eduardo Mendes', 'carlos.mendes', SHA2('medico101', 256), 'Medico', 'carlos.mendes@clinica.com.br', 'Ativo', v_base_med + 1),
        ('Dra. Mariana Ferreira Lima', 'mariana.lima', SHA2('medico102', 256), 'Medico', 'mariana.lima@clinica.com.br', 'Ativo', v_base_med + 2),
        ('Dr. Rafael Augusto Nogueira', 'rafael.nogueira', SHA2('medico103', 256), 'Medico', 'rafael.nogueira@clinica.com.br', 'Ativo', v_base_med + 3),
        ('Dra. Beatriz Almeida Costa', 'beatriz.costa', SHA2('medico104', 256), 'Medico', 'beatriz.costa@clinica.com.br', 'Ativo', v_base_med + 4),
        ('Dra. Juliana Martins Rocha', 'juliana.rocha', SHA2('medico105', 256), 'Medico', 'juliana.rocha@clinica.com.br', 'Ativo', v_base_med + 5),
        ('Dr. Fernando Henrique Vasconcelos', 'fernando.vasc', SHA2('medico106', 256), 'Medico', 'fernando.vasconcelos@clinica.com.br', 'Ativo', v_base_med + 6),
        ('Dra. Camila Ribeiro Duarte', 'camila.duarte', SHA2('medico107', 256), 'Medico', 'camila.duarte@clinica.com.br', 'Ativo', v_base_med + 7),
        ('Dr. Lucas Gabriel Santana', 'lucas.santana', SHA2('medico108', 256), 'Medico', 'lucas.santana@clinica.com.br', 'Ativo', v_base_med + 8);

    SET i = 1;
    WHILE i <= 90 DO
        INSERT INTO USUARIO (nomeUsuario, loginUsuario, senhaHash, perfilUsuario, emailUsuario, situacaoUsuario, idMedico)
        VALUES (
            CONCAT('Usuario ', v_base_med + 10 + i),
            CONCAT('usuario', v_base_med + 10 + i),
            SHA2(CONCAT('senha', v_base_med + 10 + i), 256),
            CASE MOD(i, 3)
                WHEN 0 THEN 'Administrador'
                WHEN 1 THEN 'Atendimento'
                ELSE 'Medico'
            END,
            CONCAT('usuario', v_base_med + 10 + i, '@clinica.com.br'),
            'Ativo',
            v_base_med + 10 + i
        );
        SET i = i + 1;
    END WHILE;
    
    INSERT INTO DISPONIBILIDADE_MEDICA (diaSemana, horaInicio, horaFim, idMedico) VALUES
        ('Segunda', '08:00:00', '18:00:00', v_base_med + 1),
        ('Segunda', '08:00:00', '18:00:00', v_base_med + 2),
        ('Segunda', '08:00:00', '18:00:00', v_base_med + 3),
        ('Segunda', '08:00:00', '18:00:00', v_base_med + 4),
        ('Segunda', '08:00:00', '18:00:00', v_base_med + 5),
        ('Segunda', '08:00:00', '18:00:00', v_base_med + 6),
        ('Segunda', '08:00:00', '18:00:00', v_base_med + 7),
        ('Segunda', '08:00:00', '18:00:00', v_base_med + 8),
        ('Segunda', '08:00:00', '18:00:00', v_base_med + 9),
        ('Segunda', '08:00:00', '18:00:00', v_base_med + 10);

    SET i = 1;
    WHILE i <= 90 DO
        INSERT INTO DISPONIBILIDADE_MEDICA (diaSemana, horaInicio, horaFim, idMedico)
        VALUES ('Segunda', '08:00:00', '18:00:00', v_base_med + 10 + i);
        SET i = i + 1;
    END WHILE;

    SELECT COALESCE(MAX(idConsulta), 0) INTO v_base_con FROM CONSULTA;

    INSERT INTO CONSULTA (dataHoraConsulta, statusConsulta, observacaoConsulta, idPaciente, idMedico) VALUES
        ('2026-12-07 08:00:00', 'Realizada', 'Avaliacao cardiologica de rotina e check-up anual', v_base_pac + 1, v_base_med + 1),
        ('2026-12-07 08:30:00', 'Realizada', 'Consulta pediatrica de acompanhamento', v_base_pac + 10, v_base_med + 2),
        ('2026-12-07 09:00:00', 'Realizada', 'Dor no joelho direito apos atividade fisica', v_base_pac + 4, v_base_med + 3),
        ('2026-12-07 09:30:00', 'Confirmada', 'Avaliacao dermatologica de manchas na pele', v_base_pac + 3, v_base_med + 4),
        ('2026-12-07 10:00:00', 'Confirmada', 'Exames preventivos ginecologicos anuais', v_base_pac + 5, v_base_med + 5),
        ('2026-12-07 10:30:00', 'Agendada', 'Investigacao de cefaleia tensional recorrente', v_base_pac + 6, v_base_med + 6),
        ('2026-12-07 11:00:00', 'Agendada', 'Revisao de grau e exame de fundo de olho', v_base_pac + 7, v_base_med + 7),
        ('2026-12-07 14:00:00', 'Agendada', 'Acompanhamento de funcao tireoidiana', v_base_pac + 8, v_base_med + 8),
        ('2026-12-07 14:30:00', 'Agendada', 'Crise de rinite alergica e obstrucao nasal', v_base_pac + 9, v_base_med + 9),
        ('2026-12-07 15:00:00', 'Agendada', 'Consulta clinica geral para emissao de atestado medico', v_base_pac + 2, v_base_med + 10);

    SET i = 1;
    WHILE i <= 90 DO
        INSERT INTO CONSULTA (dataHoraConsulta, statusConsulta, observacaoConsulta, idPaciente, idMedico)
        VALUES (
            DATE_ADD('2027-01-04 09:00:00', INTERVAL i WEEK),
            'Agendada',
            CONCAT('Observacao da consulta ', v_base_con + 10 + i),
            v_base_pac + 10 + i,
            v_base_med + 10 + i
        );
        SET i = i + 1;
    END WHILE;

    SELECT COALESCE(MAX(idConvenio), 0) INTO v_base_conv FROM CONVENIO;

    INSERT INTO CONVENIO (nomeConvenio, cnpjConvenio, telefoneConvenio, situacaoConvenio) VALUES
        ('Unimed Sul Capixaba', '10000001000101', '2835261001', 'Ativo'),
        ('Bradesco Saude', '10000002000102', '2835261002', 'Ativo'),
        ('Amil Assistencia Medica', '10000003000103', '2835261003', 'Ativo'),
        ('SulAmerica Saude', '10000004000104', '2835261004', 'Ativo'),
        ('Samp Espirito Santo', '10000005000105', '2835261005', 'Ativo'),
        ('Sao Bernardo Saude', '10000006000106', '2835261006', 'Ativo'),
        ('Cassi - Banco do Brasil', '10000007000107', '2835261007', 'Ativo'),
        ('Geap Autogestao em Saude', '10000008000108', '2835261008', 'Ativo'),
        ('Postal Saude', '10000009000109', '2835261009', 'Ativo'),
        ('Plano Clinica Plus', '10000010000110', '2835261010', 'Ativo');

    SET i = 1;
    WHILE i <= 90 DO
        INSERT INTO CONVENIO (nomeConvenio, cnpjConvenio, telefoneConvenio, situacaoConvenio)
        VALUES (
            CONCAT('Convenio ', v_base_conv + 10 + i),
            LPAD(v_base_conv + 10 + i, 14, '0'),
            CONCAT('28355', LPAD(v_base_conv + 10 + i, 6, '0')),
            'Ativo'
        );
        SET i = i + 1;
    END WHILE;

    INSERT INTO PACIENTE_CONVENIO (numeroCarteira, dataValidade, idPaciente, idConvenio) VALUES
        ('UNI-2026-0001', '2028-12-31', v_base_pac + 1, v_base_conv + 1),
        ('BRA-2026-0002', '2028-11-30', v_base_pac + 2, v_base_conv + 2),
        ('AMI-2026-0003', '2028-10-31', v_base_pac + 3, v_base_conv + 3),
        ('SUL-2026-0004', '2028-09-30', v_base_pac + 4, v_base_conv + 4),
        ('SAM-2026-0005', '2028-08-31', v_base_pac + 5, v_base_conv + 5),
        ('SBS-2026-0006', '2028-07-31', v_base_pac + 6, v_base_conv + 6),
        ('CAS-2026-0007', '2028-06-30', v_base_pac + 7, v_base_conv + 7),
        ('GEA-2026-0008', '2028-05-31', v_base_pac + 8, v_base_conv + 8),
        ('POS-2026-0009', '2028-04-30', v_base_pac + 9, v_base_conv + 9),
        ('PLU-2026-0010', '2028-03-31', v_base_pac + 10, v_base_conv + 10);

    SET i = 1;
    WHILE i <= 90 DO
        INSERT INTO PACIENTE_CONVENIO (numeroCarteira, dataValidade, idPaciente, idConvenio)
        VALUES (
            CONCAT('CARTEIRA', LPAD(v_base_pac + 10 + i, 6, '0')),
            DATE_ADD('2028-01-01', INTERVAL i MONTH),
            v_base_pac + 10 + i,
            v_base_conv + 10 + i
        );
        SET i = i + 1;
    END WHILE;

    SELECT COALESCE(MAX(idAtendimento), 0) INTO v_base_atend FROM ATENDIMENTO;

    INSERT INTO ATENDIMENTO (dataHoraAtendimento, queixaPrincipal, diagnostico, condutaMedica, idConsulta, idProntuario)
    SELECT '2026-12-07 08:10:00', 'Cansaco leve aos esforcos moderados', 'Hipertensao arterial estagio 1', 'Iniciar anti-hipertensivo e solicitar ECG', c.idConsulta, p.idProntuario
    FROM CONSULTA c INNER JOIN PRONTUARIO p ON p.idPaciente = c.idPaciente WHERE c.idConsulta = v_base_con + 1;

    INSERT INTO ATENDIMENTO (dataHoraAtendimento, queixaPrincipal, diagnostico, condutaMedica, idConsulta, idProntuario)
    SELECT '2026-12-07 08:40:00', 'Febre baixa e dor de garganta ha 2 dias', 'Amigdalite bacteriana aguda', 'Antibioticoterapia oral por 7 dias e hidratacao', c.idConsulta, p.idProntuario
    FROM CONSULTA c INNER JOIN PRONTUARIO p ON p.idPaciente = c.idPaciente WHERE c.idConsulta = v_base_con + 2;

    INSERT INTO ATENDIMENTO (dataHoraAtendimento, queixaPrincipal, diagnostico, condutaMedica, idConsulta, idProntuario)
    SELECT '2026-12-07 09:10:00', 'Dor articular no joelho direito ao correr', 'Tendinite patelar leve', 'Repouso relativo, anti-inflamatorio e raio-X', c.idConsulta, p.idProntuario
    FROM CONSULTA c INNER JOIN PRONTUARIO p ON p.idPaciente = c.idPaciente WHERE c.idConsulta = v_base_con + 3;

    INSERT INTO ATENDIMENTO (dataHoraAtendimento, queixaPrincipal, diagnostico, condutaMedica, idConsulta, idProntuario)
    SELECT '2026-12-07 09:40:00', 'Manchas descamativas no antebraco', 'Dermatite seborreica localizada', 'Uso topico de antifungico e hidratante neutro', c.idConsulta, p.idProntuario
    FROM CONSULTA c INNER JOIN PRONTUARIO p ON p.idPaciente = c.idPaciente WHERE c.idConsulta = v_base_con + 4;

    INSERT INTO ATENDIMENTO (dataHoraAtendimento, queixaPrincipal, diagnostico, condutaMedica, idConsulta, idProntuario)
    SELECT '2026-12-07 10:10:00', 'Consulta preventiva de rotina', 'Exame fisico dentro da normalidade', 'Suplementacao vitaminica e ultrassonografia pelvica', c.idConsulta, p.idProntuario
    FROM CONSULTA c INNER JOIN PRONTUARIO p ON p.idPaciente = c.idPaciente WHERE c.idConsulta = v_base_con + 5;

    INSERT INTO ATENDIMENTO (dataHoraAtendimento, queixaPrincipal, diagnostico, condutaMedica, idConsulta, idProntuario)
    SELECT '2026-12-07 10:40:00', 'Dor de cabeca frontal no fim da tarde', 'Cefaleia tensional episodica', 'Analgesico sintomatico e higiene do sono', c.idConsulta, p.idProntuario
    FROM CONSULTA c INNER JOIN PRONTUARIO p ON p.idPaciente = c.idPaciente WHERE c.idConsulta = v_base_con + 6;

    INSERT INTO ATENDIMENTO (dataHoraAtendimento, queixaPrincipal, diagnostico, condutaMedica, idConsulta, idProntuario)
    SELECT '2026-12-07 11:10:00', 'Ardencia ocular apos uso prolongado de computador', 'Sindrome do olho seco leve', 'Colirio lubrificante e mapeamento de retina', c.idConsulta, p.idProntuario
    FROM CONSULTA c INNER JOIN PRONTUARIO p ON p.idPaciente = c.idPaciente WHERE c.idConsulta = v_base_con + 7;

    INSERT INTO ATENDIMENTO (dataHoraAtendimento, queixaPrincipal, diagnostico, condutaMedica, idConsulta, idProntuario)
    SELECT '2026-12-07 14:10:00', 'Fadiga e ganho de peso recente', 'Hipotireoidismo subclinico', 'Reposicao hormonal e dosagem serica de TSH/T4L', c.idConsulta, p.idProntuario
    FROM CONSULTA c INNER JOIN PRONTUARIO p ON p.idPaciente = c.idPaciente WHERE c.idConsulta = v_base_con + 8;

    INSERT INTO ATENDIMENTO (dataHoraAtendimento, queixaPrincipal, diagnostico, condutaMedica, idConsulta, idProntuario)
    SELECT '2026-12-07 14:40:00', 'Espirros frequentes e coriza matinal', 'Rinite alergica perene', 'Anti-histaminico oral e lavagem nasal com soro', c.idConsulta, p.idProntuario
    FROM CONSULTA c INNER JOIN PRONTUARIO p ON p.idPaciente = c.idPaciente WHERE c.idConsulta = v_base_con + 9;

    INSERT INTO ATENDIMENTO (dataHoraAtendimento, queixaPrincipal, diagnostico, condutaMedica, idConsulta, idProntuario)
    SELECT '2026-12-07 15:10:00', 'Check-up clinico para atividade esportiva', 'Paciente apto clinicamente', 'Solicitar exames laboratoriais de rotina', c.idConsulta, p.idProntuario
    FROM CONSULTA c INNER JOIN PRONTUARIO p ON p.idPaciente = c.idPaciente WHERE c.idConsulta = v_base_con + 10;

    SET i = 1;
    WHILE i <= 90 DO
        SELECT p.idProntuario
        INTO v_prontuario
        FROM PRONTUARIO p
        INNER JOIN CONSULTA c ON c.idPaciente = p.idPaciente
        WHERE c.idConsulta = v_base_con + 10 + i;

        INSERT INTO ATENDIMENTO (dataHoraAtendimento, queixaPrincipal, diagnostico, condutaMedica, idConsulta, idProntuario)
        VALUES (
            DATE_ADD('2027-01-04 09:15:00', INTERVAL i WEEK),
            CONCAT('Queixa principal ', v_base_atend + 10 + i),
            CONCAT('Diagnostico ', v_base_atend + 10 + i),
            CONCAT('Conduta medica ', v_base_atend + 10 + i),
            v_base_con + 10 + i,
            v_prontuario
        );
        SET i = i + 1;
    END WHILE;

    SELECT COALESCE(MAX(idPrescricao), 0) INTO v_base_presc FROM PRESCRICAO;

    INSERT INTO PRESCRICAO (dataPrescricao, observacaoPrescricao, idAtendimento) VALUES
        ('2026-12-07', 'Uso continuo pela manha; aferir pressao arterial 2x na semana.', v_base_atend + 1),
        ('2026-12-07', 'Completar os 7 dias de tratamento mesmo apos melhora da febre.', v_base_atend + 2),
        ('2026-12-07', 'Tomar apos as refeicoes; aplicar compressa fria local.', v_base_atend + 3),
        ('2026-12-07', 'Aplicar camada fina na area afetada 2 vezes ao dia.', v_base_atend + 4),
        ('2026-12-07', 'Uso diario preventivo conforme orientacao ginecologica.', v_base_atend + 5),
        ('2026-12-07', 'Utilizar apenas em caso de dor; nao exceder 3 doses ao dia.', v_base_atend + 6),
        ('2026-12-07', 'Pingar 1 gota em cada olho durante o periodo de trabalho.', v_base_atend + 7),
        ('2026-12-07', 'Tomar em jejum 30 minutos antes do cafe da manha.', v_base_atend + 8),
        ('2026-12-07', 'Uso noturno por 10 dias associado a lavagem nasal.', v_base_atend + 9),
        ('2026-12-07', 'Suplementacao leve e hidratacao oral regular.', v_base_atend + 10);

    SET i = 1;
    WHILE i <= 90 DO
        INSERT INTO PRESCRICAO (dataPrescricao, observacaoPrescricao, idAtendimento)
        VALUES (
            DATE_ADD('2027-01-04', INTERVAL i WEEK),
            CONCAT('Observacao prescricao ', v_base_presc + 10 + i),
            v_base_atend + 10 + i
        );
        SET i = i + 1;
    END WHILE;

    INSERT INTO ITEM_PRESCRICAO (nomeMedicamento, dosagem, frequencia, duracaoTratamento, quantidade, idPrescricao) VALUES
        ('Losartana Potassica', '50 mg', '1 comprimido a cada 24 horas', 'Uso continuo', '30 comprimidos', v_base_presc + 1),
        ('Amoxicilina', '500 mg', '1 capsula a cada 8 horas', '7 dias', '21 capsulas', v_base_presc + 2),
        ('Ibuprofeno', '600 mg', '1 comprimido a cada 12 horas', '5 dias', '10 comprimidos', v_base_presc + 3),
        ('Cetoconazol Creme 2%', '20 mg/g', 'Aplicar 2 vezes ao dia', '14 dias', '1 bisnaga 30g', v_base_presc + 4),
        ('Acido Folico', '5 mg', '1 comprimido ao dia', '30 dias', '30 comprimidos', v_base_presc + 5),
        ('Dipirona Monoidratada', '500 mg', '1 comprimido a cada 6 horas se dor', '3 dias', '12 comprimidos', v_base_presc + 6),
        ('Carmelose Sodica Colirio', '5 mg/mL', '1 gota a cada 6 horas', '30 dias', '1 frasco 15mL', v_base_presc + 7),
        ('Levotiroxina Sodica', '50 mcg', '1 comprimido ao dia em jejum', 'Uso continuo', '30 comprimidos', v_base_presc + 8),
        ('Loratadina', '10 mg', '1 comprimido a noite', '10 dias', '10 comprimidos', v_base_presc + 9),
        ('Vitamina D3 (Colecalciferol)', '2.000 UI', '1 capsula ao dia apos almoco', '30 dias', '30 capsulas', v_base_presc + 10);

    SET i = 1;
    WHILE i <= 90 DO
        INSERT INTO ITEM_PRESCRICAO (nomeMedicamento, dosagem, frequencia, duracaoTratamento, quantidade, idPrescricao)
        VALUES (
            CONCAT('Medicamento ', v_base_presc + 10 + i),
            '500 mg',
            '8 em 8 horas',
            '7 dias',
            '21 comprimidos',
            v_base_presc + 10 + i
        );
        SET i = i + 1;
    END WHILE;

    INSERT INTO EXAME (nomeExame, dataSolicitacao, dataRealizacao, resultadoExame, statusExame, idAtendimento) VALUES
        ('Eletrocardiograma de Repouso', '2026-12-07', '2026-12-07', 'Ritmo sinusal regular, sem alteracoes isquemicas agudas.', 'Realizado', v_base_atend + 1),
        ('Hemograma Completo', '2026-12-07', '2026-12-08', 'Discreta leucocitose compativel com quadro infeccioso.', 'Realizado', v_base_atend + 2),
        ('Radiografia de Joelho Direito', '2026-12-07', '2026-12-08', 'Espacos articulares preservados, ausencia de fraturas.', 'Realizado', v_base_atend + 3),
        ('Dermatoscopia Digital', '2026-12-07', '2026-12-07', 'Lesao descamativa superficial sem sinais de malignidade.', 'Realizado', v_base_atend + 4),
        ('Ultrassonografia Pelvica', '2026-12-07', NULL, NULL, 'Solicitado', v_base_atend + 5),
        ('Ressonancia Magnetica de Cranio', '2026-12-07', NULL, NULL, 'Agendado', v_base_atend + 6),
        ('Mapeamento de Retina', '2026-12-07', '2026-12-07', 'Retina aplicada, macula e nervo optico preservados.', 'Realizado', v_base_atend + 7),
        ('Dosagem de TSH e T4 Livre', '2026-12-07', NULL, NULL, 'Solicitado', v_base_atend + 8),
        ('Videonasofibroscopia', '2026-12-07', '2026-12-09', 'Hipertrofia leve de cornetos inferiores.', 'Realizado', v_base_atend + 9),
        ('Glicemia em Jejum e Perfil Lipidico', '2026-12-07', '2026-12-08', 'Valores dentro da faixa de referencia.', 'Realizado', v_base_atend + 10);

    SET i = 1;
    WHILE i <= 90 DO
        INSERT INTO EXAME (nomeExame, dataSolicitacao, dataRealizacao, resultadoExame, statusExame, idAtendimento)
        VALUES (
            CONCAT('Exame ', v_base_atend + 10 + i),
            DATE_ADD('2027-01-04', INTERVAL i WEEK),
            DATE_ADD('2027-01-05', INTERVAL i WEEK),
            CONCAT('Resultado ', v_base_atend + 10 + i),
            'Realizado',
            v_base_atend + 10 + i
        );
        SET i = i + 1;
    END WHILE;

    INSERT INTO PAGAMENTO (dataPagamento, valorPagamento, formaPagamento, statusPagamento, idConsulta) VALUES
        ('2026-12-07 08:30:00', 220.00, 'Convenio', 'Pago', v_base_con + 1),
        ('2026-12-07 09:00:00', 180.00, 'Pix', 'Pago', v_base_con + 2),
        ('2026-12-07 09:30:00', 200.00, 'Cartao', 'Pago', v_base_con + 3),
        ('2026-12-07 10:00:00', 190.00, 'Convenio', 'Pago', v_base_con + 4),
        ('2026-12-07 10:30:00', 210.00, 'Pix', 'Pago', v_base_con + 5),
        (NULL, 250.00, 'Cartao', 'Pendente', v_base_con + 6),
        (NULL, 180.00, 'Convenio', 'Pendente', v_base_con + 7),
        (NULL, 200.00, 'Transferencia', 'Pendente', v_base_con + 8),
        (NULL, 170.00, 'Dinheiro', 'Pendente', v_base_con + 9),
        (NULL, 150.00, 'Pix', 'Pendente', v_base_con + 10);

    SET i = 1;
    WHILE i <= 90 DO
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
            v_base_con + 10 + i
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