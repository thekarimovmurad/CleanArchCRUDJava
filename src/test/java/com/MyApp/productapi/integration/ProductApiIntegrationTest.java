package com.MyApp.productapi.integration;

import com.MyApp.productapi.application.dto.CreateProductRequest;
import com.MyApp.productapi.application.dto.UpdateProductRequest;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class ProductApiIntegrationTest {

    @Container
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16-alpine")
            .withDatabaseName("productapi_test")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.flyway.enabled", () -> true);
    }

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final String API = "/api/products";

    private String createProduct(String name, BigDecimal price, int quantity)
            throws Exception {
        CreateProductRequest request = new CreateProductRequest(
                name, "Test description", price, quantity);

        MvcResult result = mockMvc.perform(post(API)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode body = objectMapper.readTree(
                result.getResponse().getContentAsString());
        return body.get("id").asText();
    }

    @Nested
    @DisplayName("POST /api/products")
    class CreateTests {

        @Test
        @DisplayName("201 — valid data creates product")
        void createSuccess() throws Exception {
            String name = "Create Test " + System.nanoTime();
            CreateProductRequest request = new CreateProductRequest(
                    name, "desc", new BigDecimal("999.99"), 25);

            mockMvc.perform(post(API)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(header().exists("Location"))
                    .andExpect(header().exists("X-Correlation-ID"))
                    .andExpect(jsonPath("$.id", notNullValue()))
                    .andExpect(jsonPath("$.name", is(name)))
                    .andExpect(jsonPath("$.price", is(999.99)))
                    .andExpect(jsonPath("$.quantity", is(25)))
                    .andExpect(jsonPath("$.version", is(0)));
        }

        @Test
        @DisplayName("409 — duplicate name rejected")
        void createDuplicate() throws Exception {
            String name = "Dup Test " + System.nanoTime();
            createProduct(name, new BigDecimal("100"), 1);

            CreateProductRequest dup = new CreateProductRequest(
                    name, "dup", new BigDecimal("100"), 1);

            mockMvc.perform(post(API)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(dup)))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.status", is(409)))
                    .andExpect(jsonPath("$.correlationId", notNullValue()));
        }

        @Test
        @DisplayName("400 — blank name rejected")
        void createBlankName() throws Exception {
            mockMvc.perform(post(API)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"name":"","price":10,"quantity":1}
                                    """))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors",
                            hasSize(greaterThanOrEqualTo(1))));
        }

        @Test
        @DisplayName("400 — missing required fields rejected")
        void createMissingFields() throws Exception {
            mockMvc.perform(post(API)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"name":"Only Name"}
                                    """))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("400 — negative price rejected")
        void createNegativePrice() throws Exception {
            mockMvc.perform(post(API)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"name":"Bad","price":-5,"quantity":1}
                                    """))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("400 — malformed JSON rejected")
        void createMalformedJson() throws Exception {
            mockMvc.perform(post(API)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{ not valid json }"))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("GET /api/products/{id}")
    class GetByIdTests {

        @Test
        @DisplayName("200 — returns existing product")
        void getSuccess() throws Exception {
            String id = createProduct("Get Test " + System.nanoTime(),
                    new BigDecimal("50"), 10);

            mockMvc.perform(get(API + "/{id}", id))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id", is(id)))
                    .andExpect(jsonPath("$.quantity", is(10)));
        }

        @Test
        @DisplayName("404 — unknown ID returns not found")
        void getNotFound() throws Exception {
            mockMvc.perform(get(API + "/{id}",
                            "00000000-0000-0000-0000-000000000000"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.error", is("Not Found")));
        }

        @Test
        @DisplayName("400 — invalid UUID format rejected")
        void getInvalidUuid() throws Exception {
            mockMvc.perform(get(API + "/{id}", "not-a-uuid"))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("GET /api/products")
    class ListTests {

        @Test
        @DisplayName("200 — returns paginated list")
        void listDefault() throws Exception {
            createProduct("List Test " + System.nanoTime(),
                    new BigDecimal("10"), 1);

            mockMvc.perform(get(API)
                            .param("page", "0")
                            .param("size", "5"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isArray())
                    .andExpect(jsonPath("$.page", is(0)))
                    .andExpect(jsonPath("$.size", is(5)))
                    .andExpect(jsonPath("$.totalElements",
                            greaterThanOrEqualTo(1)));
        }

        @Test
        @DisplayName("200 — sorting works")
        void listSorted() throws Exception {
            mockMvc.perform(get(API).param("sort", "name,asc"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isArray());
        }
    }

    @Nested
    @DisplayName("PUT /api/products/{id}")
    class UpdateTests {

        @Test
        @DisplayName("200 — full update succeeds")
        void updateSuccess() throws Exception {
            String id = createProduct("Update Test " + System.nanoTime(),
                    new BigDecimal("100"), 5);

            UpdateProductRequest request = new UpdateProductRequest(
                    "Updated " + System.nanoTime(),
                    "Updated desc", new BigDecimal("200"), 10);

            mockMvc.perform(put(API + "/{id}", id)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.name", is(request.name())))
                    .andExpect(jsonPath("$.price").value(200))
                    .andExpect(jsonPath("$.version",
                            greaterThanOrEqualTo(1)));
        }

        @Test
        @DisplayName("404 — unknown ID returns not found")
        void updateNotFound() throws Exception {
            UpdateProductRequest request = new UpdateProductRequest(
                    "Ghost", "desc", new BigDecimal("1"), 1);

            mockMvc.perform(put(API + "/{id}",
                            "00000000-0000-0000-0000-000000000000")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("400 — invalid data rejected")
        void updateValidationError() throws Exception {
            String id = createProduct("Val Test " + System.nanoTime(),
                    new BigDecimal("100"), 1);

            mockMvc.perform(put(API + "/{id}", id)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"name":"","price":0,"quantity":-5}
                                    """))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("PATCH /api/products/{id}")
    class PatchTests {

        @Test
        @DisplayName("200 — partial update changes only provided fields")
        void patchSuccess() throws Exception {
            String id = createProduct("Patch Test " + System.nanoTime(),
                    new BigDecimal("100"), 5);

            mockMvc.perform(patch(API + "/{id}", id)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"price": 77.77}
                                    """))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.price", is(77.77)))
                    .andExpect(jsonPath("$.quantity", is(5)));
        }

        @Test
        @DisplayName("404 — unknown ID returns not found")
        void patchNotFound() throws Exception {
            mockMvc.perform(patch(API + "/{id}",
                            "00000000-0000-0000-0000-000000000000")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"price": 1.00}
                                    """))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("DELETE /api/products/{id}")
    class DeleteTests {

        @Test
        @DisplayName("204 — deletes existing product")
        void deleteSuccess() throws Exception {
            String id = createProduct("Delete Test " + System.nanoTime(),
                    new BigDecimal("100"), 1);

            mockMvc.perform(delete(API + "/{id}", id))
                    .andExpect(status().isNoContent());

            mockMvc.perform(get(API + "/{id}", id))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("204 — idempotent (delete again returns 204)")
        void deleteIdempotent() throws Exception {
            String id = createProduct("Idemp Test " + System.nanoTime(),
                    new BigDecimal("100"), 1);

            mockMvc.perform(delete(API + "/{id}", id))
                    .andExpect(status().isNoContent());

            mockMvc.perform(delete(API + "/{id}", id))
                    .andExpect(status().isNoContent());
        }
    }

    @Nested
    @DisplayName("Correlation ID")
    class CorrelationIdTests {

        @Test
        @DisplayName("server generates correlation ID")
        void generatesCorrelationId() throws Exception {
            mockMvc.perform(get(API))
                    .andExpect(status().isOk())
                    .andExpect(header().exists("X-Correlation-ID"));
        }

        @Test
        @DisplayName("echoes client-provided correlation ID")
        void echoesCorrelationId() throws Exception {
            mockMvc.perform(get(API)
                            .header("X-Correlation-ID", "test-trace-123"))
                    .andExpect(status().isOk())
                    .andExpect(header().string("X-Correlation-ID",
                            "test-trace-123"));
        }
    }

    @Nested
    @DisplayName("Actuator")
    class ActuatorTests {

        @Test
        @DisplayName("health returns UP")
        void healthUp() throws Exception {
            mockMvc.perform(get("/actuator/health"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status", is("UP")));
        }

        @Test
        @DisplayName("info returns app details")
        void infoReturnsAppDetails() throws Exception {
            mockMvc.perform(get("/actuator/info"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.app.name", is("productapi")));
        }
    }
}