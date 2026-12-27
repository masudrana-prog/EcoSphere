package com.ecosphere.controller;
import com.ecosphere.entity.*; import com.ecosphere.repository.*; import com.ecosphere.service.*; import lombok.RequiredArgsConstructor;
import org.springframework.http.*; import org.springframework.stereotype.Controller; import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*; import org.springframework.web.multipart.MultipartFile; import org.springframework.web.server.ResponseStatusException;
import java.security.Principal; import java.util.*;

@Controller @RequestMapping("/ngo/tools") @RequiredArgsConstructor
public class NgoToolsController {
    private final UserRepo users; private final PlantationRepo plantations; private final GrowthUpdateRepo growth;
    private AppUser me(Principal p){ return users.findByEmail(p.getName()).orElseThrow(); }
    private List<Plantation> verified(){ return plantations.findAll().stream().filter(t->"VERIFIED".equals(t.getStatus())).toList(); }
    @GetMapping String tools(Model m){
        List<Map<String,Object>> points=verified().stream().filter(t->t.getLat()!=null && t.getLng()!=null)
                .map(t->Map.<String,Object>of("lat",t.getLat(),"lng",t.getLng(),"name",String.valueOf(t.getTreeName()))).toList();
        m.addAttribute("points",points); m.addAttribute("total",verified().size()); var latest=new HashMap<Long,String>();
        growth.findAll().stream().sorted(Comparator.comparing(GrowthUpdate::getCreatedAt)).forEach(g->latest.put(g.getPlantationId(),g.getHealth()));
        Map<String,Long> survival=new LinkedHashMap<>();
        for(String s:List.of("Healthy","Weak","Dead")) survival.put(s,latest.values().stream().filter(s::equals).count());
        m.addAttribute("survival",survival); return "ngotools";
    }
    @GetMapping("/report.csv") @ResponseBody ResponseEntity<String> report(){
        StringBuilder s=new StringBuilder("Tree,Location,Planter,Planted on,Latitude,Longitude\n");
        for(Plantation t:verified()) s.append(String.join(",",cell(t.getTreeName()),cell(t.getLocation()),cell(t.getUser().getName()),cell(t.getPlantedOn()),cell(t.getLat()),cell(t.getLng()))).append("\n");
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=verified-trees.csv")
                .contentType(MediaType.parseMediaType("text/csv;charset=UTF-8")).body(s.toString());
    }
    private String cell(Object o){
        String v=o==null?"":o.toString().replace("\"","\"\"");
        if(v.matches("^[=+@].*")) v="'"+v;
        return "\""+v+"\"";
    }
}
