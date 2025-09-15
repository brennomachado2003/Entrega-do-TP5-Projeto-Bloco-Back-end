package org.example.model;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ProdutoModel extends  Modal<ProdutoModel> {
    private String nome;
    private double preco;
    public ProdutoModel() {
        super("produto.csv");
    }
}
