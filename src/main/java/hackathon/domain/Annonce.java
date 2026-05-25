package hackathon.domain;

import org.springframework.data.annotation.Id;

public class Annonce {

	@Id
	private Integer	idAnnonce;
	private String	titre;
	private String	message;
	private String	dateCreation;
	private Integer	idHackathon;

	public Integer getIdAnnonce() {
		return idAnnonce;
	}

	public void setIdAnnonce( Integer idAnnonce ) {
		this.idAnnonce = idAnnonce;
	}

	public String getTitre() {
		return titre;
	}

	public void setTitre( String titre ) {
		this.titre = titre;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage( String message ) {
		this.message = message;
	}

	public String getDateCreation() {
		return dateCreation;
	}

	public void setDateCreation( String dateCreation ) {
		this.dateCreation = dateCreation;
	}

	public Integer getIdHackathon() {
		return idHackathon;
	}

	public void setIdHackathon( Integer idHackathon ) {
		this.idHackathon = idHackathon;
	}
}
