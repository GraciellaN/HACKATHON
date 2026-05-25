package hackathon.domain;

import org.springframework.data.annotation.Id;

public class Evaluation {

	@Id
	private Integer	idEvaluation;
	private Integer	note;
	private String	commentaires;
	private Long	idUtilisateurJury;
	private String	idProjet;
	private Boolean	validee;

	public Integer getIdEvaluation() {
		return idEvaluation;
	}

	public void setIdEvaluation( Integer idEvaluation ) {
		this.idEvaluation = idEvaluation;
	}

	public Integer getNote() {
		return note;
	}

	public void setNote( Integer note ) {
		this.note = note;
	}

	public String getCommentaires() {
		return commentaires;
	}

	public void setCommentaires( String commentaires ) {
		this.commentaires = commentaires;
	}

	public Long getIdUtilisateurJury() {
		return idUtilisateurJury;
	}

	public void setIdUtilisateurJury( Long idUtilisateurJury ) {
		this.idUtilisateurJury = idUtilisateurJury;
	}

	public String getIdProjet() {
		return idProjet;
	}

	public void setIdProjet( String idProjet ) {
		this.idProjet = idProjet;
	}

	public Boolean getValidee() {
		return validee;
	}

	public void setValidee( Boolean validee ) {
		this.validee = validee;
	}
}
