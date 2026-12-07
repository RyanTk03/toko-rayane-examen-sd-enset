package tech.tokorayane.beneficiary;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tech.tokorayane.beneficiarymanagementservice.BeneficiaryManagementServiceApplication;
import tech.tokorayane.beneficiarymanagementservice.common.dto.BeneficiaryRequest;
import tech.tokorayane.beneficiarymanagementservice.common.enums.PersonType;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@SpringBootTest(classes = BeneficiaryManagementServiceApplication.class)
class BeneficiaryManagementServiceApplicationTests {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldCreateReadUpdateAndDeleteBeneficiary() throws Exception {
        BeneficiaryRequest createRequest = new BeneficiaryRequest(
                "Alex Example", "alex-" + UUID.randomUUID() + "@example.com", PersonType.INDIVIDUAL);
        MvcResult createResult = mockMvc.perform(post("/api/beneficiaries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andReturn();
        String id = objectMapper.readTree(createResult.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(get("/api/beneficiaries/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value(createRequest.name()));
        mockMvc.perform(get("/api/beneficiaries"))
                .andExpect(status().isOk());

        BeneficiaryRequest updateRequest = new BeneficiaryRequest(
                "Alex Updated", createRequest.email(), PersonType.BUSINESS);
        mockMvc.perform(put("/api/beneficiaries/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value(updateRequest.name()))
                .andExpect(jsonPath("$.personType").value(PersonType.BUSINESS.name()));

        mockMvc.perform(delete("/api/beneficiaries/{id}", id))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/beneficiaries/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectInvalidBeneficiaryRequest() throws Exception {
        BeneficiaryRequest invalidRequest = new BeneficiaryRequest(" ", "not-an-email", null);

        mockMvc.perform(post("/api/beneficiaries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnNotFoundForUnknownBeneficiary() throws Exception {
        String id = UUID.randomUUID().toString();

        mockMvc.perform(get("/api/beneficiaries/{id}", id))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/beneficiaries/{id}", id))
                .andExpect(status().isNotFound());
    }

}
