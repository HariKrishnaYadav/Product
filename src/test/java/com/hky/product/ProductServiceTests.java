package com.hky.product;

import com.hky.product.constants.AppConstants;
import com.hky.product.entity.Product;
import com.hky.product.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(org.springframework.boot.jackson.autoconfigure.JacksonAutoConfiguration.class)
class ProductServiceTests {

	@Container
	static MongoDBContainer mongoDBContainer = new MongoDBContainer("mongo:7.0.5");
	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ProductRepository productRepository;


	static {
		mongoDBContainer.start();
	}


	@BeforeEach
	void cleanDatabase() {
		productRepository.deleteAll();
	}
	@DynamicPropertySource
	static void setProperties(DynamicPropertyRegistry dymDynamicPropertyRegistry) {
		dymDynamicPropertyRegistry.add("spring.data.mongodb.uri", mongoDBContainer::getReplicaSetUrl);
	}

	@Test
	void shouldCreateProduct() throws Exception {

		// Given
		String requestBody = """
            {
              "name": "iPhone 16 Pro",
              "description": "256GB, Black Titanium",
              "price": 129999.99,
              "quantity": 50,
              "category": "Electronics"
            }
            """;

		// When & Then
		mockMvc.perform(post("/api/v1/products")
						.contentType(MediaType.APPLICATION_JSON)
						.accept(MediaType.APPLICATION_JSON)
						.content(requestBody))
				.andExpect(status().isCreated())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
				.andExpect(jsonPath("$.success").value(true))
				.andExpect(jsonPath("$.message").value("User created successfully"))
				.andExpect(jsonPath("$.data.name").value("iPhone 16 Pro"))
				.andExpect(jsonPath("$.data.category").value("Electronics"))
				.andExpect(jsonPath("$.data.price").value(129999.99));
		System.out.println("Product count in repository: " + productRepository.count());
		assertEquals(1, productRepository.findAll().size());
	}

	@Test
	void shouldGetProductById() throws Exception {

		Product savedProduct = productRepository.save(Product.builder()
				.name("iPhone 16 Pro")
				.description("256GB")
				.price(129999.99)
				.quantity(10)
				.category("Electronics")
				.build());

		mockMvc.perform(get("/api/v1/products/{id}", savedProduct.getId())
						.accept(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.success").value(true))
				.andExpect(jsonPath("$.message").value(AppConstants.PRODUCT_FETCHED))
				.andExpect(jsonPath("$.data.id").value(savedProduct.getId()))
				.andExpect(jsonPath("$.data.name").value("iPhone 16 Pro"))
				.andExpect(jsonPath("$.data.category").value("Electronics"));
	}
	@Test
	void shouldGetAllProducts() throws Exception {

		productRepository.save(
				new Product(null,
						"iPhone 16 Pro",
						"256GB",
						129999.99,
						50,
						"Electronics"));

		productRepository.save(
				new Product(null,
						"Samsung S25",
						"512GB",
						99999.99,
						25,
						"Electronics"));

		mockMvc.perform(get("/api/v1/products")
						.accept(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.success").value(true))
				.andExpect(jsonPath("$.data.length()").value(2));
	}
	@Test
	void shouldUpdateProduct() throws Exception {

		Product product = productRepository.save(
				new Product(
						null,
						"iPhone 16",
						"Old Description",
						100000.0,
						20,
						"Electronics"));

		String requestBody = """
            {
              "name":"iPhone 16 Pro",
              "description":"256GB Black Titanium",
              "price":129999.99,
              "quantity":50,
              "category":"Electronics"
            }
            """;

		mockMvc.perform(put("/api/v1/products/{id}", product.getId())
						.contentType(MediaType.APPLICATION_JSON)
						.content(requestBody))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.success").value(true))
				.andExpect(jsonPath("$.data.name").value("iPhone 16 Pro"))
				.andExpect(jsonPath("$.data.price").value(129999.99));

		Product updated = productRepository.findById(product.getId()).orElseThrow();

		assertEquals("iPhone 16 Pro", updated.getName());
		assertEquals(50, updated.getQuantity());
	}
	@Test
	void shouldDeleteProduct() throws Exception {

		Product product = productRepository.save(
				new Product(
						null,
						"iPhone 16 Pro",
						"256GB",
						129999.99,
						50,
						"Electronics"));

		mockMvc.perform(delete("/api/v1/products/{id}", product.getId()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.success").value(true));

		assertEquals(0, productRepository.count());
	}

}
