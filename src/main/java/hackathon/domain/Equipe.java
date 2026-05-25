package hackathon.domain;

import org.springframework.data.annotation.Id;

public class Equipe {

	@Id
	private Integer	idEquipe;
	private String	nomEquipe;
	private Integer	idChef;
	private Boolean	qualifiee;
	private String	statutValidation;
	private String	idProjet;
	private Integer	idHackathon;

	public Integer getIdEquipe() {
		return idEquipe;
	}

	public void setIdEquipe( Integer idEquipe ) {
		this.idEquipe = idEquipe;
	}

	public String getNomEquipe() {
		return nomEquipe;
	}

	public void setNomEquipe( String nomEquipe ) {
		this.nomEquipe = nomEquipe;
	}

	public Integer getIdChef() {
		return idChef;
	}

	public void setIdChef( Integer idChef ) {
		this.idChef = idChef;
	}

	public Boolean getQualifiee() {
		return qualifiee;
	}

	public void setQualifiee( Boolean qualifiee ) {
		this.qualifiee = qualifiee;
	}

	public String getStatutValidation() {
		return statutValidation;
	}

	public void setStatutValidation( String statutValidation ) {
		this.statutValidation = statutValidation;
	}

	public String getIdProjet() {
		return idProjet;
	}

	public void setIdProjet( String idProjet ) {
		this.idProjet = idProjet;
	}

	public Integer getIdHackathon() {
		return idHackathon;
	}

	public void setIdHackathon( Integer idHackathon ) {
		this.idHackathon = idHackathon;
	}
}
