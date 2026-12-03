package app.service;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import app.entity.Carro;
import app.entity.Marca;
import app.entity.Proprietario;
import app.repository.CarroRepository;
import app.repository.MarcaRepository;
import app.repository.ProprietarioRepository;

class CarroServiceTest {

	@Test
	void saveReusesMarcaWithMatchingCnpj() {
		CarroRepository carroRepository = mock(CarroRepository.class);
		MarcaRepository marcaRepository = mock(MarcaRepository.class);
		ProprietarioRepository proprietarioRepository = mock(ProprietarioRepository.class);
		CarroService service = new CarroService(carroRepository, marcaRepository, proprietarioRepository);
		Marca existingMarca = new Marca(7L, "Renault", "098765432111", null);
		Marca incomingMarca = new Marca(null, "Renault", "098765432111", null);
		Carro carro = new Carro(null, "kwid", 2026, incomingMarca, null);
		when(marcaRepository.findFirstByCnpjOrderByIdAsc("098765432111"))
				.thenReturn(Optional.of(existingMarca));

		service.save(carro);

		ArgumentCaptor<Carro> carroCaptor = ArgumentCaptor.forClass(Carro.class);
		verify(carroRepository).save(carroCaptor.capture());
		assertSame(existingMarca, carroCaptor.getValue().getMarca());
		verify(marcaRepository, never()).save(incomingMarca);
	}

	@Test
	void savePersistsMarcaWhenCnpjIsNotRegistered() {
		CarroRepository carroRepository = mock(CarroRepository.class);
		MarcaRepository marcaRepository = mock(MarcaRepository.class);
		ProprietarioRepository proprietarioRepository = mock(ProprietarioRepository.class);
		CarroService service = new CarroService(carroRepository, marcaRepository, proprietarioRepository);
		Marca incomingMarca = new Marca(null, "Renault", "098765432111", null);
		Marca savedMarca = new Marca(7L, "Renault", "098765432111", null);
		Carro carro = new Carro(null, "kwid", 2026, incomingMarca, null);
		when(marcaRepository.findFirstByCnpjOrderByIdAsc("098765432111")).thenReturn(Optional.empty());
		when(marcaRepository.save(incomingMarca)).thenReturn(savedMarca);

		service.save(carro);

		verify(marcaRepository).save(incomingMarca);
		assertSame(savedMarca, carro.getMarca());
	}

	@Test
	void saveReusesProprietarioAcrossCars() {
		CarroRepository carroRepository = mock(CarroRepository.class);
		MarcaRepository marcaRepository = mock(MarcaRepository.class);
		ProprietarioRepository proprietarioRepository = mock(ProprietarioRepository.class);
		CarroService service = new CarroService(carroRepository, marcaRepository, proprietarioRepository);
		Proprietario existingProprietario = new Proprietario(5L, "Ana", 30);
		Proprietario firstIncoming = new Proprietario(null, "Ana", 30);
		Proprietario secondIncoming = new Proprietario(null, "Ana", 30);
		Carro firstCarro = new Carro(null, "kwid", 2026, null, java.util.List.of(firstIncoming));
		Carro secondCarro = new Carro(null, "sandero", 2025, null, java.util.List.of(secondIncoming));
		when(proprietarioRepository.findFirstByNomeAndIdadeOrderByIdAsc("Ana", 30))
				.thenReturn(Optional.of(existingProprietario));

		service.save(firstCarro);
		service.save(secondCarro);

		assertSame(existingProprietario, firstCarro.getProprietarios().get(0));
		assertSame(existingProprietario, secondCarro.getProprietarios().get(0));
		verify(proprietarioRepository, never()).save(firstIncoming);
		verify(proprietarioRepository, never()).save(secondIncoming);
	}
}
