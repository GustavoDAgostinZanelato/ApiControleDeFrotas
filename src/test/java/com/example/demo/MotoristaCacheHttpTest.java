package com.example.demo;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import tools.jackson.databind.ObjectMapper;

/** Cache HTTP (ETag / If-None-Match) em GET /motoristas e GET /motoristas/{id}. */
@SpringBootTest
@AutoConfigureMockMvc
class MotoristaCacheHttpTest {

    @Autowired
    private MockMvc mvc;

    private final ObjectMapper json = new ObjectMapper();

    private static String corpo(String nome, String cpf, String cnh) {
        return """
                {"nome":"%s","cpf":"%s","cnh":"%s","categoriaCnh":"E","validadeCnh":"2099-12-31"}
                """.formatted(nome, cpf, cnh);
    }

    private long criar(String nome, String cpf, String cnh) throws Exception {
        MvcResult r = mvc.perform(post("/motoristas").contentType(MediaType.APPLICATION_JSON)
                .content(corpo(nome, cpf, cnh))).andExpect(status().isCreated()).andReturn();
        return json.readTree(r.getResponse().getContentAsString()).get("id").asLong();
    }

    private String etag(String url) throws Exception {
        MvcResult r = mvc.perform(get(url)).andExpect(status().isOk()).andReturn();
        String etag = r.getResponse().getHeader(HttpHeaders.ETAG);
        assertNotNull(etag, "GET " + url + " deve retornar ETag");
        return etag;
    }

    @Test
    void getRetornaEtagECacheControl() throws Exception {
        long id = criar("Motorista Um", "77700000001", "77700000001");

        mvc.perform(get("/motoristas/" + id))
                .andExpect(status().isOk())
                .andExpect(header().exists(HttpHeaders.ETAG))
                .andExpect(header().string(HttpHeaders.CACHE_CONTROL, "no-cache"));
        mvc.perform(get("/motoristas"))
                .andExpect(status().isOk())
                .andExpect(header().exists(HttpHeaders.ETAG))
                .andExpect(header().string(HttpHeaders.CACHE_CONTROL, "no-cache"));
    }

    @Test
    void ifNoneMatchIgualRetorna304SemCorpo() throws Exception {
        long id = criar("Motorista Dois", "77700000002", "77700000002");
        String etag = etag("/motoristas/" + id);

        mvc.perform(get("/motoristas/" + id).header(HttpHeaders.IF_NONE_MATCH, etag))
                .andExpect(status().isNotModified())
                .andExpect(content().string(""));

        String etagLista = etag("/motoristas");
        mvc.perform(get("/motoristas").header(HttpHeaders.IF_NONE_MATCH, etagLista))
                .andExpect(status().isNotModified())
                .andExpect(content().string(""));
    }

    @Test
    void atualizarMotoristaMudaOEtag() throws Exception {
        long id = criar("Motorista Tres", "77700000003", "77700000003");
        String antes = etag("/motoristas/" + id);

        mvc.perform(put("/motoristas/" + id).contentType(MediaType.APPLICATION_JSON)
                .content(corpo("Motorista Tres Editado", "77700000003", "77700000003")))
                .andExpect(status().isOk());

        assertNotEquals(antes, etag("/motoristas/" + id));
        mvc.perform(get("/motoristas/" + id).header(HttpHeaders.IF_NONE_MATCH, antes))
                .andExpect(status().isOk());
    }

    @Test
    void criarEExcluirMotoristaMudamOEtagDaLista() throws Exception {
        String inicial = etag("/motoristas?size=100");

        long id = criar("Motorista Quatro", "77700000004", "77700000004");
        String aposCriar = etag("/motoristas?size=100");
        assertNotEquals(inicial, aposCriar);

        mvc.perform(delete("/motoristas/" + id)).andExpect(status().isNoContent());
        assertNotEquals(aposCriar, etag("/motoristas?size=100"));
    }
}
