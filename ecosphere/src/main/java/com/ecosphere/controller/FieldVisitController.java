package com.ecosphere.controller;

import com.ecosphere.entity.FieldVisit;
import com.ecosphere.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@Controller @RequestMapping("/ngo/visits") @RequiredArgsConstructor
public class FieldVisitController {
    private final FieldVisitRepo visits; private final PlantationRepo plantations;

    @PostMapping String assign(@RequestParam Long plantationId,@RequestParam String volunteer,@RequestParam String visitDate){
        var t=plantations.findById(plantationId).orElseThrow();
        FieldVisit v=new FieldVisit(); v.setPlantationId(plantationId); v.setTree(t.getTreeName()+" · "+t.getLocation());
        v.setVolunteer(volunteer.trim()); v.setVisitDate(LocalDate.parse(visitDate)); visits.save(v);
        return "redirect:/ngo#visits";
    }
    @PostMapping("/{id}/result") String result(@PathVariable Long id,@RequestParam String result){
        if(List.of("Healthy","Weak","Dead").contains(result)){ var v=visits.findById(id).orElseThrow(); v.setResult(result); visits.save(v); }
        return "redirect:/ngo#visits";
    }
}