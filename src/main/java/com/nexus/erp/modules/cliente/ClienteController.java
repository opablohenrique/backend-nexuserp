package com.nexus.erp.modules.cliente;

import com.nexus.erp.modules.cliente.dto.ClienteDTO;
import com.nexus.erp.modules.cliente.dto.ClienteRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/clientes")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @PreAuthorize("hasAuthority('ROLE_cadastros.clientes.visualizar')")
    @GetMapping
    @Transactional(readOnly = true)
    public ResponseEntity<List<ClienteDTO>> listar(
            @RequestParam(required = false) String busca,
            @RequestParam(required = false) Boolean ativo) {
        return ResponseEntity.ok(clienteService.listar(busca, ativo));
    }

    @PreAuthorize("hasAuthority('ROLE_cadastros.clientes.visualizar')")
    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public ResponseEntity<ClienteDTO> buscar(@PathVariable UUID id) {
        return ResponseEntity.ok(clienteService.buscarPorId(id));
    }

    @PreAuthorize("hasAuthority('ROLE_cadastros.clientes.criar')")
    @PostMapping
    public ResponseEntity<ClienteDTO> criar(@Valid @RequestBody ClienteRequest request) {
        ClienteDTO criado = clienteService.criar(request);
        var uri = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(criado.id()).toUri();
        return ResponseEntity.created(uri).body(criado);
    }

    @PreAuthorize("hasAuthority('ROLE_cadastros.clientes.editar')")
    @PutMapping("/{id}")
    public ResponseEntity<ClienteDTO> atualizar(@PathVariable UUID id,
                                                @Valid @RequestBody ClienteRequest request) {
        return ResponseEntity.ok(clienteService.atualizar(id, request));
    }

    @PreAuthorize("hasAuthority('ROLE_cadastros.clientes.excluir')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable UUID id) {
        clienteService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
