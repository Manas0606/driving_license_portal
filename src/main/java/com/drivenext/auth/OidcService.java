package com.drivenext.auth;

import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.*;
import com.nimbusds.jose.jwk.*;
import com.nimbusds.jwt.*;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import java.net.*;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.*;
import java.time.*;
import java.util.*;
import com.drivenext.profile.ProfileConfig;

@Service
public class OidcService {
    private final Environment env;
    private final ObjectMapper json;
    private final ProfileConfig profile;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).followRedirects(HttpClient.Redirect.NEVER).build();
    private final SecureRandom random = new SecureRandom();
    public record Transaction(String state, String nonce, String verifier, Instant expires) implements java.io.Serializable {}
    public OidcService(Environment env, ObjectMapper json, ProfileConfig profile) { this.env=env; this.json=json; this.profile=profile; }
    String setting(String key, String fallback) {
        String v=env.getProperty(key); if(v==null || v.isBlank()) return fallback;
        return v.length()>1 && v.startsWith("\"") && v.endsWith("\"") ? v.substring(1,v.length()-1):v;
    }
    public boolean configured() { return !client().isBlank() && (!setting("ESIGNET_PRIVATE_JWK_FILE","").isBlank() || !setting("ESIGNET_PRIVATE_JWK",setting("CLIENT_PRIVATE_KEY","")).isBlank()); }
    String client(){return setting("ESIGNET_CLIENT_ID","1IQWpkTghWJkAMXnwX3AYiUmFYA20wdw-CnRICPW1uI");}
    String service(){return setting("ESIGNET_SERVICE_URL","https://esignet.mosip-demo.mosip.net/v1/esignet").replaceAll("/+$","");}
    String callback(){return URI.create(setting("APP_ORIGIN","http://localhost:8080")).resolve("/api/auth/callback").toString();}
    URI trusted(String value) {
        URI u=URI.create(value), b=URI.create(service());
        if(!"https".equals(u.getScheme()) || u.getHost()==null || !u.getHost().equalsIgnoreCase(b.getHost()) || port(u)!=port(b) || u.getUserInfo()!=null || u.getFragment()!=null) throw new IllegalArgumentException("Untrusted identity endpoint");
        return u;
    }
    private int port(URI u){return u.getPort()==-1?443:u.getPort();}
    private String tokenEndpoint(){return setting("ESIGNET_TOKEN_ENDPOINT",service()+"/oauth/v2/token");}
    private String infoEndpoint(){return setting("ESIGNET_USERINFO_ENDPOINT",service()+"/oidc/userinfo");}
    private String jwksEndpoint(){return setting("ESIGNET_JWKS_URL",URI.create(service()).resolve("/.well-known/jwks.json").toString());}
    private String authorize(){return setting("ESIGNET_AUTHORIZE_URI",URI.create(service()).resolve("/authorize").toString());}
    private String issuer(){return setting("ESIGNET_TOKEN_ISSUER",setting("ESIGNET_EXPECTED_ISSUER","https://esignet.mosip-demo.mosip.net")+"/v1/esignet");}
    String randomValue(){byte[] bytes=new byte[32];random.nextBytes(bytes);return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);}
    public Transaction transaction(){return new Transaction(randomValue(),randomValue(),randomValue(),Instant.now().plusSeconds(600));}
    public static boolean equal(String a,String b){return a!=null&&b!=null&&MessageDigest.isEqual(a.getBytes(StandardCharsets.UTF_8),b.getBytes(StandardCharsets.UTF_8));}
    public static boolean valid(Transaction t,String state){return t!=null&&Instant.now().isBefore(t.expires())&&equal(t.state(),state);}
    public static String challenge(String verifier) throws Exception {return Base64.getUrlEncoder().withoutPadding().encodeToString(MessageDigest.getInstance("SHA-256").digest(verifier.getBytes(StandardCharsets.US_ASCII)));}
    private static String encode(String s){return URLEncoder.encode(s,StandardCharsets.UTF_8);}
    private static String form(Map<String,String> p){return p.entrySet().stream().map(e->encode(e.getKey())+"="+encode(e.getValue())).collect(java.util.stream.Collectors.joining("&"));}
    public String authorizationUrl(Transaction t,String locale) throws Exception {
        if(!configured()) throw new IllegalStateException("Configure the registered client and private key first");
        Map<String,String> p=new LinkedHashMap<>();
        p.put("response_type","code");p.put("client_id",client());p.put("redirect_uri",callback());p.put("scope",setting("ESIGNET_SCOPE","openid profile"));
        p.put("state",t.state());p.put("nonce",t.nonce());p.put("code_challenge",challenge(t.verifier()));p.put("code_challenge_method","S256");
        p.put("acr_values",setting("ESIGNET_ACR","mosip:idp:acr:linked-wallet mosip:idp:acr:biometrics mosip:idp:acr:generated-code"));
        p.put("claims",json.writeValueAsString(profile.claims()));p.put("claims_locales","en");p.put("ui_locales",locale);p.put("display","page");p.put("prompt","consent");
        String age=setting("MAX_AGE","");if(!age.isBlank())p.put("max_age",age);
        if(Boolean.parseBoolean(setting("ESIGNET_USE_PAR","false"))){
            String endpoint=setting("ESIGNET_PAR_ENDPOINT",service()+"/oauth/par");
            JsonNode r=authenticated(endpoint,p,setting("ESIGNET_PAR_AUD_URL",endpoint));
            String requestUri=r.path("request_uri").asText();if(requestUri.isBlank())throw new IllegalStateException("Invalid PAR response");
            p=new LinkedHashMap<>(Map.of("client_id",client(),"request_uri",requestUri));
        }
        return trusted(authorize())+"?"+form(p);
    }
    private RSAKey privateKey(boolean encryption) throws Exception {
        String raw=encryption?setting("ESIGNET_USERINFO_JWK",setting("JWE_USERINFO_PRIVATE_KEY","")):setting("ESIGNET_PRIVATE_JWK",setting("CLIENT_PRIVATE_KEY",""));
        if(raw.isBlank()) {String path=setting(encryption?"ESIGNET_USERINFO_JWK_FILE":"ESIGNET_PRIVATE_JWK_FILE","");if(path.isBlank())throw new IllegalStateException("Private key not configured");raw=Files.readString(Path.of(path));}
        raw=raw.trim();if(!raw.startsWith("{"))raw=new String(Base64.getDecoder().decode(raw),StandardCharsets.UTF_8);
        JsonNode n=json.readTree(raw);if(n.has("keys"))n=n.path("keys").get(0);
        RSAKey k=RSAKey.parse(n.toString());if(!k.isPrivate())throw new IllegalStateException("RSA private key required");return k;
    }
    private String assertion(String audience) throws Exception {
        RSAKey key=privateKey(false);if(key.getKeyID()==null)throw new IllegalStateException("Signing key kid required");
        Instant now=Instant.now();
        SignedJWT jwt=new SignedJWT(new JWSHeader.Builder(JWSAlgorithm.RS256).keyID(key.getKeyID()).build(),new JWTClaimsSet.Builder().issuer(client()).subject(client()).audience(audience).issueTime(Date.from(now)).expirationTime(Date.from(now.plusSeconds(120))).jwtID(UUID.randomUUID().toString()).build());
        jwt.sign(new RSASSASigner(key));return jwt.serialize();
    }
    private String send(HttpRequest request) throws Exception {
        HttpResponse<String> r=http.send(request,HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if(r.statusCode()<200||r.statusCode()>=300)throw new IllegalStateException("Identity provider HTTP "+r.statusCode());
        if(r.body().length()>8_000_000)throw new IllegalStateException("Identity response too large");return r.body();
    }
    private JsonNode authenticated(String endpoint,Map<String,String> p,String audience) throws Exception {
        p.put("client_assertion_type",setting("CLIENT_ASSERTION_TYPE","urn:ietf:params:oauth:client-assertion-type:jwt-bearer"));
        p.put("client_assertion",assertion(audience));
        return json.readTree(send(HttpRequest.newBuilder(trusted(endpoint)).timeout(Duration.ofSeconds(12)).header("Content-Type","application/x-www-form-urlencoded").POST(HttpRequest.BodyPublishers.ofString(form(p))).build()));
    }
    private JWTClaimsSet verify(String compact) throws Exception {
        SignedJWT token=SignedJWT.parse(compact);
        JWSAlgorithm alg=token.getHeader().getAlgorithm();
        if(!Set.of(JWSAlgorithm.RS256,JWSAlgorithm.PS256).contains(alg))throw new IllegalArgumentException("Unsupported signature");
        JWKSet keys=JWKSet.parse(send(HttpRequest.newBuilder(trusted(jwksEndpoint())).timeout(Duration.ofSeconds(10)).GET().build()));
        boolean verified=false;
        for(JWK k:keys.getKeys())if(k instanceof RSAKey rsa && (token.getHeader().getKeyID()==null||Objects.equals(token.getHeader().getKeyID(),k.getKeyID())) && (k.getKeyUse()==null||KeyUse.SIGNATURE.equals(k.getKeyUse())) && (k.getAlgorithm()==null||alg.equals(k.getAlgorithm())) && token.verify(new RSASSAVerifier(rsa.toRSAPublicKey()))){verified=true;break;}
        if(!verified)throw new IllegalArgumentException("Invalid signature");
        JWTClaimsSet c=token.getJWTClaimsSet();Instant now=Instant.now();
        if(!issuer().equals(c.getIssuer()) || !c.getAudience().contains(client()) || c.getExpirationTime()==null || c.getExpirationTime().toInstant().isBefore(now.minusSeconds(30)) || (c.getNotBeforeTime()!=null&&c.getNotBeforeTime().toInstant().isAfter(now.plusSeconds(30))) || (c.getIssueTime()!=null&&c.getIssueTime().toInstant().isAfter(now.plusSeconds(30))))throw new IllegalArgumentException("Invalid token claims");
        String azp=c.getStringClaim("azp");
        if((c.getAudience().size()>1||azp!=null)&&!client().equals(azp))throw new IllegalArgumentException("Invalid authorized party");
        return c;
    }
    private void checkEncryption(JWEHeader h){
        if(!JWEAlgorithm.RSA_OAEP_256.equals(h.getAlgorithm())||!Set.of(EncryptionMethod.A256GCM,EncryptionMethod.A128GCM,EncryptionMethod.A256CBC_HS512).contains(h.getEncryptionMethod()))throw new IllegalArgumentException("Unsupported encryption");
    }
    private JsonNode decodeInfo(String raw) throws Exception {
        String body=raw.trim();
        if(body.startsWith("{")){
            JsonNode node=json.readTree(body);
            if(!node.has("ciphertext")){
                if("jwe".equalsIgnoreCase(setting("USERINFO_RESPONSE_TYPE","auto")))throw new IllegalArgumentException("Encrypted UserInfo required");
                return node;
            }
            JWEObjectJSON jwe=JWEObjectJSON.parse(body);checkEncryption(jwe.getHeader());jwe.decrypt(new RSADecrypter(privateKey(true)));body=jwe.getPayload().toString();
        }else if(body.split("\\.",-1).length==5){
            JWEObject jwe=JWEObject.parse(body);checkEncryption(jwe.getHeader());jwe.decrypt(new RSADecrypter(privateKey(true)));body=jwe.getPayload().toString();
        }else if("jwe".equalsIgnoreCase(setting("USERINFO_RESPONSE_TYPE","auto")))throw new IllegalArgumentException("Encrypted UserInfo required");
        return json.valueToTree(verify(body).getClaims());
    }
    public Map<String,Object> complete(Transaction t,String code) throws Exception {
        Map<String,String> p=new LinkedHashMap<>(Map.of("grant_type","authorization_code","code",code,"redirect_uri",callback(),"client_id",client(),"code_verifier",t.verifier()));
        JsonNode tokens=authenticated(tokenEndpoint(),p,setting("ESIGNET_AUD_URL",tokenEndpoint()));
        String idToken=tokens.path("id_token").asText(),access=tokens.path("access_token").asText();
        if(idToken.isBlank()||access.isBlank())throw new IllegalArgumentException("Incomplete token response");
        JWTClaimsSet id=verify(idToken);
        if(id.getIssueTime()==null||id.getSubject()==null||id.getSubject().isBlank()||!equal(id.getStringClaim("nonce"),t.nonce()))throw new IllegalArgumentException("Invalid ID token");
        String raw=send(HttpRequest.newBuilder(trusted(infoEndpoint())).timeout(Duration.ofSeconds(12)).header("Authorization","Bearer "+access).header("Accept","application/json, application/jwt").GET().build());
        JsonNode info=decodeInfo(raw);
        if(!equal(id.getSubject(),info.path("sub").asText(null)))throw new IllegalArgumentException("UserInfo subject mismatch");
        return profile.select(info);
    }
    public Map<String,Object> health(boolean probe){
        Map<String,Object> result=new LinkedHashMap<>();result.put("status","UP");result.put("configured",configured());
        if(probe){Map<String,Object> checks=new LinkedHashMap<>();Map<String,String> endpoints=Map.of("token",tokenEndpoint(),"userinfo",infoEndpoint(),"jwks",jwksEndpoint());
            endpoints.forEach((name,url)->{try{HttpRequest req=HttpRequest.newBuilder(trusted(url)).timeout(Duration.ofSeconds(8)).method(name.equals("jwks")?"GET":"HEAD",HttpRequest.BodyPublishers.noBody()).build();int status=http.send(req,HttpResponse.BodyHandlers.discarding()).statusCode();checks.put(name,Map.of("reachable",true,"httpStatus",status));}catch(Exception e){checks.put(name,Map.of("reachable",false));}});result.put("provider",checks);}
        return result;
    }
}