package com.macro.mall.portal;

import com.macro.mall.portal.service.UmsMemberCacheService;
import com.macro.mall.portal.service.impl.UmsMemberServiceImpl;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class UmsMemberServiceImplTests {

    @Test
    public void generateAuthCodeReturnsSixDigitsAndCachesIt() throws Exception {
        AtomicReference<String> cached = new AtomicReference<>();
        UmsMemberCacheService cacheService = (UmsMemberCacheService) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class<?>[]{UmsMemberCacheService.class},
                (proxy, method, args) -> {
                    if ("setAuthCode".equals(method.getName())) {
                        cached.set((String) args[1]);
                    }
                    return null;
                });
        UmsMemberServiceImpl service = new UmsMemberServiceImpl();
        Field field = UmsMemberServiceImpl.class.getDeclaredField("memberCacheService");
        field.setAccessible(true);
        field.set(service, cacheService);

        String authCode = service.generateAuthCode("13800000000");

        assertTrue(authCode.matches("\\d{6}"), authCode);
        assertEquals(authCode, cached.get());
    }
}
