package hackathon.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import hackathon.repository.ParticipantRepository;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class ResultatController {

	private final ParticipantRepository participantRepository;

	@GetMapping( "/resultats" )
	public String resultats( Model model ) {
		model.addAttribute( "resultats", participantRepository.findResultats() );
		return "public/resultats.html";
	}
}
