package com.ecosphere.controller;
import com.ecosphere.entity.Plantation; import com.ecosphere.repository.PlantationRepo; import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.nio.file.*; import java.security.MessageDigest; import java.util.*;

@ControllerAdvice(assignableTypes=NgoController.class) @RequiredArgsConstructor
public class DuplicateAdvice {
    private final PlantationRepo plantations;

    /** ids of pending submissions that look like duplicates */
    public Set<Long> flaggedIds(){ return matches().keySet(); }

    /** one line for each pending submission, however many trees it matches */
    @ModelAttribute("duplicates")
    public List<String> duplicates(){ return new ArrayList<>(matches().values()); }

    private Map<Long,String> matches(){
        List<Plantation> all=plantations.findAll();
        Map<Long,String> photos=new HashMap<>(), result=new LinkedHashMap<>();
        for(Plantation p:all) photos.put(p.getId(),fingerprint(p.getPhotoUrl()));
        for(Plantation p:all){
            if(!"PENDING".equals(p.getStatus())) continue;
            int photo=0, place=0; String a=photos.get(p.getId());
            for(Plantation o:all){
                if(o.getId()>=p.getId()) continue;
                if(a!=null && a.equals(photos.get(o.getId()))) photo++;
                if(near(p,o)) place++;
            }
            List<String> why=new ArrayList<>();
            if(photo>0) why.add("same photo as "+photo+" earlier submission(s)");
            if(place>0) why.add("same GPS spot as "+place+" earlier submission(s)");
            if(!why.isEmpty()) result.put(p.getId(),p.getTreeName()+" by "+p.getUser().getName()+": "+String.join(", ",why));
        }
        return result;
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
