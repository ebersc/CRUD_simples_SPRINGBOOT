package app.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import app.entity.Marca;

public interface MarcaRepository extends JpaRepository<Marca, Long> {
	Optional<Marca> findFirstByCnpjOrderByIdAsc(String cnpj);
}
