-- Telas
INSERT INTO tab_tela (id, modulo_id, des_tela) VALUES
    ('00000000-0000-0000-0000-000000000037', '00000000-0000-0000-0000-000000000023', 'Marcas')
ON CONFLICT DO NOTHING;

-- Permissões padrão (CRUD por tela)
INSERT INTO tab_permissao (tela_id, des_permissao) VALUES
    ('00000000-0000-0000-0000-000000000037', 'cadastros.produtos.marcas.visualizar'),
    ('00000000-0000-0000-0000-000000000037', 'cadastros.produtos.marcas.criar'),
    ('00000000-0000-0000-0000-000000000037', 'cadastros.produtos.marcas.editar'),
    ('00000000-0000-0000-0000-000000000037', 'cadastros.produtos.marcas.excluir')
ON CONFLICT DO NOTHING;