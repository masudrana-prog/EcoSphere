package com.ecosphere.controller;
import com.ecosphere.entity.*; import com.ecosphere.repository.*; import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus; import org.springframework.stereotype.Controller; import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*; import org.springframework.web.server.ResponseStatusException;
import java.security.Principal; import java.time.*; import java.util.*;

@Controller @RequestMapping("/user/certificates") @RequiredArgsConstructor
public class CertificateController {
    private final PlantationRepo plantations; private final UserRepo users;
    public record Level(String code,String name,int trees,long have,boolean earned,int percent){}

    private Level level(String code,String name,int trees,long have){
        return new Level(code,name,trees,Math.min(have,trees),have>=trees,(int)Math.min(100,have*100/trees));
    }
    private List<Level> levels(AppUser u){
        long n=plantations.countByUserAndStatus(u,"VERIFIED");
        return List.of(level("bronze","Bronze",5,n),level("silver","Silver",15,n),level("gold","Gold",30,n));
    }
    private AppUser me(Principal p){ return users.findByEmail(p.getName()).orElseThrow(); }

    @GetMapping String list(Principal p,Model m){ m.addAttribute("levels",levels(me(p))); return "certificates"; }

    @GetMapping("/{code}") String print(@PathVariable String code,Principal p,Model m){
        AppUser u=me(p);
        Level l=levels(u).stream().filter(x->x.code().equals(code) && x.earned()).findFirst()
                .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
        // date of the tree that completed this level
        LocalDateTime date=plantations.findByUserOrderBySubmittedAtDesc(u).stream()
                .filter(x->"VERIFIED".equals(x.getStatus()) && x.getVerifiedAt()!=null)
                .map(Plantation::getVerifiedAt).sorted().skip(l.trees()-1).findFirst().orElse(LocalDateTime.now());
        m.addAttribute("level",l); m.addAttribute("name",u.getName()); m.addAttribute("date",date);
        m.addAttribute("number","ECO-"+u.getId()+"-"+l.code().toUpperCase());
        return "certificate";
    }
}
