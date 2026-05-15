package hackathon.repository;

import java.util.Optional;

import org.springframework.data.repository.CrudRepository;

import hackathon.domain.Utilisateur;

public interface UtilisateurRespository extends CrudRepository<Utilisateur, Integer>{
	
	Optional<Utilisateur> findByEmail(String email);

}
