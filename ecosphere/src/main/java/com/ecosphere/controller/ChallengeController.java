package com.ecosphere.controller;
import com.ecosphere.repository.UserRepo; import com.ecosphere.service.ChallengeService; import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller; import org.springframework.ui.Model; import org.springframework.web.bind.annotation.GetMapping; import java.security.Principal;

@Controller @RequiredArgsConstructor
public class ChallengeController {
    private final ChallengeService challenges; private final UserRepo users;
    @GetMapping("/user/challenges") String show(Principal p,Model m){
        m.addAttribute("challenges",challenges.forUser(users.findByEmail(p.getName()).orElseThrow()));
        return "challenges";
    }
}