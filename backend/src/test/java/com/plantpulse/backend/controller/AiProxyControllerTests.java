package com.plantpulse.backend.controller;

import com.plantpulse.backend.repository.MaterialRepository;
import com.plantpulse.backend.repository.QualityRecordRepository;
import com.plantpulse.backend.repository.WorkforceRecordRepository;
import com.plantpulse.backend.repository.CustomerOrderRepository;
import com.plantpulse.backend.service.AiProxyService;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.http.HttpMethod.POST;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

class AiProxyControllerTests {
    @Test
    void forwardsAnalysisRequestBodyFromControllerToUpstream() throws Exception {
        String requestBody = "{\"machines\":[{\"machine_id\":\"M-101\",\"production_line\":\"LN-01\",\"status\":\"Operational\",\"temperature_c\":95,\"vibration_mm_s\":18,\"downtime_hours\":8}]}";
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer mockServer = MockRestServiceServer.bindTo(builder).build();
        QualityRecordRepository qualityRecordRepository = mock(QualityRecordRepository.class);
        MaterialRepository materialRepository = mock(MaterialRepository.class);
        WorkforceRecordRepository workforceRecordRepository = mock(WorkforceRecordRepository.class);
        CustomerOrderRepository customerOrderRepository = mock(CustomerOrderRepository.class);
        when(qualityRecordRepository.findAllWithProductionLine()).thenReturn(List.of());
        when(materialRepository.findAll()).thenReturn(List.of());
        when(workforceRecordRepository.findAllWithProductionLine()).thenReturn(List.of());
        when(customerOrderRepository.findAllWithProductionLine()).thenReturn(List.of());
        AiProxyService aiProxyService = new AiProxyService(builder, qualityRecordRepository, materialRepository,
                workforceRecordRepository, customerOrderRepository,
                JsonMapper.builder().build(), "http://127.0.0.1:8000");
        MockMvc mockMvc = standaloneSetup(new AiProxyController(aiProxyService)).build();

        mockServer.expect(requestTo("http://127.0.0.1:8000/api/analyze"))
                .andExpect(method(POST))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().json(requestBody))
                .andExpect(content().string(containsString("\"machines\"")))
                .andExpect(content().string(containsString("\"machine_id\":\"M-101\"")))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

        mockMvc.perform(post("/api/ai/analyze")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk());

        mockServer.verify();
    }
}
