package com.ecosphere.controller;
import com.ecosphere.entity.*; import com.ecosphere.repository.*; import com.ecosphere.service.NotificationService; import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus; import org.springframework.stereotype.Controller; import org.springframework.transaction.annotation.Transactional; import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*; import org.springframework.web.server.ResponseStatusException; import java.security.Principal;

@Controller @RequestMapping("/nursery/requests") @RequiredArgsConstructor
public class SaplingRequestController {
    private final SaplingRequestRepo requests; private final UserRepo users; private final NotificationService notifications;
    private static final String BACK="redirect:/nursery/requests";
    private AppUser me(Principal p){ return users.findByEmail(p.getName()).orElseThrow(); }
    private boolean is(AppUser a,AppUser b){ return a!=null && a.getId().equals(b.getId()); }
    private void need(boolean ok){ if(!ok) throw new ResponseStatusException(HttpStatus.BAD_REQUEST); }
    private void tell(AppUser to,String text){ notifications.notify(to,"Sapling request",text,"INFO","/nursery/requests"); }

    @GetMapping String list(Principal p,Model m){
        AppUser u=me(p);
        m.addAttribute("items",requests.findAll().stream().filter(r->"OPEN".equals(r.getStatus()) || is(r.getRequester(),u) || is(r.getSupplier(),u))
                .sorted((a,b)->b.getId().compareTo(a.getId())).toList());
        return "requests";
    }
    @PostMapping String create(@RequestParam String treeName,@RequestParam int quantity,Principal p){
        need(quantity>0 && !treeName.isBlank());
        SaplingRequest r=new SaplingRequest(); r.setRequester(me(p)); r.setTreeName(treeName.trim()); r.setQuantity(quantity); requests.save(r); return BACK;
    }
    @Transactional @PostMapping("/{id}/offer") String offer(@PathVariable Long id,@RequestParam double price,@RequestParam double charge,Principal p){
        AppUser u=me(p); SaplingRequest r=requests.findById(id).orElseThrow();
        need("OPEN".equals(r.getStatus()) && !is(r.getRequester(),u) && price>0 && charge>=0);
        r.setSupplier(u); r.setUnitPrice(price); r.setDeliveryCharge(charge); r.setStatus("OFFERED");
        tell(r.getRequester(),u.getName()+" offered "+r.getTreeName()+"."); return BACK;
    }
    @Transactional @PostMapping("/{id}/confirm") String confirm(@PathVariable Long id,@RequestParam String contactName,@RequestParam String phone,@RequestParam String address,
                                                                @RequestParam String payment,@RequestParam(defaultValue="") String trxId,Principal p){
        AppUser u=me(p); SaplingRequest r=requests.findById(id).orElseThrow();
        need("OFFERED".equals(r.getStatus()) && is(r.getRequester(),u) && !contactName.isBlank() && !phone.isBlank() && !address.isBlank());
        need("COD".equals(payment) || ("BKASH".equals(payment) && !trxId.isBlank()));
        r.setContactName(contactName); r.setPhone(phone); r.setAddress(address); r.setPayment(payment); r.setTrxId(trxId); r.setStatus("CONFIRMED");
        tell(r.getSupplier(),u.getName()+" confirmed the delivery details."); return BACK;
    }
    @Transactional @PostMapping("/{id}/next") String next(@PathVariable Long id,Principal p){
        AppUser u=me(p); SaplingRequest r=requests.findById(id).orElseThrow(); need(is(r.getSupplier(),u));
        String n=switch(r.getStatus()){ case "CONFIRMED"->"PACKED"; case "PACKED"->"ON_THE_WAY"; case "ON_THE_WAY"->"DELIVERED"; default->null; };
        need(n!=null); r.setStatus(n); tell(r.getRequester(),r.getTreeName()+" is now "+n.replace('_',' ').toLowerCase()+"."); return BACK;
    }
}
