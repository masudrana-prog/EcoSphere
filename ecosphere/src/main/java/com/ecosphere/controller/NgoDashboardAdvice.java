package com.ecosphere.controller;

import com.ecosphere.entity.*;
import com.ecosphere.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@ControllerAdvice(assignableTypes=NgoController.class) @RequiredArgsConstructor
public class NgoDashboardAdvice {
    private final FieldVisitRepo visits; private final PlantationRepo plantations; private final GrowthUpdateRepo growth;

    @ModelAttribute public void add(Model m){
        var all=visits.findAll().stream().sorted(Comparator.comparing(FieldVisit::getId)).toList();
        m.addAttribute("visits",all.stream().sorted(Comparator.comparing(FieldVisit::getId).reversed()).limit(5).toList());
        m.addAttribute("trees",plantations.findAll().stream().filter(t->"VERIFIED".equals(t.getStatus())).toList());
        var latest=new HashMap<Long,String>();
        growth.findAll().stream().sorted(Comparator.comparing(GrowthUpdate::getCreatedAt)).forEach(g->latest.put(g.getPlantationId(),g.getHealth()));
        all.stream().filter(v->v.getResult()!=null).forEach(v->latest.put(v.getPlantationId(),v.getResult()));
        long h=count(latest,"Healthy"), w=count(latest,"Weak"), d=count(latest,"Dead"), n=h+w+d;
        int hp=n==0?0:Math.round(h*100f/n), wp=n==0?0:(d==0?100-hp:Math.round(w*100f/n)), dp=n==0||d==0?0:100-hp-wp;
        m.addAttribute("healthy",hp); m.addAttribute("weak",wp); m.addAttribute("dead",dp); m.addAttribute("checked",n);
    }
    private long count(Map<Long,String> map,String s){ return map.values().stream().filter(s::equals).count(); }
}
