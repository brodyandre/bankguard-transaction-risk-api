package br.com.bankguard;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class TransactionApiTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;

    @Test
    void createsAndFindsAnalysis() throws Exception {
        var response = mvc.perform(post("/api/v1/transactions/analyze")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"channel":"PIX","amount":2500.00,"activeAccount":true,"newDevice":true}
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.decision").value("REVIEW"))
                .andExpect(jsonPath("$.riskScore").value(70))
                .andExpect(jsonPath("$.reasons[0]").value("HIGH_TRANSACTION_AMOUNT"))
                .andReturn().getResponse().getContentAsString();
        var id = mapper.readTree(response).get("id").asText();
        mvc.perform(get("/api/v1/transactions/" + id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id));
        mvc.perform(get("/api/v1/transactions")).andExpect(status().isOk()).andExpect(jsonPath("$").isArray());
    }

    @Test
    void invalidAndMissingFieldsReturn400() throws Exception {
        mvc.perform(post("/api/v1/transactions/analyze").contentType(MediaType.APPLICATION_JSON)
                .content("{\"channel\":\"PIX\",\"amount\":0}")).andExpect(status().isBadRequest());
    }

    @Test
    void unknownAnalysisReturns404() throws Exception {
        mvc.perform(get("/api/v1/transactions/00000000-0000-0000-0000-000000000001")).andExpect(status().isNotFound());
    }

    @Test
    void openApiIsAvailable() throws Exception {
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/v1/transactions/analyze']").exists());
    }

    @Test
    void paginationIsValidated() throws Exception {
        mvc.perform(get("/api/v1/transactions?size=101")).andExpect(status().isBadRequest());
    }
}
