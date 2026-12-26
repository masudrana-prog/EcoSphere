package com.ecosphere.controller;
import com.ecosphere.entity.Plantation; import com.ecosphere.repository.PlantationRepo; import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.nio.file.*; import java.security.MessageDigest; import java.util.*;

@ControllerAdvice(assignableTypes=NgoController.class) @RequiredArgsConstructor
public class DuplicateAdvice {
    private final PlantationRepo plantations;

    @ModelAttribute("duplicates")
    public List<String> duplicates(){
        List<Plantation> all=plantations.findAll();
        Map<Long,String> photos=new HashMap<>();
        for(Plantation p:all) photos.put(p.getId(),fingerprint(p.getPhotoUrl()));
        List<String> warnings=new ArrayList<>();
        for(Plantation p:all){
            if(!"PENDING".equals(p.getStatus())) continue;
            for(Plantation o:all){
                // compare each pending submission with every earlier one
                if(o.getId()>=p.getId()) continue;
                String a=photos.get(p.getId());
                boolean samePhoto=a!=null && a.equals(photos.get(o.getId()));
                boolean samePlace=near(p,o);
                if(samePhoto || samePlace)
                    warnings.add(p.getTreeName()+" by "+p.getUser().getName()+": "+(samePhoto?"same photo":"almost the same GPS location")
                            +" as "+o.getTreeName()+" by "+o.getUser().getName()+" ("+o.getStatus().toLowerCase()+")");
            }
        }
        return warnings;
    }
    private String fingerprint(String url){
        if(url==null || !url.startsWith("/uploads/")) return null;
        try{ return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(Path.of(url.substring(1))))); }
        catch(Exception e){ return null; }
    }
    // within about 5 metres
    private boolean near(Plantation a,Plantation b){
        if(a.getLat()==null||a.getLng()==null||b.getLat()==null||b.getLng()==null) return false;
        double y=(a.getLat()-b.getLat())*111320;
        double x=(a.getLng()-b.getLng())*111320*Math.cos(Math.toRadians(a.getLat()));
        return Math.hypot(x,y)<=5;
    }
}
