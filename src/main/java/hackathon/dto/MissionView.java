package hackathon.dto;

public record MissionView(int idMission, String titre, String description, String lieu, String horaires, String statut,
		Long idBenevole, String nomBenevole, String prenomBenevole) {}
