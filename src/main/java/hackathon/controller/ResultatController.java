package hackathon.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import hackathon.service.ParticipantService;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class ResultatController {

	private final ParticipantService participantService;

	@GetMapping( "/resultats" )
	public String resultats( Model model ) {
		boolean publies = participantService.resultatsPublies();
		model.addAttribute( "resultatsPublies", publies );
		model.addAttribute( "resultats", publies ? participantService.findResultats() : java.util.List.of() );
		return "public/resultats.html";
	}
}
