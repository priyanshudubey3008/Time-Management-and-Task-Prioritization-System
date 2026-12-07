package com.timemanager.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class WebUtilTest {

    @Test
    void escape_encodesHtmlSpecialCharacters() {
        assertEquals("&lt;script&gt;alert(&quot;x&quot;)&lt;/script&gt;",
                WebUtil.escape("<script>alert(\"x\")</script>"));
        assertEquals("a &amp; b", WebUtil.escape("a & b"));
    }

    @Test
    void escape_nullBecomesEmptyString() {
        assertEquals("", WebUtil.escape(null));
    }

    @Test
    void isValidStatus_acceptsOnlyKnownStatuses() {
        assertTrue(WebUtil.isValidStatus("PENDING"));
        assertTrue(WebUtil.isValidStatus("IN_PROGRESS"));
        assertTrue(WebUtil.isValidStatus("COMPLETED"));
        assertFalse(WebUtil.isValidStatus("DONE"));
        assertFalse(WebUtil.isValidStatus(null));
    }
}


