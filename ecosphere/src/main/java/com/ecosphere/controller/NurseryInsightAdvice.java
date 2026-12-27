package com.ecosphere.controller;
import com.ecosphere.entity.*; import com.ecosphere.repository.*; import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*; import java.security.Principal; import java.util.*; import java.util.stream.Collectors;

@ControllerAdvice(assignableTypes=NurseryController.class) @RequiredArgsConstructor
public class NurseryInsightAdvice {
    private final UserRepo users; private final TreeRepo trees; private final TreeOrderRepo orders;
    @ModelAttribute("lowStock") public List<Tree> lowStock(Principal p){
        return trees.findByNurseryOrderByIdDesc(users.findByEmail(p.getName()).orElseThrow()).stream().filter(t->t.getQuantity()<t.getLowStockThreshold()).toList();
    }
    @ModelAttribute("sales") public Map<String,Integer> sales(Principal p){
        return orders.findByNurseryOrderByCreatedAtDesc(users.findByEmail(p.getName()).orElseThrow()).stream().filter(o->!"CANCELLED".equals(o.getStatus()))
                .collect(Collectors.groupingBy(o->o.getTree().getName(),TreeMap::new,Collectors.summingInt(TreeOrder::getQuantity)));
    }
    private final com.ecosphere.repository.SaplingRequestRepo requests;
    private Long uid(Principal p){ return users.findByEmail(p.getName()).orElseThrow().getId(); }
    private java.util.stream.Stream<com.ecosphere.entity.SaplingRequest> newest(){
        return requests.findAll().stream().sorted((a,b)->b.getId().compareTo(a.getId()));
    }
    @ModelAttribute("maxSale") public int maxSale(Principal p){ return sales(p).values().stream().mapToInt(Integer::intValue).max().orElse(1); }
    @ModelAttribute("openRequests") public List<com.ecosphere.entity.SaplingRequest> openRequests(){
        return newest().filter(r->"OPEN".equals(r.getStatus())).toList();
    }
    @ModelAttribute("myOffers") public List<com.ecosphere.entity.SaplingRequest> myOffers(Principal p){
        Long id=uid(p); return newest().filter(r->"OFFERED".equals(r.getStatus()) && r.getRequester().getId().equals(id)).toList();
    }
    @ModelAttribute public void delivery(Principal p,org.springframework.ui.Model m){
        Long id=uid(p); List<String> steps=List.of("CONFIRMED","PACKED","ON_THE_WAY");
        var d=newest().filter(r->steps.contains(r.getStatus()) && (r.getRequester().getId().equals(id) || r.getSupplier().getId().equals(id))).findFirst().orElse(null);
        m.addAttribute("delivery",d); m.addAttribute("step",d==null?0:steps.indexOf(d.getStatus())+1);
    }
}
