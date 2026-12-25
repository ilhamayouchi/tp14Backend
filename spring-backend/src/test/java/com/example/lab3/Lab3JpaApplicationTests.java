package com.example.lab3;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Tests d'intégration sur une base H2 en mémoire (aucun MySQL requis). */
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "admin", roles = {"ADMIN", "USER"})
class Lab3JpaApplicationTests {

    @Autowired
    private MockMvc mvc;

    private long createCategory(String name) throws Exception {
        String body = mvc.perform(post("/api/categories").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"" + name + "\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    private long createProduct(String name, double price, long categoryId) throws Exception {
        String body = mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"" + name + "\",\"price\":" + price + ",\"categoryId\":" + categoryId + "}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    @Test
    void productCrudAndCategoryProducts() throws Exception {
        long cat = createCategory("Test-Cat-1");
        long prod = createProduct("Smartphone-T1", 699.99, cat);

        mvc.perform(get("/api/products/" + prod))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Smartphone-T1"))
                .andExpect(jsonPath("$.categoryId").value(cat));

        mvc.perform(get("/api/categories/" + cat + "/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(prod));

        mvc.perform(delete("/api/products/" + prod)).andExpect(status().isNoContent());
        mvc.perform(get("/api/products/" + prod)).andExpect(status().isNotFound());
    }

    @Test
    void duplicateProductNameReturns409() throws Exception {
        long cat = createCategory("Test-Cat-2");
        createProduct("Doublon-T2", 10, cat);
        mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Doublon-T2\",\"price\":10,\"categoryId\":" + cat + "}"))
                .andExpect(status().isConflict());
    }

    @Test
    void invalidProductReturns400() throws Exception {
        mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"price\":-1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.name").value("Le nom est obligatoire"));
    }

    @Test
    void unknownCategoryOnProductReturns404() throws Exception {
        mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Orphelin-T3\",\"price\":5,\"categoryId\":99999}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void orderWithItems() throws Exception {
        long cat = createCategory("Test-Cat-4");
        long p1 = createProduct("Order-P1", 20, cat);
        long p2 = createProduct("Order-P2", 30, cat);

        String body = mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"items\":[{\"productId\":" + p1 + ",\"quantity\":2},{\"productId\":" + p2 + ",\"quantity\":1}]}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.items.length()").value(2))
                .andReturn().getResponse().getContentAsString();
        long orderId = ((Number) JsonPath.read(body, "$.id")).longValue();

        mvc.perform(get("/api/orders/" + orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].quantity").value(2));
    }

    @Test
    void emptyOrderReturns400() throws Exception {
        mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON).content("{\"items\":[]}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void paginationAndSort() throws Exception {
        long cat = createCategory("Test-Cat-5");
        createProduct("Page-A", 1, cat);
        createProduct("Page-B", 2, cat);

        mvc.perform(get("/api/products").param("page", "0").param("size", "1").param("sort", "price").param("direction", "desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1));

        mvc.perform(get("/api/products").param("sort", "inexistant"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void searchByKeyword() throws Exception {
        long cat = createCategory("Test-Cat-6");
        createProduct("Clavier-Mecanique-T6", 80, cat);
        mvc.perform(get("/api/products/search").param("keyword", "clavier-meca"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Clavier-Mecanique-T6"));
    }
}
