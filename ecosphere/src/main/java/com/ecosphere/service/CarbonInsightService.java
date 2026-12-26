package com.ecosphere.service;
import com.ecosphere.entity.*; import com.ecosphere.repository.ConsumptionRepo; import lombok.RequiredArgsConstructor; import org.springframework.stereotype.Service;
import java.time.*; import java.time.format.DateTimeFormatter; import java.util.*;

@Service @RequiredArgsConstructor
public class CarbonInsightService {
    private final ConsumptionRepo repo;
    public record Bar(String name,double kg,int percent){}
    public record Insight(double thisMonth,double lastMonth,String top,int topPercent,List<Bar> sources,List<Bar> months,List<String> tips){}

    public Insight forUser(AppUser u){
        YearMonth now=YearMonth.now();
        Map<YearMonth,Double> byMonth=new HashMap<>(); Map<String,Double> byCat=new HashMap<>();
        for(Consumption c:repo.findByUserAndLoggedAtAfterOrderByLoggedAtDesc(u,now.minusMonths(5).atDay(1).atStartOfDay())){
            YearMonth m=YearMonth.from(c.getLoggedAt());
            byMonth.merge(m,c.getCo2(),Double::sum);
            if(m.equals(now)) byCat.merge(c.getCategory().toUpperCase(),c.getCo2(),Double::sum);
        }
        double total=byMonth.getOrDefault(now,0.0);
        List<Bar> sources=byCat.entrySet().stream().sorted(Map.Entry.<String,Double>comparingByValue().reversed())
                .map(e->new Bar(e.getKey(),e.getValue(),pct(e.getValue(),total))).toList();
        double max=byMonth.values().stream().mapToDouble(d->d).max().orElse(0);
        List<Bar> months=new ArrayList<>();
        for(int i=5;i>=0;i--){ YearMonth m=now.minusMonths(i); double v=byMonth.getOrDefault(m,0.0);
            months.add(new Bar(m.format(DateTimeFormatter.ofPattern("MMM",Locale.ENGLISH)),v,pct(v,max))); }
        String top=sources.isEmpty()?null:sources.get(0).name();
        return new Insight(total,byMonth.getOrDefault(now.minusMonths(1),0.0),top,sources.isEmpty()?0:sources.get(0).percent(),sources,months,tips(top));
    }
    private int pct(double v,double total){ return total<=0?0:(int)Math.round(v*100/total); }
    private List<String> tips(String top){
        if(top==null) return List.of();
        return switch(top){
            case "ELECTRICITY" -> List.of("Switch off unused fans and lights","Use LED bulbs","Unplug idle chargers");
            case "TRANSPORT" -> List.of("Walk short trips","Share rides","Use the bus when you can");
            case "WATER" -> List.of("Fix leaking taps","Do not leave the tap running","Reuse water for plants");
            default -> List.of("Separate recyclables","Carry a reusable bag","Compost food waste");
        };
    }
}
