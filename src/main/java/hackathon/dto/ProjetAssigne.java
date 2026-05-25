package hackathon.dto;

public record ProjetAssigne(int idEvaluation, String idProjet, String titre, String description, String nomEquipe,
		int note, String commentaires, boolean validee) {}
