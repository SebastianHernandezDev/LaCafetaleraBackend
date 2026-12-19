package com.LaCafetalera.API_REST;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas de integracion sobre H2 en memoria: arranque del contexto, reglas de seguridad
 * y flujo completo de compra.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ApiRestApplicationTests {

	@Autowired
	private MockMvc mvc;

	@Autowired
	private ObjectMapper mapper;

	@Test
	void catalogoEsPublico() throws Exception {
		mvc.perform(get("/productos")).andExpect(status().isOk());
		mvc.perform(get("/categorias")).andExpect(status().isOk());
		mvc.perform(get("/actuator/health")).andExpect(status().isOk());
	}

	@Test
	void endpointsProtegidosRequierenToken() throws Exception {
		mvc.perform(get("/usuarios")).andExpect(status().isUnauthorized());
		mvc.perform(get("/pedidos/mis-pedidos")).andExpect(status().isUnauthorized());
		mvc.perform(delete("/productos/1")).andExpect(status().isUnauthorized());
		mvc.perform(get("/usuarios").header("Authorization", "Bearer token.invalido.x"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void loginConCredencialesInvalidasDevuelve401() throws Exception {
		mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
						.content("{\"email\":\"admin@lacafetalera.com\",\"contrasena\":\"incorrecta\"}"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void clienteNoPuedeAdministrar() throws Exception {
		String token = login("cliente@lacafetalera.com", "Cliente123*");
		mvc.perform(get("/usuarios").header("Authorization", "Bearer " + token))
				.andExpect(status().isForbidden());
		mvc.perform(post("/categorias").header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON).content("{\"nombre\":\"X\"}"))
				.andExpect(status().isForbidden());
	}

	@Test
	void adminPuedeListarUsuariosSinExponerContrasenas() throws Exception {
		String token = login("admin@lacafetalera.com", "Admin123*");
		mvc.perform(get("/usuarios").header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].contrasena").doesNotExist());
	}

	@Test
	void registroValidaDatosYEvitaDuplicados() throws Exception {
		String body = "{\"nombre\":\"Ana\",\"apellido\":\"Gomez\",\"telefono\":\"3001234567\","
				+ "\"email\":\"ana@test.com\",\"contrasena\":\"Segura123*\"}";
		mvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.rol").value("cliente"));
		mvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
				.andExpect(status().isConflict());
		mvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON)
						.content("{\"nombre\":\"\",\"email\":\"no-es-correo\",\"contrasena\":\"123\"}"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void compraDescuentaStockYCalculaTotalEnServidor() throws Exception {
		String token = login("cliente@lacafetalera.com", "Cliente123*");

		JsonNode producto = mapper.readTree(mvc.perform(get("/productos/1"))
				.andReturn().getResponse().getContentAsString());
		int stockInicial = producto.get("stock").asInt();
		long precio = producto.get("precioUnitario").asLong();

		String pedido = mvc.perform(post("/pedidos").header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"items\":[{\"idProducto\":1,\"cantidad\":2}]}"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.total").value(precio * 2))
				.andReturn().getResponse().getContentAsString();

		long idPedido = mapper.readTree(pedido).get("id").asLong();

		mvc.perform(get("/productos/1"))
				.andExpect(jsonPath("$.stock").value(stockInicial - 2));

		mvc.perform(get("/pedidos/" + idPedido).header("Authorization", "Bearer " + token))
				.andExpect(status().isOk());

		mvc.perform(post("/pedidos").header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"items\":[{\"idProducto\":1,\"cantidad\":100}]}"))
				.andExpect(status().isConflict());
	}

	private String login(String email, String password) throws Exception {
		String json = mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
						.content("{\"email\":\"" + email + "\",\"contrasena\":\"" + password + "\"}"))
				.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString();
		return mapper.readTree(json).get("token").asText();
	}
}
