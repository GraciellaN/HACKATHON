package hackathon.domain;

import org.springframework.data.annotation.Id;

public class Hackathon {

	@Id
	private Integer	idHackathon;
	private String	nom;
	private String	dateDebut;
	private String	dateFin;
	private String	statut;
	private String	lieu;
	private boolean	soumissionsOuvertes;
	private boolean	resultatsPublies;

	public Integer getIdHackathon() {
		return idHackathon;
	}

	public void setIdHackathon( Integer idHackathon ) {
		this.idHackathon = idHackathon;
	}

	public String getNom() {
		return nom;
	}

	public void setNom( String nom ) {
		this.nom = nom;
	}

	public String getDateDebut() {
		return dateDebut;
	}

	public void setDateDebut( String dateDebut ) {
		this.dateDebut = dateDebut;
	}

	public String getDateFin() {
		return dateFin;
	}

	public void setDateFin( String dateFin ) {
		this.dateFin = dateFin;
	}

	public String getStatut() {
		return statut;
	}

	public void setStatut( String statut ) {
		this.statut = statut;
	}

	public String getLieu() {
		return lieu;
	}

	public void setLieu( String lieu ) {
		this.lieu = lieu;
	}

	public boolean isSoumissionsOuvertes() {
		return soumissionsOuvertes;
	}

	public void setSoumissionsOuvertes( boolean soumissionsOuvertes ) {
		this.soumissionsOuvertes = soumissionsOuvertes;
	}

	public boolean isResultatsPublies() {
		return resultatsPublies;
	}

	public void setResultatsPublies( boolean resultatsPublies ) {
		this.resultatsPublies = resultatsPublies;
	}
}
