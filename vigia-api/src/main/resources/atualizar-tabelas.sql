-- Bancos criados antes da versao 0.4.0 nao separavam os projetos.
-- Roda sempre que a API sobe e nao faz nada quando as tabelas ja estao em dia.
ALTER TABLE IF EXISTS eventos ADD COLUMN IF NOT EXISTS projeto varchar(100) NOT NULL DEFAULT 'sem-nome';
ALTER TABLE IF EXISTS comportamentos ADD COLUMN IF NOT EXISTS projeto varchar(100) NOT NULL DEFAULT 'sem-nome';
ALTER TABLE IF EXISTS comportamentos DROP CONSTRAINT IF EXISTS uk1i8uprc76xcovk8jqtwdu6ta6;

-- Ate a versao 0.4.0, o codigo do proprio projeto aparecia como "classes". O que foi aprovado continua aprovado.
ALTER TABLE IF EXISTS comportamentos ADD COLUMN IF NOT EXISTS chamado_por varchar(1000);
DO '
BEGIN
    IF to_regclass(''comportamentos'') IS NOT NULL THEN
        -- Quem trocou o agente antes da API tem os dois nomes: vira um registro so
        UPDATE comportamentos novo SET vezes = novo.vezes + antigo.vezes,
                situacao = CASE WHEN antigo.situacao = ''NORMAL'' THEN antigo.situacao ELSE novo.situacao END
            FROM comportamentos antigo
            WHERE antigo.biblioteca = ''classes'' AND novo.biblioteca = ''Código do projeto''
                AND (novo.projeto, novo.versao, novo.acao, novo.destino) = (antigo.projeto, antigo.versao, antigo.acao, antigo.destino);
        DELETE FROM comportamentos antigo USING comportamentos novo
            WHERE antigo.biblioteca = ''classes'' AND novo.biblioteca = ''Código do projeto''
                AND (novo.projeto, novo.versao, novo.acao, novo.destino) = (antigo.projeto, antigo.versao, antigo.acao, antigo.destino);
        UPDATE comportamentos SET biblioteca = ''Código do projeto'' WHERE biblioteca = ''classes'';
        UPDATE comportamentos SET chamado_por = regexp_replace(chamado_por, ''(^|, )classes(?=,|$)'', ''\1Código do projeto'', ''g'')
            WHERE chamado_por LIKE ''%classes%'';
    END IF;
END';
