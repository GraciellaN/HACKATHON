package hackathon.domain;

import org.springframework.data.annotation.Id;

public class Projet {

	@Id
	private String	idProjet;
	private String	titre;
	private String	description;
	private Integer	score;

	public String getIdProjet() {
		return idProjet;
	}

	public void setIdProjet( String idProjet ) {
		this.idProjet = idProjet;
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

	public Integer getScore() {
		return score;
	}

	public void setScore( Integer score ) {
		this.score = score;
	}
}
