package hackathon.dto;

public record ProjetAdminView(String idProjet, String titre, String description, int score, String nomEquipe,
		String juryNom, boolean aJury) {}
