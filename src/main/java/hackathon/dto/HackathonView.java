package hackathon.dto;

public record HackathonView(int id, String nom, String dateDebut, String dateFin, String statut, String lieu,
		boolean soumissionsOuvertes, boolean resultatsPublies) {}
