package hackathon.domain;

import org.springframework.data.annotation.Id;

public class Invitation {

	@Id
	private Integer	idInvitation;
	private Long	idEquipe;
	private Long	idUtilisateur;
	private String	statut;

	public Integer getIdInvitation() {
		return idInvitation;
	}

	public void setIdInvitation( Integer idInvitation ) {
		this.idInvitation = idInvitation;
	}

	public Long getIdEquipe() {
		return idEquipe;
	}

	public void setIdEquipe( Long idEquipe ) {
		this.idEquipe = idEquipe;
	}

	public Long getIdUtilisateur() {
		return idUtilisateur;
	}

	public void setIdUtilisateur( Long idUtilisateur ) {
		this.idUtilisateur = idUtilisateur;
	}

	public String getStatut() {
		return statut;
	}

	public void setStatut( String statut ) {
		this.statut = statut;
	}
}
