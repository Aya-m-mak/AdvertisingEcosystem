package com.advertising.ad.controller;

import com.advertising.ad.model.Ad;
import com.advertising.ad.service.AdEventService;
import com.advertising.ad.service.AdService;
import com.advertising.ad.service.PlatformService;
import org.springframework.http.HttpStatus;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
public class PlatformController {
    private final PlatformService platform;
    private final AdService ads;
    private final AdEventService events;
    public PlatformController(PlatformService platform,AdService ads,AdEventService events) {
        this.platform=platform;this.ads=ads;this.events=events;
    }
    @GetMapping("/api/manage/me")
    public Map<String,Object> me(Principal p){return platform.member(p.getName());}
    @GetMapping("/api/manage/csrf")
    public Map<String,String> csrf(CsrfToken token){return Map.of("header",token.getHeaderName(),"token",token.getToken(),"parameter",token.getParameterName());}
    @GetMapping("/api/manage/members")
    public List<Map<String,Object>> members(){return platform.members();}
    @PostMapping("/api/manage/members")
    @ResponseStatus(HttpStatus.CREATED)
    public void add(@RequestBody PlatformService.Member body){platform.addMember(body);}
    public record MemberUpdate(String displayName,boolean enabled){}
    @PutMapping("/api/manage/members/{name}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void update(@PathVariable("name") String name,@RequestBody MemberUpdate body){
        platform.updateMember(name,body.displayName(),body.enabled());
    }
    @GetMapping("/api/manage/interests")
    public List<Map<String,Object>> interests(@RequestParam(name="userId",defaultValue="")String userId){return platform.interests(userId);}
    @GetMapping("/api/manage/interests/views")
    public List<Map<String,Object>> views(@RequestParam(name="userId",defaultValue="")String userId){return platform.views(userId);}
    public record InterestRequest(String userId,String category,Integer score){}
    @PutMapping("/api/manage/interests")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void interest(@RequestBody InterestRequest b){platform.setInterest(b.userId(),b.category(),b.score());}
    @GetMapping("/api/manage/campaigns")
    public List<Map<String,Object>> campaigns(Principal p){
        var m=platform.member(p.getName());String role=(String)m.get("role");
        if(role.equals("MEDIA"))throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return platform.campaigns(role.equals("ADMIN")?"":p.getName());
    }
    @PostMapping({"/api/manage/campaigns","/api/integration/campaigns"})
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String,Long> submit(Principal p,@RequestBody PlatformService.Campaign c){return Map.of("id",platform.submit(p.getName(),c));}
    public record Review(String status,String note){}
    @PutMapping("/api/manage/review/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void review(@PathVariable("id")long id,@RequestBody Review r){platform.review(id,r.status(),r.note());}
    @GetMapping("/api/manage/settlement")
    public List<Map<String,Object>> settlement(Principal p){
        var m=platform.member(p.getName());String role=(String)m.get("role");
        if(role.equals("MERCHANT"))throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return platform.mediaStats(role.equals("ADMIN")?"":(String)m.get("site"));
    }
    public record ViewRequest(String userId,Long productId,String category){}
    @PostMapping("/api/integration/views")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void view(Principal p,@RequestBody ViewRequest body){platform.recordView(p.getName(),body.userId(),body.productId(),body.category());}
    @GetMapping("/api/integration/recommend")
    public List<Ad> recommend(Principal p,@RequestParam("userId")String userId){
        platform.member(p.getName());PlatformService.user(userId);return ads.recommend(userId,2);
    }
    public record Event(Long adId,String userId,String eventType){}
    @PostMapping("/api/integration/events")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void event(Principal p,@RequestBody Event body){
        String site=(String)platform.member(p.getName()).get("site");
        try {
            if(!events.recordEvent(body.adId(),body.userId(),site,body.eventType()))
                throw new ResponseStatusException(HttpStatus.CONFLICT,"Ad unavailable or budget exhausted");
        }catch(IllegalArgumentException e){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,e.getMessage());}
    }
}
