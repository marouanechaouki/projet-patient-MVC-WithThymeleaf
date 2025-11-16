package fr.cnam.patientmvcwiththymeleaf.web;

import fr.cnam.patientmvcwiththymeleaf.entities.Patient;
import fr.cnam.patientmvcwiththymeleaf.repositories.PatientRepository;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@AllArgsConstructor
public class PatientController {
    private PatientRepository patientRepository;

    @GetMapping(path = "/patient")
    public String patients(Model model,
                           @RequestParam (name = "page", defaultValue = "0") int page,
                           @RequestParam (name = "size", defaultValue = "5")int size,
                           @RequestParam (name = "keyword", defaultValue = "")String keyword) {
        Page<Patient> pagePatients = patientRepository.findByNameContainingIgnoreCase(keyword,PageRequest.of(page, size) );
        model.addAttribute("listePatients", pagePatients.getContent());
        model.addAttribute("pages", new int[pagePatients.getTotalPages()]);
        model.addAttribute("currentPage", page);
        model.addAttribute("keyword", keyword);
        return "patients";
    };

    @GetMapping(path="/delete")
    public String delete (Long id,int page,String keyword) {
        patientRepository.deleteById(id);
        return "redirect:/patient?page="+page+"&keyword="+keyword;
    };

    @GetMapping(path="/formPatient")
    public  String formPatient(Model model) {
        model.addAttribute("patient", new Patient());
        return "formPatient";
    }

    @PostMapping(path="/save")
    public String savePatient(Model model, @Valid Patient patient, BindingResult bindingResult,
                              @RequestParam(defaultValue = "") String keyword,
                              @RequestParam(defaultValue = "0") int page) {
        if (bindingResult.hasErrors()) return "formPatient";
        patientRepository.save(patient);
        return "redirect:/patient?page="+page+"&keyword="+keyword;
    };

    @GetMapping(path="/editPatient")
    public String updatePatient(Model model, Long id,String keyword, int page) {
        Patient patient = patientRepository.findById(id).orElse(null);
        if(patient == null) throw new RuntimeException("Le patient is not available");
        model.addAttribute("patient", patient);
        model.addAttribute("keyword", keyword);
        model.addAttribute("page", page);
        return "editPatient";

    }
    @GetMapping(path="/home")
    public String home() {
        return "home";
    }
}

