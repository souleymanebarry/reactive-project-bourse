package com.barry.bourse.reactiveprojectbourse.controllers.mvc;


import com.barry.bourse.reactiveprojectbourse.services.CompanyService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class WebMvcController {


    private final CompanyService companyService;

    public WebMvcController(CompanyService companyService) {
        this.companyService = companyService;
    }


    @GetMapping("/index")
    public String index(Model model) {
        model.addAttribute("companies", companyService.findAllCompanies());
        return "index";
    }

}
