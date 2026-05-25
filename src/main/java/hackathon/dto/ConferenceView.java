package hackathon.dto;

public record ConferenceView(String id, String titre, String description, String lieu, String horaires,
		int idPartenaire, String nomPartenaire) {}
