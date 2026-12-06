package com.drivenext.auth;
import jakarta.servlet.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import java.net.URI;
import java.util.*;
@RestController
public class AuthController {
    private final OidcService oidc;
    public AuthController(OidcService oidc){this.oidc=oidc;}
    @GetMapping("/api/auth/callback")
    public ResponseEntity<Void> callback(HttpServletRequest request,@RequestParam(required=false) String state,@RequestParam(required=false) String code,@RequestParam(required=false) String error){
        HttpSession session=request.getSession(false);
        if(session==null)return redirect("/");
        OidcService.Transaction tx;
        synchronized(session){Object v=session.getAttribute(PortalSession.TX);tx=v instanceof OidcService.Transaction t?t:null;session.removeAttribute(PortalSession.TX);}
        try{
            if(error!=null||code==null||code.isBlank()||code.length()>4096||!OidcService.valid(tx,state))throw new IllegalArgumentException("Invalid or expired authorization transaction");
            Map<String,Object> profile=oidc.complete(tx,code);
            request.changeSessionId();session.setAttribute(PortalSession.IDENTITY,new PortalSession.Identity(profile));session.removeAttribute(PortalSession.ERROR);
            return redirect("/userprofile");
        }catch(Exception e){session.removeAttribute(PortalSession.IDENTITY);session.setAttribute(PortalSession.ERROR,"Sign-in could not be completed. Check the provider configuration and try again.");return redirect("/");}
    }
    @GetMapping("/api/health") public ResponseEntity<Map<String,Object>> health(@RequestParam(defaultValue="0") String probe){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(oidc.health("1".equals(probe)));}
    private ResponseEntity<Void> redirect(String path){return ResponseEntity.status(HttpStatus.SEE_OTHER).location(URI.create(path)).cacheControl(CacheControl.noStore()).header("Referrer-Policy","no-referrer").build();}
}