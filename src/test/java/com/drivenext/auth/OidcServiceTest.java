package com.drivenext.auth;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;
class OidcServiceTest {
    @Test void pkceVector() throws Exception {assertEquals("E9Melhoa2OwvFrEMTJguCHaoeK1t8URWbuGJSstw-cM",OidcService.challenge("dBjftJeZ4CVP-mB92K27uhbUJU1p1r_wW1gFWFOEjXk"));}
    @Test void validatesState(){var t=new OidcService.Transaction("state","nonce","verifier",Instant.now().plusSeconds(60));assertTrue(OidcService.valid(t,"state"));assertFalse(OidcService.valid(t,"other"));}
    @Test void expiresState(){assertFalse(OidcService.valid(new OidcService.Transaction("state","nonce","verifier",Instant.now().minusSeconds(1)),"state"));}
}