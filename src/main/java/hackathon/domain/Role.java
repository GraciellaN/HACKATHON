package hackathon.domain;

import org.springframework.data.annotation.Id;

public class Role {

	@Id
	private Integer	idRole;
	private String	nom;

	public Integer getIdRole() {
		return idRole;
	}

	public void setIdRole( Integer idRole ) {
		this.idRole = idRole;
	}

	public String getNom() {
		return nom;
	}

	public void setNom( String nom ) {
		this.nom = nom;
	}
}
