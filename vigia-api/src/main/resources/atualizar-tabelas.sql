-- Bancos criados antes da versao 0.4.0 nao separavam os projetos.
-- Roda sempre que a API sobe e nao faz nada quando as tabelas ja estao em dia.
ALTER TABLE IF EXISTS eventos ADD COLUMN IF NOT EXISTS projeto varchar(100) NOT NULL DEFAULT 'sem-nome';
ALTER TABLE IF EXISTS comportamentos ADD COLUMN IF NOT EXISTS projeto varchar(100) NOT NULL DEFAULT 'sem-nome';
ALTER TABLE IF EXISTS comportamentos DROP CONSTRAINT IF EXISTS uk1i8uprc76xcovk8jqtwdu6ta6;
