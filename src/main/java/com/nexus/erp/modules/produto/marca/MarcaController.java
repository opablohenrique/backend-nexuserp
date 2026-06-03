package com.nexus.erp.modules.produto.marca;

import com.nexus.erp.modules.produto.marca.dto.MarcaDTO;
import com.nexus.erp.modules.produto.marca.dto.MarcaRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/produtos/marcas")
public class MarcaController {

    private final MarcaService marcaService;

    public MarcaController(MarcaService fornecedorService) {
        this.marcaService = fornecedorService;
    }

    @PreAuthorize("hasAuthority('ROLE_cadastros.produtos.marcas.visualizar')")
    @GetMapping
    @Transactional(readOnly = true)
    public ResponseEntity<List<MarcaDTO>> listar(
            @RequestParam(required = false) String busca,
            @RequestParam(required = false) Boolean ativo) {
        return ResponseEntity.ok(marcaService.listar(busca, ativo));
    }

    @PreAuthorize("hasAuthority('ROLE_cadastros.produtos.marcas.visualizar')")
    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public ResponseEntity<MarcaDTO> buscar(@PathVariable UUID id) {
        return ResponseEntity.ok(marcaService.buscarPorId(id));
    }

    @PreAuthorize("hasAuthority('ROLE_cadastros.produtos.marcas.criar')")
    @PostMapping
    public ResponseEntity<MarcaDTO> criar(@Valid @RequestBody MarcaRequest request) {
        MarcaDTO criado = marcaService.criar(request);
        var uri = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(criado.id()).toUri();
        return ResponseEntity.created(uri).body(criado);
    }

    @PreAuthorize("hasAuthority('ROLE_cadastros.produtos.marcas.editar')")
    @PutMapping("/{id}")
    public ResponseEntity<MarcaDTO> atualizar(@PathVariable UUID id,
                                              @Valid @RequestBody MarcaRequest request) {
        return ResponseEntity.ok(marcaService.atualizar(id, request));
    }

    @PreAuthorize("hasAuthority('ROLE_cadastros.produtos.marcas.excluir')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable UUID id) {
        marcaService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
