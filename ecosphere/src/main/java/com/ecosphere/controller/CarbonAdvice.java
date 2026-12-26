package com.ecosphere.controller;
import com.ecosphere.repository.UserRepo; import com.ecosphere.service.CarbonInsightService; import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*; import java.security.Principal;

@ControllerAdvice(assignableTypes=UserController.class) @RequiredArgsConstructor
public class CarbonAdvice {
    private final CarbonInsightService insights; private final UserRepo users;
    @ModelAttribute("insight")
    public CarbonInsightService.Insight insight(Principal p){
        return p==null?null:users.findByEmail(p.getName()).map(insights::forUser).orElse(null);
    }
}