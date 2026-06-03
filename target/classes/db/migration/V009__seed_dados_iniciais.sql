-- =====================================================
-- DADOS INICIAIS — tenant e usuário admin para dev
-- Senha: nexus123 (BCrypt hash)
-- =====================================================

INSERT INTO tab_tenant (id, des_nome, des_slug, des_cnpj, des_email, tip_plano, ind_ativo)
VALUES (
    '00000000-0000-0000-0000-000000000001',
    'Nexus Sistemas Demo',
    'nexus-demo',
    '00.000.000/0001-00',
    'contato@nexussistemas.com.br',
    'ENTERPRISE',
    true
) ON CONFLICT DO NOTHING;

INSERT INTO tab_usuario (id, des_nome, des_email, des_senha_hash, ind_ativo)
VALUES (
    '00000000-0000-0000-0000-000000000002',
    'Administrador',
    'admin@nexuserp.com.br',
    '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBP8L.0DwsHTy6', -- nexus123
    true
) ON CONFLICT DO NOTHING;

INSERT INTO tab_tenant_usuario (tenant_id, usuario_id, ind_ativo)
VALUES (
    '00000000-0000-0000-0000-000000000001',
    '00000000-0000-0000-0000-000000000002',
    true
) ON CONFLICT DO NOTHING;

-- Sistema base
INSERT INTO tab_sistema (id, des_sistema)
VALUES ('00000000-0000-0000-0000-000000000010', 'NexusERP')
ON CONFLICT DO NOTHING;

-- Módulos
INSERT INTO tab_modulo (id, sistema_id, des_modulo) VALUES
    ('00000000-0000-0000-0000-000000000020', '00000000-0000-0000-0000-000000000010', 'Financeiro'),
    ('00000000-0000-0000-0000-000000000021', '00000000-0000-0000-0000-000000000010', 'Estoque'),
    ('00000000-0000-0000-0000-000000000022', '00000000-0000-0000-0000-000000000010', 'Vendas'),
    ('00000000-0000-0000-0000-000000000023', '00000000-0000-0000-0000-000000000010', 'Cadastros'),
    ('00000000-0000-0000-0000-000000000024', '00000000-0000-0000-0000-000000000010', 'Configurações')
ON CONFLICT DO NOTHING;

-- Telas
INSERT INTO tab_tela (id, modulo_id, des_tela) VALUES
    ('00000000-0000-0000-0000-000000000030', '00000000-0000-0000-0000-000000000020', 'Lançamentos'),
    ('00000000-0000-0000-0000-000000000031', '00000000-0000-0000-0000-000000000021', 'Movimentações'),
    ('00000000-0000-0000-0000-000000000032', '00000000-0000-0000-0000-000000000022', 'Pedidos de Venda'),
    ('00000000-0000-0000-0000-000000000033', '00000000-0000-0000-0000-000000000023', 'Clientes'),
    ('00000000-0000-0000-0000-000000000034', '00000000-0000-0000-0000-000000000023', 'Fornecedores'),
    ('00000000-0000-0000-0000-000000000035', '00000000-0000-0000-0000-000000000023', 'Produtos'),
    ('00000000-0000-0000-0000-000000000036', '00000000-0000-0000-0000-000000000024', 'Usuários')
ON CONFLICT DO NOTHING;

-- Permissões padrão (CRUD por tela)
INSERT INTO tab_permissao (tela_id, des_permissao) VALUES
    ('00000000-0000-0000-0000-000000000030', 'financeiro.lancamentos.visualizar'),
    ('00000000-0000-0000-0000-000000000030', 'financeiro.lancamentos.criar'),
    ('00000000-0000-0000-0000-000000000030', 'financeiro.lancamentos.editar'),
    ('00000000-0000-0000-0000-000000000030', 'financeiro.lancamentos.excluir'),
    ('00000000-0000-0000-0000-000000000031', 'estoque.movimentacoes.visualizar'),
    ('00000000-0000-0000-0000-000000000031', 'estoque.movimentacoes.criar'),
    ('00000000-0000-0000-0000-000000000032', 'vendas.pedidos.visualizar'),
    ('00000000-0000-0000-0000-000000000032', 'vendas.pedidos.criar'),
    ('00000000-0000-0000-0000-000000000032', 'vendas.pedidos.editar'),
    ('00000000-0000-0000-0000-000000000032', 'vendas.pedidos.excluir'),
    ('00000000-0000-0000-0000-000000000033', 'cadastros.clientes.visualizar'),
    ('00000000-0000-0000-0000-000000000033', 'cadastros.clientes.criar'),
    ('00000000-0000-0000-0000-000000000033', 'cadastros.clientes.editar'),
    ('00000000-0000-0000-0000-000000000033', 'cadastros.clientes.excluir'),
    ('00000000-0000-0000-0000-000000000034', 'cadastros.fornecedores.visualizar'),
    ('00000000-0000-0000-0000-000000000034', 'cadastros.fornecedores.criar'),
    ('00000000-0000-0000-0000-000000000034', 'cadastros.fornecedores.editar'),
    ('00000000-0000-0000-0000-000000000034', 'cadastros.fornecedores.excluir'),
    ('00000000-0000-0000-0000-000000000035', 'cadastros.produtos.visualizar'),
    ('00000000-0000-0000-0000-000000000035', 'cadastros.produtos.criar'),
    ('00000000-0000-0000-0000-000000000035', 'cadastros.produtos.editar'),
    ('00000000-0000-0000-0000-000000000035', 'cadastros.produtos.excluir'),
    ('00000000-0000-0000-0000-000000000036', 'configuracoes.usuarios.visualizar'),
    ('00000000-0000-0000-0000-000000000036', 'configuracoes.usuarios.criar'),
    ('00000000-0000-0000-0000-000000000036', 'configuracoes.usuarios.editar'),
    ('00000000-0000-0000-0000-000000000036', 'configuracoes.usuarios.excluir')
ON CONFLICT DO NOTHING;

-- Admin recebe todas as permissões
INSERT INTO tab_usuario_permissao (permissao_id, usuario_id)
SELECT p.id, '00000000-0000-0000-0000-000000000002'
FROM tab_permissao p
ON CONFLICT DO NOTHING;
