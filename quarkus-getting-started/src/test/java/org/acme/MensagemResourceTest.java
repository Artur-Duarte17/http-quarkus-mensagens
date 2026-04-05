package org.acme;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

@QuarkusTest
class MensagemResourceTest {

    @Inject
    MensagemStore store;

    @BeforeEach
    void limparDados() {
        store.limpar();
    }

    @Test
    void deveRetornarListaVaziaQuandoNaoExistiremMensagens() {
        given()
                .when().get("/mensagens")
                .then()
                .statusCode(200)
                .body("$", hasSize(0));
    }

    @Test
    void deveCriarBuscarEListarMensagem() {
        given()
                .contentType(ContentType.JSON)
                .body("""
                        {
                          "remetente": "Processo A",
                          "conteudo": "Mensagem enviada via HTTP"
                        }
                        """)
                .when().post("/mensagens")
                .then()
                .statusCode(201)
                .body("id", is(1))
                .body("remetente", is("Processo A"))
                .body("conteudo", is("Mensagem enviada via HTTP"))
                .body("timestamp", notNullValue());

        given()
                .when().get("/mensagens/1")
                .then()
                .statusCode(200)
                .body("id", is(1))
                .body("remetente", is("Processo A"));

        given()
                .when().get("/mensagens")
                .then()
                .statusCode(200)
                .body("$", hasSize(1));
    }

    @Test
    void deveRemoverMensagemExistente() {
        given()
                .contentType(ContentType.JSON)
                .body("""
                        {
                          "remetente": "Processo B",
                          "conteudo": "Mensagem para remocao"
                        }
                        """)
                .when().post("/mensagens")
                .then()
                .statusCode(201);

        given()
                .when().delete("/mensagens/1")
                .then()
                .statusCode(200)
                .body("id", is(1));
    }

    @Test
    void deveRetornar404QuandoIdNaoExistir() {
        given()
                .when().get("/mensagens/99")
                .then()
                .statusCode(404);

        given()
                .when().delete("/mensagens/99")
                .then()
                .statusCode(404);
    }
}
