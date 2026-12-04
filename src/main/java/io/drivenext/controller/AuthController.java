package io.drivenext.controller;

import io.drivenext.config.EsignetConfig;
import io.drivenext.security.PortalSession;
import io.drivenext.service.ProfileService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.io.IOException;
import java.util.Map;

@RestController
public class AuthController {
    private final EsignetConfig config;
    private final ProfileService profiles;
    public AuthController(EsignetConfig config,ProfileService profiles){this.config=config;this.profiles=profiles;}
    @GetMapping("/api/health")
    public Map<String,Object> health(){return Map.of("status","UP");}
    @GetMapping("/api/auth/me")
    public ResponseEntity<?> me(HttpServletRequest request){
        var session=request.getSession(false);
        var profile=session==null?null:PortalSession.profile(session);
        Map<String,Object> result=new java.util.LinkedHashMap<>();result.put("configured",config.configured());result.put("profile",profile);
        return ResponseEntity.ok().header("Cache-Control","no-store").body(result);
    }
    @GetMapping("/api/auth/callback")
    public void callback(@RequestParam(required=false) String code,@RequestParam(required=false) String state,
                         @RequestParam(required=false) String error,HttpServletRequest request,HttpServletResponse response)throws IOException{
        response.setHeader("Cache-Control","no-store");response.setHeader("Referrer-Policy","no-referrer");
        var session=request.getSession(false);
        boolean ok=error==null&&session!=null&&PortalSession.callback(session,state,code);
        if(!ok&&session!=null)PortalSession.clear(session);
        response.sendRedirect(ok?"/userprofile":"/userprofile?failed=1");
    }
}
