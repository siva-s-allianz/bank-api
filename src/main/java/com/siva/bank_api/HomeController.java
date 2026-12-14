
package com.siva.bank_api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.validation.BindingResult;
import com.siva.bank_api.dto.BankAccountForm;
import com.siva.bank_api.repository.BankAccountRepository;
import com.siva.bank_api.service.BankService;

import org.springframework.beans.factory.annotation.Autowired;
import com.siva.bank_api.repository.BankAccountRepository;
import com.siva.bank_api.model.BankAccountEntity;
import java.util.List;


import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@Controller
public class HomeController {

    @Autowired
    private BankAccountRepository bankAccountRepository;

    @GetMapping("/accounts/new")
    public String showAccountForm(Model model) {
        model.addAttribute("bankAccountForm", new BankAccountForm());
        return "account-form";
    }

    @PostMapping("/accounts/create")
    public String createAccount(
            @Valid @ModelAttribute("bankAccountForm") BankAccountForm form,
            BindingResult result,
            Model model) {

        if (result.hasErrors()) {
            return "account-form";
        }

        model.addAttribute("customerName", form.getCustomerName());
        model.addAttribute("accountNumber", form.getAccountNumber());
        model.addAttribute("balance", form.getBalance());

        return "success";
    }

    @GetMapping("/api/hello")
    @ResponseBody 
    public String hello(){
        return "Hello! AJAX is working with Spring Boot.";
    }

    @GetMapping("/ajax-demo")
    public String ajaxDemo(){
        return "ajax-demo";
    }

    @GetMapping("/ajax-account-form")
    public String ajaxAccountForm() {
        return "ajax-account-form";
    }

    // @GetMapping("/accounts/list")
    // public String showAllAccounts(Model model) {

    //     List<BankAccountEntity> accounts =
    //             bankAccountRepository.findAll();

    //     model.addAttribute("accounts", accounts);

    //     return "account-list";
    // }

    private final BankService bankService;

    public HomeController(BankService bankService) {
        this.bankService = bankService;
    }


    @GetMapping("/accounts/list")
    public String showAllAccounts(Model model) {

        List<BankAccountEntity> accounts = bankService.getAllAccounts();

        model.addAttribute("accounts", accounts);

        return "account-list";
    }
}
