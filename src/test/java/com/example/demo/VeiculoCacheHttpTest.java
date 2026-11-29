package com.example.demo;

import static org.junit.jupiter.api.Assertions.assertEquals;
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

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/** Cache HTTP (ETag / If-None-Match) em GET /veiculos e GET /veiculos/{id}. */
@SpringBootTest
@AutoConfigureMockMvc
class VeiculoCacheHttpTest {

    @Autowired
    private MockMvc mvc;

    private final ObjectMapper json = new ObjectMapper();

    private static String corpo(String placa, String modelo) {
        return """
                {"placa":"%s","modelo":"%s","anoFabricacao":2022,"capacidadeKg":5000.0}
                """.formatted(placa, modelo);
    }

    private long criarVeiculo(String placa, String modelo) throws Exception {
        MvcResult r = mvc.perform(post("/veiculos").contentType(MediaType.APPLICATION_JSON)
                .content(corpo(placa, modelo))).andExpect(status().isCreated()).andReturn();
        JsonNode no = json.readTree(r.getResponse().getContentAsString());
        return no.get("id").asLong();
    }

    private String etag(String url) throws Exception {
        MvcResult r = mvc.perform(get(url)).andExpect(status().isOk()).andReturn();
        String etag = r.getResponse().getHeader(HttpHeaders.ETAG);
        assertNotNull(etag, "GET " + url + " deve retornar ETag");
        return etag;
    }

    @Test
    void getPorIdRetornaEtagECacheControl() throws Exception {
        long id = criarVeiculo("TST1A11", "Modelo A");

        mvc.perform(get("/veiculos/" + id))
                .andExpect(status().isOk())
                .andExpect(header().exists(HttpHeaders.ETAG))
                .andExpect(header().string(HttpHeaders.CACHE_CONTROL, "no-cache"));
    }

    @Test
    void getListaRetornaEtagECacheControl() throws Exception {
        criarVeiculo("TST1B22", "Modelo B");

        mvc.perform(get("/veiculos"))
                .andExpect(status().isOk())
                .andExpect(header().exists(HttpHeaders.ETAG))
                .andExpect(header().string(HttpHeaders.CACHE_CONTROL, "no-cache"));
    }

    @Test
    void ifNoneMatchIgualRetorna304SemCorpo() throws Exception {
        long id = criarVeiculo("TST1C33", "Modelo C");
        String etag = etag("/veiculos/" + id);

        mvc.perform(get("/veiculos/" + id).header(HttpHeaders.IF_NONE_MATCH, etag))
                .andExpect(status().isNotModified())
                .andExpect(content().string(""));

        // o mesmo vale para a lista
        String etagLista = etag("/veiculos");
        mvc.perform(get("/veiculos").header(HttpHeaders.IF_NONE_MATCH, etagLista))
                .andExpect(status().isNotModified())
                .andExpect(content().string(""));
    }

    @Test
    void ifNoneMatchDiferenteRetorna200ComCorpo() throws Exception {
        long id = criarVeiculo("TST1D44", "Modelo D");

        mvc.perform(get("/veiculos/" + id).header(HttpHeaders.IF_NONE_MATCH, "\"etag-antigo\""))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    void atualizarVeiculoMudaOEtag() throws Exception {
        long id = criarVeiculo("TST1E55", "Modelo E");
        String antes = etag("/veiculos/" + id);

        mvc.perform(put("/veiculos/" + id).contentType(MediaType.APPLICATION_JSON)
                .content(corpo("TST1E55", "Modelo E Atualizado"))).andExpect(status().isOk());

        String depois = etag("/veiculos/" + id);
        assertNotEquals(antes, depois);

        // o ETag antigo já não vale: nova leitura devolve 200, não 304
        mvc.perform(get("/veiculos/" + id).header(HttpHeaders.IF_NONE_MATCH, antes))
                .andExpect(status().isOk());
    }

    @Test
    void criarVeiculoMudaOEtagDaLista() throws Exception {
        String antes = etag("/veiculos?size=100");

        criarVeiculo("TST1F66", "Modelo F");

        assertNotEquals(antes, etag("/veiculos?size=100"));
    }

    @Test
    void excluirVeiculoMudaOEtagDaLista() throws Exception {
        long id = criarVeiculo("TST1G77", "Modelo G");
        String antes = etag("/veiculos?size=100");

        mvc.perform(delete("/veiculos/" + id)).andExpect(status().isNoContent());

        assertNotEquals(antes, etag("/veiculos?size=100"));
        mvc.perform(get("/veiculos/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void escritasNaoRecebemEtag() throws Exception {
        MvcResult r = mvc.perform(post("/veiculos").contentType(MediaType.APPLICATION_JSON)
                .content(corpo("TST1H88", "Modelo H"))).andExpect(status().isCreated()).andReturn();
        assertEquals(null, r.getResponse().getHeader(HttpHeaders.ETAG));
    }
}
