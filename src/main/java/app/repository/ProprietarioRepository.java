package app.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import app.entity.Proprietario;

public interface ProprietarioRepository extends JpaRepository<Proprietario, Long> {
	Optional<Proprietario> findFirstByNomeAndIdadeOrderByIdAsc(String nome, int idade);
}
