package com.barry.bourse.reactiveprojectbourse.controllers.mvc;


import com.barry.bourse.reactiveprojectbourse.services.CompanyService;
import com.barry.bourse.reactiveprojectbourse.services.TransactionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class WebMvcController {


    private final CompanyService companyService;
    private final TransactionService transactionService;

    public WebMvcController(CompanyService companyService, TransactionService transactionService) {
        this.companyService = companyService;
        this.transactionService = transactionService;
    }


    @GetMapping("/index")
    public String index(Model model) {
        model.addAttribute("companies", companyService.findAllCompanies());
        return "index";
    }

}
