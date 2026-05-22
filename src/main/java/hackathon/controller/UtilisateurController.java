package hackathon.controller;

import java.util.Optional;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import hackathon.domain.Utilisateur;
import hackathon.repository.UtilisateurRepository;

public class UtilisateurController {
	
	private final UtilisateurRepository utilisateurRepository;

    public UtilisateurController(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    @GetMapping("/inscription")
    public String afficherFormulaireInscription(Model model) {
        model.addAttribute("utilisateur", new Utilisateur());
        return "utilisateur/form";
    }

    @PostMapping("/inscription")
    public String enregistrerUtilisateur(@ModelAttribute Utilisateur utilisateur, Model model) {

        if (utilisateur.getEmail() == null || utilisateur.getEmail().isBlank()) {
            model.addAttribute("erreur", "L'email est obligatoire.");
            model.addAttribute("utilisateur", utilisateur);
            return "utilisateur/form";
        }

        if (utilisateurRepository.findByEmail(utilisateur.getEmail()).isPresent()) {
            model.addAttribute("erreur", "Cet email est déjà utilisé.");
            model.addAttribute("utilisateur", utilisateur);
            return "utilisateur/form";
        }

        utilisateurRepository.save(utilisateur);
        return "redirect:/utilisateur/liste";
    }

    @GetMapping("/liste")
    public String afficherListe(Model model) {
        model.addAttribute("utilisateurs", utilisateurRepository.findAll());
        return "utilisateur/list";
    }

    @GetMapping("/profil/{id}")
    public String afficherProfil(@PathVariable Integer id, Model model) {
        Optional<Utilisateur> utilisateur = utilisateurRepository.findById(id);

        if (utilisateur.isEmpty()) {
            return "redirect:/utilisateur/liste";
        }

        model.addAttribute("utilisateur", utilisateur.get());
        return "utilisateur/profil";
    }

    @GetMapping("/modifier/{id}")
    public String afficherFormulaireModification(@PathVariable Integer id, Model model) {
        Optional<Utilisateur> utilisateur = utilisateurRepository.findById(id);

        if (utilisateur.isEmpty()) {
            return "redirect:/utilisateur/liste";
        }

        model.addAttribute("utilisateur", utilisateur.get());
        return "utilisateur/form";
    }

    @PostMapping("/modifier/{id}")
    public String modifierUtilisateur(@PathVariable Integer id,
                                      @ModelAttribute Utilisateur utilisateurForm,
                                      Model model) {

        Optional<Utilisateur> optionalUtilisateur = utilisateurRepository.findById(id);

        if (optionalUtilisateur.isEmpty()) {
            return "redirect:/utilisateur/liste";
        }

        Utilisateur utilisateur = optionalUtilisateur.get();
        utilisateur.setNom(utilisateurForm.getNom());
        utilisateur.setPrenom(utilisateurForm.getPrenom());
        utilisateur.setEmail(utilisateurForm.getEmail());
        utilisateur.setCompetence(utilisateurForm.getCompetence());

        utilisateurRepository.save(utilisateur);

        return "redirect:/utilisateur/profil/" + id;
    }

}
