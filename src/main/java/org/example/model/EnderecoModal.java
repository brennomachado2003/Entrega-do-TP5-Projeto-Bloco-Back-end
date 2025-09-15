package org.example.model;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class EnderecoModal extends Modal<EnderecoModal> {
    private int numero;
    private String bairro;
    private String cidade;
    private String estado;
    private String cep;
    public EnderecoModal() {
        super("endereco.csv");
    }
}
