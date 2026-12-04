package io.drivenext.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.jwk.*;
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator;
import com.nimbusds.jwt.SignedJWT;
import io.drivenext.config.EsignetConfig;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.env.MockEnvironment;
import java.nio.file.*;
import java.time.Instant;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class EsignetServiceTest {
    @TempDir Path folder;
    private MockEnvironment env;
    private EsignetService service;
    private RSAKey key;
    private final String issuer="https://esignet.example/v1/esignet",client="test-client";
    @BeforeEach void setup()throws Exception{
        key=new RSAKeyGenerator(2048).keyID("test-key").generate();
        Path jwks=folder.resolve("public.jwks.json");
        Files.writeString(jwks,new JWKSet(key.toPublicJWK()).toString());
        env=new MockEnvironment().withProperty("ESIGNET_SERVICE_URL",issuer)
            .withProperty("ESIGNET_CLIENT_ID",client)
            .withProperty("ESIGNET_USERINFO_JWKS_FILE",jwks.toString());
        ObjectMapper mapper=new ObjectMapper();
        service=new EsignetService(new EsignetConfig(env),new ProfileService(mapper),mapper);
    }
    private String sign(JWTClaimsSet claims,RSAKey signer)throws Exception{
        SignedJWT jwt=new SignedJWT(new JWSHeader.Builder(JWSAlgorithm.RS256).keyID(signer.getKeyID()).build(),claims);
        jwt.sign(new RSASSASigner(signer));return jwt.serialize();
    }
    @Test void acceptsVerifiedLegacyUserInfoWithoutIssuerAndAudience()throws Exception{
        String token=sign(new JWTClaimsSet.Builder().subject("subject").claim("name","Demo").build(),key);
        assertEquals("Demo",service.decodeUserInfo(token).get("name"));
    }
    @Test void strictUserInfoRejectsMissingIssuer()throws Exception{
        env.setProperty("ESIGNET_ALLOW_LEGACY_USERINFO_CLAIMS","false");
        var ex=assertThrows(IllegalStateException.class,()->service.decodeUserInfo(sign(new JWTClaimsSet.Builder().subject("subject").build(),key)));
        assertEquals("ISSUER_MISMATCH",ex.getMessage());
    }
    @Test void rejectsIncorrectIssuerEvenInLegacyMode()throws Exception{
        var ex=assertThrows(IllegalStateException.class,()->service.decodeUserInfo(sign(new JWTClaimsSet.Builder().subject("subject").issuer("wrong").build(),key)));
        assertEquals("ISSUER_MISMATCH",ex.getMessage());
    }
    @Test void rejectsIncorrectAudienceEvenInLegacyMode()throws Exception{
        var ex=assertThrows(IllegalStateException.class,()->service.decodeUserInfo(sign(new JWTClaimsSet.Builder().subject("subject").issuer(issuer).audience("wrong").build(),key)));
        assertEquals("AUDIENCE_MISMATCH",ex.getMessage());
    }
    @Test void rejectsUntrustedSignature()throws Exception{
        RSAKey other=new RSAKeyGenerator(2048).keyID("test-key").generate();
        var ex=assertThrows(IllegalStateException.class,()->service.decodeUserInfo(sign(new JWTClaimsSet.Builder().subject("subject").build(),other)));
        assertEquals("INVALID_USERINFO_SIGNATURE",ex.getMessage());
    }
    @Test void acceptsTrustedKycKeyWithDifferentPublishedKid()throws Exception{
        RSAKey published=new RSAKey.Builder(key.toRSAPublicKey()).keyID("published-kid").build();
        String token=sign(new JWTClaimsSet.Builder().subject("subject").build(),key);
        assertTrue(EsignetService.verifySignature(SignedJWT.parse(token),new JWKSet(published),false));
        assertFalse(EsignetService.verifySignature(SignedJWT.parse(token),new JWKSet(published),true));
    }
    @Test void rejectsUntrustedKycKeyEvenWithDifferentKid()throws Exception{
        RSAKey other=new RSAKeyGenerator(2048).keyID("another-key").generate();
        String token=sign(new JWTClaimsSet.Builder().subject("subject").build(),key);
        assertFalse(EsignetService.verifySignature(SignedJWT.parse(token),new JWKSet(other.toPublicJWK()),false));
    }
    @Test void idTokenStillRequiresIssuerAndAudience()throws Exception{
        assertThrows(IllegalStateException.class,()->service.validateClaims(new JWTClaimsSet.Builder().subject("subject").build(),true));
        assertThrows(IllegalStateException.class,()->service.validateClaims(new JWTClaimsSet.Builder().issuer(issuer).subject("subject").build(),true));
        var valid=new JWTClaimsSet.Builder().issuer(issuer).audience(client).subject("subject").claim("nonce","nonce").issueTime(Date.from(Instant.now())).expirationTime(Date.from(Instant.now().plusSeconds(120))).build();
        assertDoesNotThrow(()->service.validateClaims(valid,true));
    }
    @Test void userInfoSubjectMustMatchIdToken(){
        var id=new JWTClaimsSet.Builder().subject("subject").build();
        assertDoesNotThrow(()->EsignetService.validateSubject(id,Map.of("sub","subject")));
        var ex=assertThrows(EsignetService.AuthenticationFailure.class,()->EsignetService.validateSubject(id,Map.of("sub","other")));
        assertEquals("SUBJECT_MISMATCH",ex.reason());
    }
}
