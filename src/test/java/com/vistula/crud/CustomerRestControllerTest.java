package com.vistula.crud;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Tests use the start data from data.sql (4 customers)
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class CustomerRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getAllCustomers() throws Exception {
        mockMvc.perform(get("/api/customers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4));
    }

    @Test
    void getCustomerById() throws Exception {
        mockMvc.perform(get("/api/customers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("John"));
    }

    @Test
    void getCustomerThatDoesNotExist() throws Exception {
        mockMvc.perform(get("/api/customers/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void filterByName() throws Exception {
        // "john" should find John Smith and Johnny Bravo
        mockMvc.perform(get("/api/customers").param("name", "john"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void createCustomer() throws Exception {
        String json = """
                {"firstName": "Maria", "lastName": "Wisniewska", "email": "maria@example.com"}
                """;

        mockMvc.perform(post("/api/customers").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.firstName").value("Maria"));
    }

    @Test
    void createCustomerWithWrongData() throws Exception {
        String json = """
                {"firstName": "", "lastName": "Test", "email": "not-an-email"}
                """;

        mockMvc.perform(post("/api/customers").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.firstName").exists())
                .andExpect(jsonPath("$.fields.email").exists());
    }

    @Test
    void updateCustomer() throws Exception {
        String json = """
                {"firstName": "John", "lastName": "Updated", "email": "john.new@example.com"}
                """;

        mockMvc.perform(put("/api/customers/1").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lastName").value("Updated"));
    }

    @Test
    void deleteCustomer() throws Exception {
        mockMvc.perform(delete("/api/customers/2"))
                .andExpect(status().isNoContent());

        // after delete it should be gone
        mockMvc.perform(get("/api/customers/2"))
                .andExpect(status().isNotFound());
    }

    @Test
    void infoEndpoint() throws Exception {
        mockMvc.perform(get("/api/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").exists())
                .andExpect(jsonPath("$.applicationName").value("First-Java-CRUD-REST"))
                .andExpect(jsonPath("$.version").value("1.0.0"));
    }

    @Test
    void statisticsEndpoint() throws Exception {
        mockMvc.perform(get("/api/customers/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCustomers").value(4))
                .andExpect(jsonPath("$.contributorStudentId").value("79831"));
    }

    @Test
    void statisticsChangesAfterAddingCustomer() throws Exception {
        String json = """
                {"firstName": "Anna", "lastName": "Nowak", "email": "anna.nowak@example.com"}
                """;

        mockMvc.perform(post("/api/customers").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated());

        // count is taken from the database, so it should go up by one
        mockMvc.perform(get("/api/customers/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCustomers").value(5));
    }
}
