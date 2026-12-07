package io.drivenext.ui;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.dependency.*;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.router.*;
import com.vaadin.flow.server.VaadinServletRequest;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import io.drivenext.config.EsignetConfig;
import io.drivenext.security.*;
import io.drivenext.service.*;
import io.drivenext.ui.components.EsignetSignInButton;
import io.drivenext.ui.components.WelcomeIntro;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.*;
import static io.drivenext.ui.Node.*;

@Route("")
@RouteAlias("userprofile")
@PageTitle("MOSILAND | Identity Gateway")
@AnonymousAllowed
@StyleSheet("/styles/mosiland.css")
@CssImport("./mosiland-vaadin.css")
@NpmPackage(value="@fontsource/space-grotesk",version="5.3.0")
@NpmPackage(value="@fontsource/barlow-condensed",version="5.3.0")
public class PortalView extends Div implements BeforeEnterObserver {
    private static final Logger log=LoggerFactory.getLogger(PortalView.class);
    private static final String INTRO_STORAGE_KEY="mosiland:welcome:v1";
    private final EsignetConfig config;
    private final EsignetService esignet;
    private final ProfileService profiles;
    private final LanguageService languages;
    private String language="en", screen="landing";
    private boolean introChecked;
    private com.vaadin.flow.shared.Registration finishPoll;
    private HttpSession session(){return VaadinServletRequest.getCurrent().getSession();}
    public PortalView(EsignetConfig config,EsignetService esignet,ProfileService profiles,LanguageService languages){
        this.config=config;this.esignet=esignet;this.profiles=profiles;this.languages=languages;setId("mosiland");
        addAttachListener(e->{var expiry=e.getUI().addPollListener(p->{if("profile".equals(screen)&&PortalSession.profile(session())==null)render();});
            addDetachListener(d->{expiry.remove();if(finishPoll!=null){finishPoll.remove();finishPoll=null;}});});
    }
    private String t(String key){return languages.text(language,key);}
    @Override public void beforeEnter(BeforeEnterEvent event){
        if(!event.getLocation().getPath().isEmpty())suppressWelcomeIntro();
        var s=session();Object lang=s.getAttribute("drive.lang");if(lang instanceof String value&&languages.languages().containsKey(value))language=value;
        if(event.getLocation().getQueryParameters().getParameters().containsKey("failed"))renderError("Invalid or expired sign-in request. Please sign in again.");
        else if(PortalSession.pending(s)){screen="loading";renderLoading();}
        else render();
        if(!"loading".equals(screen))UI.getCurrent().setPollInterval(30000);
    }
    private void render(){Map<String,Object> profile=PortalSession.profile(session());if(profile==null){screen="landing";renderLanding();}else{screen="profile";renderDashboard(profile);}}
    private Node kicker(String text){return n("div","ml-kicker",decorative("ml-signal"),txt("span","",t(text)));}
    private Node mark(){return n("span","ml-mark",decorative("ml-mark-ring"),decorative("ml-mark-core")).attr("aria-hidden","true");}
    private Node shell(boolean logged){
        removeAll();getElement().setAttribute("lang",language);getElement().setAttribute("dir","ar".equals(language)?"rtl":"ltr");UI.getCurrent().setLocale(Locale.forLanguageTag(language));
        add(decorative("ml-universe",decorative("ml-stars ml-stars-near"),decorative("ml-stars ml-stars-far"),decorative("ml-nebula"),decorative("ml-grid")));
        Node brand=n("a","ml-brand",mark(),n("span","",txt("strong","","MOSILAND"),txt("small","",t("IDENTITY GATEWAY")))).attr("href","/").attr("aria-label","Mosiland");
        Node nav=n("nav","ml-nav");
        if(logged)nav.add(link("",t("Identity profile"),"#identity"),link("",t("Privacy"),"#privacy"));
        else nav.add(link("",t("Explore"),"#explore"),link("",t("How it works"),"#how"));
        Node select=n("select","ml-language").attr("aria-label",t("Language"));
        languages.languages().forEach((code,label)->{Node option=txt("option","",label).attr("value",code);if(code.equals(language))option.attr("selected","selected");select.add(option);});
        select.getElement().addEventListener("change",event->{String lang=event.getEventData().getString("event.target.value");if(languages.languages().containsKey(lang)){language=lang;session().setAttribute("drive.lang",lang);if(!"loading".equals(screen))render();}}).addEventData("event.target.value");
        if("loading".equals(screen))select.attr("disabled","disabled");nav.add(select);
        if(logged)nav.add(button("ml-secondary ml-logout",t("Sign out"),()->{PortalSession.clear(session());session().invalidate();UI.getCurrent().getPage().setLocation("/");}));
        add(n("header","ml-header",brand,nav));
        Node main=n("main","ml-main");add(main);
        add(n("footer","ml-footer",n("span","ml-footer-brand",mark(),txt("span","","MOSILAND / IDENTITY")),txt("span","",t("Your identity. Your consent.")),n("span","",IconArt.icon("lock"),txt("span","",t("Secure digital access")))));
        return main;
    }
    private Node planet(){
        Node constellation=decorative("ml-constellation");
        for(int i=0;i<12;i++){Node star=decorative("ml-star-dot");star.getStyle().set("--i",String.valueOf(i));star.getStyle().set("--x",((i*37+11)%94+3)+"%");star.getStyle().set("--y",((i*29+17)%90+5)+"%");constellation.add(star);}
        return n("div","ml-cosmos",constellation,
            decorative("ml-orbit ml-orbit-a",decorative("ml-satellite")),decorative("ml-orbit ml-orbit-b",decorative("ml-satellite")),decorative("ml-orbit ml-orbit-c"),
            decorative("ml-planet-wrap",n("img","ml-planet").attr("src","/media/mosiland-planet.svg").attr("alt","").attr("width","820").attr("height","820")),
            decorative("ml-moon"),decorative("ml-ship",n("img","").attr("src","/media/mosiland-craft.svg").attr("alt","").attr("width","360").attr("height","180")),
            decorative("ml-hud ml-hud-top",txt("span","","01 / MOSILAND"),txt("strong","","ORBITAL GATEWAY"),decorative("ml-hud-bars",n("i",""),n("i",""),n("i",""),n("i",""),n("i",""))),
            decorative("ml-hud ml-hud-bottom",txt("span","","IDENTITY // CONNECT"),txt("strong","","BEYOND BOUNDARIES"),decorative("ml-hud-wave")),
            decorative("ml-coordinate",txt("span","","M / 01"),txt("span","","✧"))).attr("aria-hidden","true");
    }
    private Node accessPanel(){
        Node mount=n("div","ml-login").attr("id","sign-in-with-esignet").attr("aria-label",t("Secure sign-in"));
        if(config.configured())mount.add(new EsignetSignInButton(t("Sign in with eSignet"),this::startSignIn));
        else mount.add(txt("p","ml-config-message",t("Secure sign-in is not configured on the server.")));
        return n("section","ml-access",decorative("ml-panel-edge"),n("div","ml-access-copy",kicker("SECURE ACCESS"),txt("h2","",t("Your identity is your key.")),txt("p","",t("Verify your identity with consent. Your credentials stay with your identity provider."))),
            n("div","ml-access-seal",decorative("ml-seal-ring"),decorative("ml-seal-ring ml-seal-ring-outer"),n("span","ml-seal-core",IconArt.icon("shield"))),
            n("div","ml-access-action",mount,n("small","",IconArt.icon("lock"),txt("span","",t("Consent-based authentication · No portal password"))))).attr("id","signin");
    }
    private Node feature(String number,String icon,String title,String body){
        return n("article","ml-feature",decorative("ml-feature-grid"),n("div","ml-feature-top",n("span","ml-feature-icon",IconArt.icon(icon)),txt("span","ml-index",number)),txt("h3","",t(title)),txt("p","",t(body)),decorative("ml-feature-line"));
    }
    private void renderLanding(){
        Node main=shell(false);
        main.add(n("section","ml-hero",
            n("div","ml-hero-copy",kicker("MOSILAND / NEXT-GENERATION IDENTITY"),
                n("h1","ml-headline",txt("span","",t("IDENTITY.")),txt("span","ml-gradient",t("BEYOND")),txt("span","ml-outline",t("BOUNDARIES."))),
                txt("p","ml-lead",t("Discover a new dimension of digital trust. Verify your identity through a secure, consent-driven gateway.")),
                n("div","ml-actions",link("ml-primary",t("Verify your identity"),"#signin"),link("ml-secondary",t("Explore the gateway"),"#explore")),
                n("div","ml-trust",IconArt.icon("shield"),txt("span","",t("Secure digital access")),txt("span","ml-trust-dot","✦"),IconArt.icon("lock"),txt("span","",t("Consent-based authentication")))),
            planet(),decorative("ml-hero-coordinates",txt("span","","M O S I L A N D / 0 1"),txt("span","","SCROLL TO DISCOVER ↓"))));
        main.add(n("div","ml-ribbon",txt("span","","DIGITAL TRUST"),txt("i","","✧"),txt("span","","IDENTITY WITHOUT BOUNDARIES"),txt("i","","✧"),txt("span","","YOUR DATA. YOUR CONSENT."),txt("i","","✧")).attr("aria-hidden","true"));
        main.add(accessPanel());
        main.add(n("section","ml-section",kicker("THE GATEWAY"),n("h2","ml-section-title",txt("span","",t("One identity.")),txt("span","ml-gradient",t("Infinite possibilities."))),
            txt("p","ml-section-lead",t("A seamless experience built around your digital identity.")),
            n("div","ml-feature-grid-layout",
                feature("01","shield","Identity verification","Authenticate with your identity provider."),
                feature("02","lock","Consent first","Review and approve the information you choose to share."),
                feature("03","card","Identity profile","View the personal information returned with your consent."))).attr("id","explore"));
        main.add(n("section","ml-transmission",
            decorative("ml-transmission-planet",n("img","").attr("src","/media/mosiland-planet.svg").attr("alt","")),
            decorative("ml-transmission-orbit"),n("div","ml-transmission-copy",kicker("THE NEXT DIMENSION"),txt("h2","",t("A universe of trust.")),txt("p","",t("Your digital identity connects you to a more seamless experience. You stay in control of consent.")),link("ml-primary",t("Enter the gateway"),"#signin"))));
        main.add(n("section","ml-section ml-process",kicker("HOW IT WORKS"),txt("h2","ml-section-title",t("Three steps to connect.")),
            n("div","ml-process-grid",
                feature("01","shield","Sign in","Use eSignet to authenticate."),
                feature("02","lock","Provide consent","Choose the information to share."),
                feature("03","card","View your identity","See the identity details available for this session."))).attr("id","how"));
        showWelcomeIntro();
    }
    private void showWelcomeIntro(){
        if(introChecked)return;
        introChecked=true;
        // sessionStorage is scoped to the browser tab, unlike the HTTP session.
        // The only browser expression here checks/sets this non-sensitive flag.
        getElement().executeJs("""
            try {
                if (window.sessionStorage.getItem($0) === 'seen') return false;
                window.sessionStorage.setItem($0, 'seen');
                return !window.matchMedia('(prefers-reduced-motion: reduce)').matches;
            } catch (e) { return false; }
            """,INTRO_STORAGE_KEY).then(Boolean.class,show->{
                if(Boolean.TRUE.equals(show)&&"landing".equals(screen)&&getUI().isPresent()){
                    add(new WelcomeIntro());
                }
            });
    }
    private void suppressWelcomeIntro(){
        introChecked=true;
        getElement().executeJs("""
            try { window.sessionStorage.setItem($0, 'seen'); } catch (e) {}
            """,INTRO_STORAGE_KEY);
    }
    private void startSignIn(){
        try{
            if(!"landing".equals(screen)||!config.configured())throw new IllegalStateException("Start a new sign-in");
            OidcTransaction tx=OidcTransaction.prepare().activate();
            String url=esignet.authorizationUrl(tx,language);
            PortalSession.start(session(),tx);
            UI.getCurrent().getPage().setLocation(url);
        }catch(Exception e){
            log.warn("eSignet authorization setup failed: {}",e.getClass().getSimpleName());
            renderError("Authorization setup failed. Please sign in again.");
        }
    }

    private void renderLoading(){
        Node main=shell(false);
        main.add(n("section","ml-loading",planet(),n("div","ml-loading-card",kicker("SECURE CONNECTION"),decorative("ml-loading-orbit",decorative("ml-loading-dot"),n("span","ml-loading-core",IconArt.icon("lock"))),txt("h2","",t("Completing secure sign-in…")),txt("p","",t("Verifying your identity")),decorative("ml-progress",n("i","")))).attr("role","status").attr("aria-busy","true"));
        UI ui=UI.getCurrent();
        if(finishPoll!=null)finishPoll.remove();
        finishPoll=ui.addPollListener(event->{finishPoll.remove();finishPoll=null;ui.setPollInterval(30000);finish();});
        ui.setPollInterval(500);
    }
    private void finish(){
        if(!"loading".equals(screen))return;PortalSession.Pending pending=PortalSession.consume(session());
        if(pending==null){renderError("Invalid or expired sign-in request.");return;}
        Map<String,Object> profile;
        try{
            profile=esignet.exchange(pending.transaction(),pending.code());
        }catch(EsignetService.AuthenticationFailure e){
            PortalSession.clear(session());
            log.warn("eSignet exchange failed: stage={}, reason={}",e.stage(),e.reason());
            renderError(e.getMessage()+" Please sign in again.");
            return;
        }catch(RuntimeException e){
            PortalSession.clear(session());
            log.warn("eSignet exchange failed: stage=Authentication setup, reason={}",e.getClass().getSimpleName());
            renderError("Authentication setup failed. Please sign in again.");
            return;
        }
        try{
            // The servlet callback has already rotated the session ID.
            PortalSession.store(session(),profile);
        }catch(RuntimeException e){
            PortalSession.clear(session());
            log.warn("eSignet exchange failed: stage=Session initialization, reason={}",e.getClass().getSimpleName());
            renderError("Session initialization failed. Please sign in again.");
            return;
        }
        try{
            screen="profile";renderDashboard(profile);
            log.info("eSignet authentication completed; identity profile rendered");
        }catch(RuntimeException e){
            PortalSession.clear(session());
            log.warn("eSignet exchange failed: stage=Identity profile rendering, reason={}",e.getClass().getSimpleName());
            renderError("Identity profile rendering failed. Please sign in again.");
        }
    }

    private void renderError(String message){
        screen="error";Node main=shell(false);
        main.add(n("section","ml-error",n("div","ml-error-icon",IconArt.icon("shield")),kicker("CONNECTION INTERRUPTED"),txt("h2","",t("Sign-in could not be completed")),txt("p","",t(message)).attr("role","alert"),link("ml-primary",t("Return to sign-in"),"/")));
    }
    private void renderDashboard(Map<String,Object> profile){
        suppressWelcomeIntro();Node main=shell(true);
        String name=Objects.toString(profile.getOrDefault("given_name",profile.getOrDefault("name",t("Resident"))));
        main.add(n("section","ml-dashboard-heading",n("div","",kicker("IDENTITY COMMAND CENTER"),n("h1","",txt("span","",t("Hello,")+" "),txt("span","ml-gradient",name+".")),txt("p","",t("Your consented identity profile is ready."))),
            n("div","ml-session-badge",decorative("ml-session-light"),txt("span","",t("Authenticated session")))));
        main.add(new IdentityProfileView(profile,profiles,this::t));
        main.add(n("section","ml-section ml-privacy",kicker("PRIVACY & CONTROL"),txt("h2","ml-section-title",t("Your identity. Your consent.")),
            n("div","ml-feature-grid-layout",
                feature("01","lock","Consent first","Only information returned with your consent is displayed."),
                feature("02","clock","Session protection","Your identity profile is available during the current session."),
                feature("03","shield","Sign out securely","End the portal session when you are finished."))).attr("id","privacy"));
    }
}
