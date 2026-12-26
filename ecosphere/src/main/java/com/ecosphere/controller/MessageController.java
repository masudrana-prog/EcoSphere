package com.ecosphere.controller;
import com.ecosphere.entity.*; import com.ecosphere.repository.*; import com.ecosphere.service.*; import lombok.RequiredArgsConstructor;
import org.springframework.http.*; import org.springframework.stereotype.Controller; import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*; import org.springframework.web.server.ResponseStatusException;
import java.security.Principal;

@Controller @RequestMapping("/messages") @RequiredArgsConstructor
public class MessageController {
    private final UserRepo users; private final MessageRepo messages; private final NotificationService notifications;

    private AppUser me(Principal p){
        AppUser u=users.findByEmail(p.getName()).orElseThrow();
        if(!"NGO".equals(u.getRole()) && !"NURSERY".equals(u.getRole())) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return u;
    }

    @GetMapping String list(Principal p,Model m){
        AppUser u=me(p);
        m.addAttribute("items",messages.findBySenderOrRecipientOrderByCreatedAtDesc(u,u));
        m.addAttribute("people",users.findAll().stream().filter(x->!x.getId().equals(u.getId()) && "ACTIVE".equals(x.getStatus())
                && u.getRole().equals(x.getRole())).toList());
        return "messages";
    }

    @PostMapping String send(@RequestParam Long to,@RequestParam String body,Principal p){
        AppUser u=me(p); AppUser r=users.findById(to).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
        boolean allowed="ACTIVE".equals(r.getStatus()) && u.getRole().equals(r.getRole()) && !r.getId().equals(u.getId());
        if(allowed && !body.isBlank() && body.length()<=1000){
            Message x=new Message(); x.setSender(u); x.setRecipient(r); x.setBody(body.trim()); messages.save(x);
            notifications.notify(r,"New message",u.getName()+" sent you a message.","INFO","/messages");
        }
        return "redirect:/messages";
    }
}