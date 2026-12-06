package com.drivenext.auth;
import jakarta.servlet.http.HttpSession;
import com.drivenext.domain.Applications;
import java.time.*;
import java.util.*;
public final class PortalSession {
    private PortalSession(){}
    public static final String TX="drivenext.tx", LOCALE="drivenext.locale", IDENTITY="drivenext.identity", ERROR="drivenext.error";
    public static final class Identity implements java.io.Serializable {
        private final Map<String,Object> profile;
        private final Instant expires=Instant.now().plusSeconds(1800);
        private final List<Applications.Request> requests=new ArrayList<>();
        public Identity(Map<String,Object> profile){this.profile=Map.copyOf(profile);}
        public Map<String,Object> profile(){return profile;}
        public boolean valid(){return Instant.now().isBefore(expires);}
        public synchronized List<Applications.Request> requests(){return valid()?List.copyOf(requests):List.of();}
        public synchronized void add(Applications.Request r){if(!valid())throw new IllegalStateException("Your demo session has expired. Sign in again.");if(requests.size()>=5)throw new IllegalStateException("This demo supports up to five requests per sign-in.");requests.add(0,r);}
    }
    public static Identity identity(HttpSession session){if(session==null)return null;Object v=session.getAttribute(IDENTITY);if(v instanceof Identity i&&i.valid())return i;session.removeAttribute(IDENTITY);return null;}
}