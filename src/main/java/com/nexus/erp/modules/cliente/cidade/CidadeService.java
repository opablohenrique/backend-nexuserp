package com.nexus.erp.modules.cliente.cidade;

import com.nexus.erp.modules.cliente.dto.CidadeDTO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CidadeService {

    private final CidadeDAO cidadeDAO;

    public CidadeService(CidadeDAO cidadeDAO){
        this.cidadeDAO = cidadeDAO;
    }

    public List<CidadeDTO> listar(String busca){
        return cidadeDAO.listar(busca);
    }

    public CidadeDTO buscar(String nome, String uf){
        return cidadeDAO.buscarCidade(nome, uf);
    }
}
