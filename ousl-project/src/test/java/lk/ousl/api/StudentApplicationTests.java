package lk.ousl.api;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
class StudentApplicationTests {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void crudLifecycleAndHealthWork() throws Exception {
        // Create
        String createdJson = mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Kasun Perera\",\"course\":\"EEI6369\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Kasun Perera"))
                .andExpect(jsonPath("$.course").value("EEI6369"))
                .andReturn().getResponse().getContentAsString();

        String id = createdJson.replaceAll(".*\"id\":(\\d+).*", "$1");

        // List & Get by ID
        mockMvc.perform(get("/api/students"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/students/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Kasun Perera"));

        // Update
        mockMvc.perform(put("/api/students/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Kasun Updated\",\"course\":\"EEI6369\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Kasun Updated"));

        // Delete & verify 404
        mockMvc.perform(delete("/api/students/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/students/" + id))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/students/" + id))
                .andExpect(status().isNotFound());

        // Actuator health
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }
}
