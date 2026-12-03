package app.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

import tools.jackson.databind.json.JsonMapper;

class CarroSerializationTest {

	@Test
	void serializesCarroFields() throws Exception {
		Carro carro = new Carro(1L, "Civic", 2024,
				new Marca(2L, "Honda", "123456", null),
				List.of(new Proprietario(3L, "Ana", 30)));

		JsonMapper mapper = JsonMapper.builder().build();
		String json = mapper.writeValueAsString(List.of(carro));
		var carros = mapper.readTree(json);

		assertEquals(1L, carros.get(0).get("id").asLong());
		assertEquals("Civic", carros.get(0).get("nome").asString());
		assertEquals(2024, carros.get(0).get("ano").asInt());
		assertEquals("Honda", carros.get(0).get("marca").get("nome").asString());
		assertEquals("Ana", carros.get(0).get("proprietarios").get(0).get("nome").asString());
	}
}
