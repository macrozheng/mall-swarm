package com.macro.mall.portal;

import com.macro.mall.common.api.CommonResult;
import com.macro.mall.portal.controller.UmsMemberController;
import com.macro.mall.portal.service.UmsMemberService;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UmsMemberControllerTests {

    @Test
    void getAuthCodeDoesNotExposeGeneratedCode() {
        UmsMemberService memberService = mock(UmsMemberService.class);
        when(memberService.generateAuthCode("13800000000")).thenReturn("123456");
        UmsMemberController controller = new UmsMemberController();
        ReflectionTestUtils.setField(controller, "memberService", memberService);

        CommonResult result = controller.getAuthCode("13800000000");

        // The code must only reach the phone owner (e.g. via SMS); returning it
        // here would let anyone register with someone else's number.
        assertNull(result.getData());
        assertFalse(result.getMessage().contains("123456"));
        verify(memberService).generateAuthCode("13800000000");
    }
}
