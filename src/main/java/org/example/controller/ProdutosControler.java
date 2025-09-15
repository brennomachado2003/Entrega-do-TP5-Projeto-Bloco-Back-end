package org.example.controller;

import io.javalin.http.Context;
import org.example.model.ProdutoModel;

import java.util.List;

public class ProdutosControler{

    public static void getAll(Context ctx) {
        ProdutoModel produto = new ProdutoModel();
        List<ProdutoModel> lista = produto.listAll();
        ctx.json(lista);
    }

    public static void get(Context ctx) {
        long id = Long.parseLong(ctx.pathParam("id"));
        ProdutoModel produto = new ProdutoModel().findId(id);
        if (produto == null) {
            ctx.status(404).json("Produto não encontrado");
        } else {
            ctx.json(produto);
        }
    }

    public static void create(Context ctx) {
        ProdutoModel produto = ctx.bodyAsClass(ProdutoModel.class);
        produto.save();
        ctx.status(201).json(produto);
    }

    public static void update(Context ctx) {
        long id = Long.parseLong(ctx.pathParam("id"));
        ProdutoModel produto = ctx.bodyAsClass(ProdutoModel.class);
        boolean atualizado = produto.update(id, produto);

        if (atualizado) {
            ctx.json(produto);
        } else {
            ctx.status(404).json("Produto não encontrado");
        }
    }

    public static void delete(Context ctx) {
        long id = Long.parseLong(ctx.pathParam("id"));
        ProdutoModel produto = new ProdutoModel();
        boolean deletado = produto.delete(id);

        if (deletado) {
            ctx.status(204);
        } else {
            ctx.status(404).json("Produto não encontrado");
        }
    }

}
