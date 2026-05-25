package hackathon.domain;

import org.springframework.data.annotation.Id;

public class DemandeAdhesion {

	@Id
	private Integer	idDemande;
	private Long	idEquipe;
	private Long	idUtilisateur;
	private String	statut;

	public Integer getIdDemande() {
		return idDemande;
	}

	public void setIdDemande( Integer idDemande ) {
		this.idDemande = idDemande;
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
