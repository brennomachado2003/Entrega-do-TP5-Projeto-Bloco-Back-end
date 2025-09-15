package org.example;


import io.javalin.Javalin;
import org.example.controller.ProdutosControler;

import static io.javalin.apibuilder.ApiBuilder.*;

public class Main {
    public static void main(String[] args) {
        var app = Javalin.create(config -> {
                config.router.mount(routes -> {}).apiBuilder(() -> {
                    path("produtos", () -> {
                        path("", () -> {
                            get(ProdutosControler::getAll);
                            post(ProdutosControler::create);
                        });
                        path("{id}", () -> {
                            get(ProdutosControler::get);
                            put(ProdutosControler::update);
                            patch(ProdutosControler::update);
                            delete(ProdutosControler::delete);
                        });
                        });
                    });
                })
                .get("/status", ctx -> ctx.result("API OK"))
                .start(8080);
    }
}