package com.ecosphere.controller;
import com.ecosphere.entity.AppUser; import com.ecosphere.repository.UserRepo; import com.ecosphere.service.NotificationService; import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller; import org.springframework.ui.Model; import org.springframework.web.bind.annotation.*; import java.security.Principal;

@Controller @RequestMapping("/notifications") @RequiredArgsConstructor
public class NotificationController {
    private final NotificationService service; private final UserRepo users;
    private AppUser user(Principal p){ return users.findByEmail(p.getName()).orElseThrow(); }

    @GetMapping String list(Principal p,Model m){ m.addAttribute("items",service.mine(user(p))); return "notifications"; }

    @GetMapping("/{id}/open") String open(@PathVariable Long id,Principal p){
        String link=service.markRead(id,user(p)).getLink();
        return "redirect:"+(link==null?"/notifications":link);
    }
    @PostMapping("/read-all") String readAll(Principal p){ service.markAllRead(user(p)); return "redirect:/notifications"; }
}
