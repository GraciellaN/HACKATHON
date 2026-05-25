package hackathon.domain;

import org.springframework.data.annotation.Id;

public class Mission {

	@Id
	private Integer	idMission;
	private String	titre;
	private String	description;
	private String	lieu;
	private String	horaires;
	private String	statut;
	private Long	idUtilisateurBenevole;
	private Integer	idHackathon;

	public Integer getIdMission() {
		return idMission;
	}

	public void setIdMission( Integer idMission ) {
		this.idMission = idMission;
	}

	public String getTitre() {
		return titre;
	}

	public void setTitre( String titre ) {
		this.titre = titre;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription( String description ) {
		this.description = description;
	}

	public String getLieu() {
		return lieu;
	}

	public void setLieu( String lieu ) {
		this.lieu = lieu;
	}

	public String getHoraires() {
		return horaires;
	}

	public void setHoraires( String horaires ) {
		this.horaires = horaires;
	}

	public String getStatut() {
		return statut;
	}

	public void setStatut( String statut ) {
		this.statut = statut;
	}

	public Long getIdUtilisateurBenevole() {
		return idUtilisateurBenevole;
	}

	public void setIdUtilisateurBenevole( Long idUtilisateurBenevole ) {
		this.idUtilisateurBenevole = idUtilisateurBenevole;
	}

	public Integer getIdHackathon() {
		return idHackathon;
	}

	public void setIdHackathon( Integer idHackathon ) {
		this.idHackathon = idHackathon;
	}
}
