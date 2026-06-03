package com.nexus.erp.modules.fornecedor;

import com.nexus.erp.modules.fornecedor.dto.FornecedorDTO;
import com.nexus.erp.modules.fornecedor.dto.FornecedorRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/fornecedores")
public class FornecedorController {

    private final FornecedorService fornecedorService;

    public FornecedorController(FornecedorService fornecedorService) {
        this.fornecedorService = fornecedorService;
    }

    @PreAuthorize("hasAuthority('ROLE_cadastros.fornecedores.visualizar')")
    @GetMapping
    @Transactional(readOnly = true)
    public ResponseEntity<List<FornecedorDTO>> listar(
            @RequestParam(required = false) String busca,
            @RequestParam(required = false) Boolean ativo) {
        return ResponseEntity.ok(fornecedorService.listar(busca, ativo));
    }

    @PreAuthorize("hasAuthority('ROLE_cadastros.fornecedores.visualizar')")
    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public ResponseEntity<FornecedorDTO> buscar(@PathVariable UUID id) {
        return ResponseEntity.ok(fornecedorService.buscarPorId(id));
    }

    @PreAuthorize("hasAuthority('ROLE_cadastros.fornecedores.criar')")
    @PostMapping
    public ResponseEntity<FornecedorDTO> criar(@Valid @RequestBody FornecedorRequest request) {
        FornecedorDTO criado = fornecedorService.criar(request);
        var uri = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(criado.id()).toUri();
        return ResponseEntity.created(uri).body(criado);
    }

    @PreAuthorize("hasAuthority('ROLE_cadastros.fornecedores.editar')")
    @PutMapping("/{id}")
    public ResponseEntity<FornecedorDTO> atualizar(@PathVariable UUID id,
                                                @Valid @RequestBody FornecedorRequest request) {
        return ResponseEntity.ok(fornecedorService.atualizar(id, request));
    }

    @PreAuthorize("hasAuthority('ROLE_cadastros.fornecedores.excluir')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable UUID id) {
        fornecedorService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
