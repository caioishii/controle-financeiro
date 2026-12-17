package br.com.caioishii.financeiro;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Teste de integração: sobe a aplicação inteira e usa o PostgreSQL de verdade.
// O @Transactional desfaz tudo no fim, então o banco fica como estava.
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class FluxoCompletoTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private JsonNode enviar(String caminho, String token, String json) throws Exception {
        var requisicao = post(caminho).contentType(MediaType.APPLICATION_JSON).content(json);
        if (token != null) {
            requisicao.header("Authorization", "Bearer " + token);
        }
        String resposta = mockMvc.perform(requisicao).andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(resposta);
    }

    @Test
    void cadastroLoginLancamentosEResumo() throws Exception {
        enviar("/api/auth/registrar", null,
                "{\"nome\":\"Teste\",\"email\":\"fluxo@teste.com\",\"senha\":\"123456\"}");
        String token = enviar("/api/auth/login", null,
                "{\"email\":\"fluxo@teste.com\",\"senha\":\"123456\"}").get("token").asText();

        long mercado = enviar("/api/categorias", token, "{\"nome\":\"Mercado\"}").get("id").asLong();
        long salario = enviar("/api/categorias", token, "{\"nome\":\"Salário\"}").get("id").asLong();

        enviar("/api/lancamentos", token, "{\"valor\":2500,\"tipo\":\"RECEITA\",\"data\":\"2026-12-05\","
                + "\"categoriaId\":" + salario + "}");
        enviar("/api/lancamentos", token, "{\"valor\":320.40,\"tipo\":\"DESPESA\",\"data\":\"2026-12-08\","
                + "\"categoriaId\":" + mercado + "}");
        // Lançamento de outro mês não entra no resumo de dezembro
        enviar("/api/lancamentos", token, "{\"valor\":99,\"tipo\":\"DESPESA\",\"data\":\"2026-11-30\","
                + "\"categoriaId\":" + mercado + "}");

        mockMvc.perform(get("/api/resumo?mes=2026-12").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.receitas").value(2500.00))
                .andExpect(jsonPath("$.despesas").value(320.40))
                .andExpect(jsonPath("$.saldo").value(2179.60))
                .andExpect(jsonPath("$.despesasPorCategoria[0].categoria").value("Mercado"));
    }

    @Test
    void semTokenDa401() throws Exception {
        mockMvc.perform(get("/api/lancamentos")).andExpect(status().isUnauthorized());
    }
}
