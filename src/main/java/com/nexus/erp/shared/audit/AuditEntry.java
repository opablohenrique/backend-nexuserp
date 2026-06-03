package com.nexus.erp.shared.audit;

import java.util.Map;
import java.util.UUID;

/**
 * Representa um registro de auditoria.
 * Use o builder para construir — não construa diretamente.
 *
 * Exemplo de uso no service:
 *   auditService.registrar(AuditEntry.builder()
 *       .acao("cliente.atualizar")
 *       .entidade("cliente")
 *       .entidadeId(id)
 *       .antes(snapshotAntes)
 *       .depois(snapshotDepois)
 *       .build());
 */
public record AuditEntry(
        String acao,
        String entidade,
        UUID entidadeId,
        Map<String, Object> antes,
        Map<String, Object> depois
) {
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String acao;
        private String entidade;
        private UUID entidadeId;
        private Map<String, Object> antes;
        private Map<String, Object> depois;

        public Builder acao(String acao)                   { this.acao = acao; return this; }
        public Builder entidade(String entidade)           { this.entidade = entidade; return this; }
        public Builder entidadeId(UUID id)                 { this.entidadeId = id; return this; }
        public Builder antes(Map<String, Object> antes)    { this.antes = antes; return this; }
        public Builder depois(Map<String, Object> depois)  { this.depois = depois; return this; }

        public AuditEntry build() {
            return new AuditEntry(acao, entidade, entidadeId, antes, depois);
        }
    }
}
