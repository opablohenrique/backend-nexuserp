package com.nexus.erp.modules.cliente.cidade;

import com.nexus.erp.modules.cliente.dto.CidadeDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/cidades")
public class CidadeController {


    private final CidadeService cidadeService;

    public CidadeController(CidadeService cidadeService){
        this.cidadeService = cidadeService;
    }

    @GetMapping
    public ResponseEntity<List<CidadeDTO>> listar(@RequestParam(required = false) String busca){
        return ResponseEntity.ok(cidadeService.listar(busca));
    }

    @GetMapping("/buscar")
    public ResponseEntity<CidadeDTO> buscar(
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) String uf) {

        CidadeDTO cidade = cidadeService.buscar(nome, uf);

        if (cidade == null) {
            return ResponseEntity.notFound().build(); // 404
        }

        return ResponseEntity.ok(cidade); // 200
    }

}
