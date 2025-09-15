package org.example.model;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Setter
@Getter
public class PedidoModal extends Modal<PedidoModal> {
    private LocalDateTime dataDaCompra;
    private int status;
    EnderecoModal endereco;
    ClienteModal cliente;

    public PedidoModal() {
        super("pedido.csv");
        this.dataDaCompra = LocalDateTime.now();
    }
}
