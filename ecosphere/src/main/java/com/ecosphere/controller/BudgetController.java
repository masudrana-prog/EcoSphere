package com.ecosphere.controller;
import com.ecosphere.entity.CarbonBudget; import com.ecosphere.repository.*; import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller; import org.springframework.web.bind.annotation.*; import java.security.Principal;

@Controller @RequiredArgsConstructor
public class BudgetController {
    private final CarbonBudgetRepo budgets; private final UserRepo users;
    @PostMapping("/user/budget") String save(@RequestParam double limit,Principal p){
        if(limit>0) budgets.save(new CarbonBudget(users.findByEmail(p.getName()).orElseThrow().getId(),limit));
        return "redirect:/user/calculator";
    }
}
