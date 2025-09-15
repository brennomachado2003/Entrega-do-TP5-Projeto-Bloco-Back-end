package org.example.model;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ItemProdutoModal extends Modal<ItemProdutoModal> {
    private double quantidade;
    private double precoTotal;
    private ProdutoModel produtoModel;
    private PedidoModal pedidoModal;

    public ItemProdutoModal() {
        super("ItemProduto.csv");
    }
}
