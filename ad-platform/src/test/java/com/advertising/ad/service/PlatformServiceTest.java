package com.advertising.ad.service;

import com.advertising.ad.dao.PlatformDAO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

class PlatformServiceTest {
    private PlatformDAO dao;
    private PlatformService service;
    @BeforeEach void setUp() {
        dao=mock(PlatformDAO.class);
        service=new PlatformService(dao,mock(PasswordEncoder.class),"http://localhost:8081");
        when(dao.member("shop-demo")).thenReturn(Map.of("enabled",true,"site","shop-service","role","MERCHANT"));
    }
    @Test void browseUsesMerchantAccountSite() {
        service.recordView("shop-demo","demo-004",4L,"家居生活");
        verify(dao).recordView("demo-004",4L,"家居生活","shop-service");
    }
    @Test void rejectsNonDemoIdentity() {
        assertThrows(ResponseStatusException.class,
                ()->service.recordView("shop-demo","real-name",4L,"家居生活"));
        verifyNoInteractions(dao);
    }
    @Test void campaignUsesShopProductLink() {
        when(dao.createCampaign(eq("shop-demo"),anyString(),eq(4L),eq("咖啡机"),eq("测试广告"),
                eq("家居生活"),eq(""),eq("http://localhost:8081/product.html?id=4"),eq(new BigDecimal("10.00")))).thenReturn(5L);
        assertEquals(5L,service.submit("shop-demo",new PlatformService.Campaign(4L,"咖啡机","测试广告","家居生活","",new BigDecimal("10.00"))));
    }
    @Test void invalidBudgetCannotSubmit() {
        assertThrows(ResponseStatusException.class,()->service.submit("shop-demo",
                new PlatformService.Campaign(4L,"咖啡机","测试广告","家居生活","",new BigDecimal("0.01"))));
        verify(dao,never()).createCampaign(anyString(),anyString(),anyLong(),anyString(),anyString(),anyString(),anyString(),anyString(),any());
    }
    @Test void disabledMemberCannotRecordView() {
        when(dao.member("shop-demo")).thenReturn(Map.of("enabled",false,"site","shop-service"));
        assertThrows(ResponseStatusException.class,()->service.recordView("shop-demo","demo-004",4L,"家居生活"));
        verify(dao,never()).recordView(anyString(),anyLong(),anyString(),anyString());
    }
}
