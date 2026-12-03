package app.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.entity.Carro;
import app.entity.Marca;
import app.entity.Proprietario;
import app.repository.CarroRepository;
import app.repository.MarcaRepository;
import app.repository.ProprietarioRepository;

@Service
public class CarroService {
	
	private final CarroRepository carroRepository;
	private final MarcaRepository marcaRepository;
	private final ProprietarioRepository proprietarioRepository;

	public CarroService(CarroRepository carroRepository, MarcaRepository marcaRepository,
			ProprietarioRepository proprietarioRepository) {
		this.carroRepository = carroRepository;
		this.marcaRepository = marcaRepository;
		this.proprietarioRepository = proprietarioRepository;
	}

	@Transactional
	public String save(Carro carro) {
		carro.setMarca(obterOuSalvarMarca(carro.getMarca()));
		carro.setProprietarios(obterOuSalvarProprietarios(carro.getProprietarios()));
		this.carroRepository.save(carro);
		return "Carro salvo com sucesso!";
	}
	
	@Transactional
	public String update(Carro carro, Long id) {
		carro.setId(id);
		carro.setMarca(obterOuSalvarMarca(carro.getMarca()));
		carro.setProprietarios(obterOuSalvarProprietarios(carro.getProprietarios()));
		this.carroRepository.save(carro);
		return "Carro atualizado com sucesso!";
	}

	private Marca obterOuSalvarMarca(Marca marca) {
		if (marca == null) {
			return null;
		}

		if (marca.getCnpj() != null && !marca.getCnpj().isBlank()) {
			return marcaRepository.findFirstByCnpjOrderByIdAsc(marca.getCnpj())
					.orElseGet(() -> marcaRepository.save(marca));
		}

		return marcaRepository.save(marca);
	}

	private List<Proprietario> obterOuSalvarProprietarios(List<Proprietario> proprietarios) {
		if (proprietarios == null) {
			return null;
		}

		return proprietarios.stream()
				.map(this::obterOuSalvarProprietario)
				.collect(Collectors.toList());
	}

	private Proprietario obterOuSalvarProprietario(Proprietario proprietario) {
		if (proprietario.getId() != null) {
			return proprietarioRepository.findById(proprietario.getId())
					.orElseGet(() -> proprietarioRepository.save(proprietario));
		}

		return proprietarioRepository.findFirstByNomeAndIdadeOrderByIdAsc(
				proprietario.getNome(), proprietario.getIdade())
				.orElseGet(() -> proprietarioRepository.save(proprietario));
	}
	
	public String delete(Long id) {
		this.carroRepository.deleteById(id);
		return "Carro excluido com sucesso!";
	}
	
	public List<Carro> findAll() {
		List<Carro> lista = this.carroRepository.findAll();
		return lista;
	}
	
	public Carro findById(Long id) {
		Carro carro = this.carroRepository.findById(id).get();
		return carro;
	}
	
	public List<Carro> findByNome(String nome){
		return this.carroRepository.findByNome(nome);		
	}

	public List<Carro> findByMarca(Long idMarca){
		Marca marca = new Marca();
		marca.setId(idMarca);
		return this.carroRepository.findByMarca(marca);		
	}
	
	public List<Carro> findAcimaAno(int ano){
		return this.carroRepository.findAcimaAno(ano);		
	}
}
