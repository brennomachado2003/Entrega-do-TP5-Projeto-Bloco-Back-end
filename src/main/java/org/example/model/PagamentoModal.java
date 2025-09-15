package org.example.model;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class PagamentoModal extends Modal<PagamentoModal> {
    public String metodoPagamento;
    public int statusPagamento;

    public PagamentoModal() {
        super("pagamento.csv");
    }
}
