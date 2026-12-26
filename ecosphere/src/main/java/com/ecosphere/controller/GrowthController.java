package com.ecosphere.controller;
import com.ecosphere.entity.*; import com.ecosphere.repository.*; import com.ecosphere.service.*; import lombok.RequiredArgsConstructor;
import org.springframework.http.*; import org.springframework.stereotype.Controller; import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*; import org.springframework.web.multipart.MultipartFile; import org.springframework.web.server.ResponseStatusException;
import java.security.Principal; import java.util.*;

@Controller @RequestMapping("/user/growth") @RequiredArgsConstructor
public class GrowthController {
    private final UserRepo users; private final PlantationRepo plantations; private final GrowthUpdateRepo updates; private final FileStorageService files;
    private AppUser me(Principal p){ return users.findByEmail(p.getName()).orElseThrow(); }
    @GetMapping String list(Principal p,Model m){
        List<Plantation> trees=plantations.findByUserOrderBySubmittedAtDesc(me(p)).stream().filter(t->"VERIFIED".equals(t.getStatus())).toList();
        Map<Long,List<GrowthUpdate>> history=new HashMap<>();
        trees.forEach(t->history.put(t.getId(),updates.findByPlantationIdOrderByCreatedAtDesc(t.getId())));
        m.addAttribute("trees",trees); m.addAttribute("history",history); return "growth";
    }
    @PostMapping("/{id}") String add(@PathVariable Long id,@RequestParam String health,@RequestParam MultipartFile photo,Principal p) throws Exception{
        Plantation t=plantations.findById(id).filter(x->x.getUser().getId().equals(me(p).getId()) && "VERIFIED".equals(x.getStatus()))
                .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
        GrowthUpdate g=new GrowthUpdate(); g.setPlantationId(t.getId()); g.setHealth(health); g.setPhotoUrl(files.storeImage(photo)); updates.save(g);
        return "redirect:/user/growth";
    }
}
