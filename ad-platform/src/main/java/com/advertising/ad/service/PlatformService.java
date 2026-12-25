package com.advertising.ad.service;

import com.advertising.ad.dao.PlatformDAO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.beans.factory.annotation.Value;
import java.math.BigDecimal;
import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class PlatformService {
    private final PlatformDAO dao;
    private final PasswordEncoder encoder;
    private final String shopUrl;
    public PlatformService(PlatformDAO dao, PasswordEncoder encoder,
                           @Value("${shop.base-url:http://localhost:8081}") String shopUrl) {
        this.dao=dao; this.encoder=encoder; this.shopUrl=shopUrl;
    }
    public record Campaign(Long productId,String title,String description,String category,String imageUrl,BigDecimal budget) {}
    public record Member(String username,String password,String displayName,String role,String site) {}
    public static void require(boolean valid,String message) {
        if(!valid) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,message);
    }
    private static String text(String value,int limit) {
        require(value!=null && !value.isBlank() && value.length()<=limit,"Invalid text");
        return value.trim();
    }
    public static void user(String userId) {
        require(userId!=null && userId.matches("demo-[A-Za-z0-9-]{1,59}"),"Invalid demo user ID");
    }
    private static String category(String category) {
        require(category!=null && Set.of("数码电子","运动服饰","家居生活").contains(category),"Invalid category");
        return category;
    }
    public Map<String,Object> member(String username) {
        var m=dao.member(username);
        if (!Boolean.TRUE.equals(m.get("enabled")))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Member disabled");
        return m;
    }
    public List<Map<String,Object>> members() {return dao.members();}
    public void addMember(Member m) {
        require(m.username()!=null && m.username().matches("[a-zA-Z0-9_-]{3,50}"),"Invalid username");
        require(m.password()!=null && m.password().length()>=8 && m.password().length()<=64,"Password 8-64 characters");
        require(m.role()!=null && (m.role().equals("MERCHANT") && "shop-service".equals(m.site())
                || m.role().equals("MEDIA") && m.site()!=null && m.site().matches("[a-z0-9-]{3,50}") && !Set.of("ad-platform","shop-service").contains(m.site())),"Invalid role/site");
        if(dao.createMember(m.username(),encoder.encode(m.password()),text(m.displayName(),100),m.role(),m.site())==0)
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Username exists");
    }
    public void updateMember(String username,String name,boolean enabled) {
        if(dao.updateMember(username,text(name,100),enabled)==0)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Member not found or protected");
    }
    @Transactional
    public void recordView(String username,String userId,Long productId,String category) {
        user(userId); require(productId!=null && productId>0,"Invalid product");
        dao.recordView(userId,productId,category(category),(String)member(username).get("site"));
    }
    public List<Map<String,Object>> interests(String userId) { if(!userId.isEmpty())user(userId); return dao.interests(userId);}
    public List<Map<String,Object>> views(String userId) { if(!userId.isEmpty())user(userId); return dao.views(userId);}
    public void setInterest(String userId,String category,Integer score) {
        user(userId); require(score!=null && score>=0 && score<=10000,"Invalid score");
        dao.setInterest(userId,category(category),score);
    }
    public long submit(String owner,Campaign c) {
        member(owner);
        require(c.productId()!=null && c.productId()>0,"Invalid product ID");
        require(c.budget()!=null && c.budget().compareTo(new BigDecimal("0.55"))>=0 &&
                c.budget().compareTo(new BigDecimal("1000000"))<=0 && c.budget().scale()<=2,"Invalid budget");
        String image=c.imageUrl()==null?"":c.imageUrl().trim();
        if(!image.isEmpty()){
            try{
                URI uri=URI.create(image);
                require(image.length()<=500 && uri.getHost()!=null && uri.getUserInfo()==null &&
                        Set.of("http","https").contains(uri.getScheme()),"Invalid image URL");
            }catch(IllegalArgumentException ex){require(false,"Invalid image URL");}
        }
        String code="AD-"+UUID.randomUUID().toString().substring(0,12);
        return dao.createCampaign(owner,code,c.productId(),text(c.title(),150),
                text(c.description(),1000),category(c.category()),image,
                shopUrl+"/product.html?id="+c.productId(),c.budget());
    }
    public List<Map<String,Object>> campaigns(String owner){return dao.campaigns(owner);}
    public void review(long id,String status,String note){
        require(status!=null && Set.of("APPROVED","REJECTED","PENDING").contains(status),"Invalid status");
        require(note==null || note.length()<=300,"Review note too long");
        if(dao.review(id,status,note==null?"":note)==0)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Ad not found");
    }
    public List<Map<String,Object>> mediaStats(String site){return dao.mediaStats(site);}
}
