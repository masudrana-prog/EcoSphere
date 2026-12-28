package com.ecosphere.controller;
import com.ecosphere.entity.*; import com.ecosphere.repository.*; import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*; import java.security.Principal; import java.time.*; import java.util.*; import java.util.stream.Collectors;

@ControllerAdvice(assignableTypes=UserController.class) @RequiredArgsConstructor
public class BudgetAdvice {
    private final CarbonBudgetRepo budgets; private final UserRepo users; private final ConsumptionRepo records;
    public record Budget(double limit,double used,int percent,Map<String,Double> usual){}

    @ModelAttribute("budgetInfo")
    public Budget budget(Principal p){
        if(p==null) return null;
        AppUser u=users.findByEmail(p.getName()).orElse(null);
        if(u==null) return null;
        List<Consumption> year=records.findByUserAndLoggedAtAfterOrderByLoggedAtDesc(u,LocalDateTime.now().minusYears(1));
        double used=year.stream().filter(c->YearMonth.from(c.getLoggedAt()).equals(YearMonth.now())).mapToDouble(c->c.getCo2()).sum();
        double limit=budgets.findById(u.getId()).map(CarbonBudget::getLimitKg).orElse(0.0);
        Map<String,Double> usual=year.stream().collect(Collectors.groupingBy(c->c.getCategory(),Collectors.averagingDouble(c->c.getAmount())));
        return new Budget(limit,used,limit>0?(int)Math.round(used*100/limit):0,usual);
    }
}