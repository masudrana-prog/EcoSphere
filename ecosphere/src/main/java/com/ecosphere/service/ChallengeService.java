package com.ecosphere.service;
import com.ecosphere.entity.*; import com.ecosphere.repository.*; import lombok.RequiredArgsConstructor; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
import java.time.*; import java.util.*;

@Service @RequiredArgsConstructor
public class ChallengeService {
    private final ConsumptionRepo consumption; private final PlantationRepo plantations; private final ChallengeAwardRepo awards; private final EcoPointsService ecoPoints;
    public record Challenge(String title,String detail,int percent,int points,boolean done){}

    @Transactional public List<Challenge> forUser(AppUser u){
        YearMonth now=YearMonth.now(), last=now.minusMonths(1), before=now.minusMonths(2);
        List<Consumption> logs=consumption.findByUserAndLoggedAtAfterOrderByLoggedAtDesc(u,before.atDay(1).atStartOfDay());
        boolean planted=plantations.findByUserOrderBySubmittedAtDesc(u).stream()
                .anyMatch(p->"VERIFIED".equals(p.getStatus()) && p.getVerifiedAt()!=null && YearMonth.from(p.getVerifiedAt()).equals(now));
        long days=logs.stream().filter(c->YearMonth.from(c.getLoggedAt()).equals(now)).map(c->c.getLoggedAt().toLocalDate()).distinct().count();

        // Last month's result: was the biggest source of the month before cut by 10%, with at least as many entries?
        Map<String,Double> old=new HashMap<>();
        for(Consumption c:logs) if(YearMonth.from(c.getLoggedAt()).equals(before)) old.merge(c.getCategory(),c.getCo2(),Double::sum);
        String top=old.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse(null);
        boolean cut=false;
        if(top!=null){
            List<Consumption> a=logs.stream().filter(c->top.equals(c.getCategory()) && YearMonth.from(c.getLoggedAt()).equals(before)).toList();
            List<Consumption> b=logs.stream().filter(c->top.equals(c.getCategory()) && YearMonth.from(c.getLoggedAt()).equals(last)).toList();
            cut=b.size()>=a.size() && b.stream().mapToDouble(Consumption::getCo2).sum()<=0.9*old.get(top);
        }
        String source=top==null?"your highest source":top.toLowerCase();
        return List.of(
                claim(u,now,"PLANT",new Challenge("Plant one tree","Get 1 tree verified this month",planted?100:0,50,planted)),
                claim(u,now,"TRACK",new Challenge("Track your carbon","Log consumption on 5 different days",(int)Math.min(100,days*20),20,days>=5)),
                claim(u,last,"CUT",new Challenge("Cut last month","Use 10% less "+source+" last month than the month before",cut?100:0,30,cut)));
    }
    private Challenge claim(AppUser u,YearMonth m,String code,Challenge c){
        if(c.done() && !awards.existsByUserIdAndPeriodAndCode(u.getId(),m.toString(),code)){
            ChallengeAward a=new ChallengeAward(); a.setUserId(u.getId()); a.setPeriod(m.toString()); a.setCode(code); a.setPoints(c.points());
            awards.saveAndFlush(a); ecoPoints.award(u,c.points());
        }
        return c;
    }
}
