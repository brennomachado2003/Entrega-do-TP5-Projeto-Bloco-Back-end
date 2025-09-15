package org.example.model;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
public class ClienteModal extends Modal<ClienteModal> {
    private String nome;
    private String email;
    private String senha;
    private EnderecoModal endereco;


    public ClienteModal() {
        super("cliente.csv");
    }
}
