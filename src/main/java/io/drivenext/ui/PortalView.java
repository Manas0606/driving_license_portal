package io.drivenext.ui;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vaadin.flow.component.*;
import com.vaadin.flow.component.dependency.*;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.button.Button;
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
import java.time.*;
import java.util.*;
import java.util.function.Consumer;
import static io.drivenext.ui.Node.*;

@Route("")
@RouteAlias("userprofile")
@PageTitle("DriveNext | Digital Mobility")
@AnonymousAllowed
@StyleSheet("/styles/styles.css")
@StyleSheet("/styles/royal.css")
@StyleSheet("/styles/racing.css")
@StyleSheet("/styles/DriverProfile.css")
@StyleSheet("/styles/RacingSignIn.css")
@StyleSheet("/styles/cinematic-motion-v2.css")
@CssImport("./vaadin-overrides.css")
@NpmPackage(value="@fontsource/space-grotesk",version="5.3.0")
@NpmPackage(value="@fontsource/barlow-condensed",version="5.3.0")
public class PortalView extends Div implements BeforeEnterObserver {
    private static final Logger log=LoggerFactory.getLogger(PortalView.class);
    private final EsignetConfig config;
    private final EsignetService esignet;
    private final ProfileService profiles;
    private final LicenceService licences;
    private final LanguageService languages;
    private final ObjectMapper mapper;
    private String language="en";
    private com.vaadin.flow.shared.Registration finishPoll;
    private String screen="landing";
    private static final String INTRO_STORAGE_KEY="drivenext:welcome-intro:v3";
    private boolean introChecked;
    private Node tracker;
    private HttpSession session(){return VaadinServletRequest.getCurrent().getSession();}
    public PortalView(EsignetConfig config,EsignetService esignet,ProfileService profiles,LicenceService licences,LanguageService languages,ObjectMapper mapper){
        this.config=config;this.esignet=esignet;this.profiles=profiles;this.licences=licences;this.languages=languages;this.mapper=mapper;setId("app");
        addAttachListener(e->{com.vaadin.flow.shared.Registration expiry=e.getUI().addPollListener(p->{if("profile".equals(screen)&&PortalSession.profile(session())==null){render();}});addDetachListener(d->{expiry.remove();if(finishPoll!=null){finishPoll.remove();finishPoll=null;}});});
    }
    private String t(String key){return languages.text(language,key);}
    @Override public void beforeEnter(BeforeEnterEvent event){
        // A callback/profile navigation must never replay the landing intro.
        if(!event.getLocation().getPath().isEmpty())suppressWelcomeIntro();
        var s=session();Object lang=s.getAttribute("drive.lang");if(lang instanceof String value&&languages.languages().containsKey(value))language=value;
        if(event.getLocation().getQueryParameters().getParameters().containsKey("failed")){screen="error";renderError("Invalid or expired sign-in request. Please sign in again.");}
        else if(PortalSession.pending(s)){screen="loading";renderLoading();}
        else render();
        if(!"loading".equals(screen))UI.getCurrent().setPollInterval(30000);
    }
    private void render(){Map<String,Object> profile=PortalSession.profile(session());if(profile==null){screen="landing";renderLanding();}else{screen="profile";renderDashboard(profile);}}
    private Node shell(boolean logged,boolean cinematic,boolean loading){
        removeAll();
        getElement().setAttribute("lang",language);getElement().setAttribute("dir","ar".equals(language)?"rtl":"ltr");
        UI.getCurrent().setLocale(Locale.forLanguageTag(language));
        add(decorative("cinema-background"+(cinematic?"":" cinema-subdued"),decorative("cinema-aura"),decorative("cinema-grid")));
        if(cinematic)add(decorative("cinema-film",video("/media/racing.mp4","/media/racing-poster.jpg"),decorative("film-shade"),decorative("film-grain")));
        Node brand=n("a","brand",n("span","brand-icon",n("img","").attr("src","/logo.png").attr("alt","").attr("width","46").attr("height","46")),
            n("span","",txt("span","","drive"),txt("span","gradient-text","next."),txt("small","","DIGITAL MOBILITY"))).attr("href","/").attr("aria-label","DriveNext home");
        Node nav=n("nav","",link("",t("Services"),"#services"),link("",t("How it works"),"#how")).attr("aria-label",t("Main navigation"));
        Node select=n("select","language-select").attr("aria-label",t("Language"));
        languages.languages().forEach((code,label)->{Node option=txt("option","",label).attr("value",code);if(code.equals(language))option.attr("selected","selected");select.add(option);});
        select.getElement().addEventListener("change",event->{String lang=event.getEventData().getString("event.target.value");if(languages.languages().containsKey(lang)){language=lang;session().setAttribute("drive.lang",lang);render();}}).addEventData("event.target.value");
        nav.add(select);if(logged)nav.add(button("text-button",t("Sign out"),()->{PortalSession.clear(session());session().invalidate();UI.getCurrent().getPage().setLocation("/");}));
        add(n("header","",brand,nav));Node main=n("main",loading?"sign-in-loading-main":"");add(main);
        add(n("footer","",txt("span","",t("DriveNext · A digital identity demonstration")),n("span","",IconArt.icon("shield"),txt("span","",t("Secure digital access"))),txt("span","",t("Not an official licensing authority"))));
        return main;
    }
    private Node video(String clip,String poster){
        Node v=n("video","").attr("src",clip).attr("poster",poster).attr("muted","").attr("loop","").attr("playsinline","").attr("preload","metadata").attr("autoplay","");
        v.getElement().setProperty("muted",true);return v;
    }
    private Node eyebrow(String text){return n("div","eyebrow",n("span",""),txt("span","eyebrow-text",text));}
    private Node heading(String text){return txt("h2","",t(text));}
    private Node cards(Consumer<LicenceService.Licence> handler){
        Node grid=n("div","services-grid");
        for(var s:LicenceService.SERVICES){
            Node card=n("button","service-card "+s.color()+" depth-card",n("span","service-icon",IconArt.icon(s.icon())),txt("span","service-title",t(s.title())),txt("span","service-desc",t(s.description())),txt("span","service-link",t("Get started"))).attr("type","button").click(()->handler.accept(s));
            grid.add(card);
        }return grid;
    }
    private void renderLanding(){
        Node content=shell(false,true,false);
        Node h=n("h1","",txt("span","","YOUR NEXT"),n("br",""),txt("span","outline-word","CHAPTER."),n("br",""),txt("span","gradient-text","FULL THROTTLE."));
        Node hero=n("section","hero",
            n("div","hero-copy",eyebrow("MOSIP EXPERIENCE CENTER / DIGITAL MOBILITY"),h,
                txt("p","",t("Apply, renew and manage your driving licence through one beautifully simple, identity-powered experience.")),
                n("div","hero-actions",link("primary",t("Get on the road"),"#signin"),link("secondary",t("Explore services"),"#services")),
                n("div","trustline",IconArt.icon("shield"),txt("span","",t("Verified identity")),txt("b","","·"),IconArt.icon("lock"),txt("span","",t("Secure consent")))),
            n("div","race-caption",txt("span","film-tag","THE DRIVENEXT EXPERIENCE"),n("strong","",txt("span","","REAL ROADS."),n("br",""),txt("span","","NEW POSSIBILITIES.")),txt("small","","YOUR IDENTITY. YOUR FREEDOM.")),
            n("div","hero-bottom",txt("span","","BUILT AROUND YOU"),n("span","",txt("span","","SCROLL TO EXPLORE "),txt("b","","↓")),txt("span","","POWERED BY MOSIP")));
        content.add(hero,n("div","velocity-ribbon",txt("span","","IDENTITY IN MOTION"),txt("i","","✦"),txt("span","","YOUR ROAD. YOUR RULES."),txt("i","","✦"),txt("span","","DRIVEN BY POSSIBILITY"),txt("i","","✦")).attr("aria-hidden","true"));
        Node mount=n("div","").attr("id","sign-in-with-esignet").attr("aria-label",t("Secure sign-in"));
        Node sign=n("section","signin-panel",n("div","",eyebrow(t("SECURE ACCESS")),heading("Your identity is your key."),txt("p","",t("Use your national digital identity to access licensing services. Your credentials stay with your identity provider."))),IconArt.licence(),n("div","signin-action",mount,n("small","",IconArt.icon("lock"),txt("span","",t("Consent-based authentication · No portal password"))))).attr("id","signin");
        content.add(sign);
        if(config.configured()){
            mount.add(new EsignetSignInButton(t("Sign in with eSignet"),this::startSignIn));
        }else mount.setText(t("Secure sign-in is not configured on the server."));
        content.add(n("section","section",n("div","section-head",n("div","",eyebrow(t("Services").toUpperCase()),heading("Where are you headed?")),txt("p","",t("Everything you need for your next step."))),cards(s->UI.getCurrent().getPage().setLocation("#signin"))).attr("id","services"));
        content.add(n("section","editorial-scene",n("img","").attr("src","/media/automotive.jpg").attr("alt","Performance car").attr("loading","lazy"),decorative("editorial-shade"),decorative("editorial-speed-lines",n("i",""),n("i",""),n("i","")),n("div","editorial-copy",txt("span","eyebrow","DESIGNED FOR WHAT COMES NEXT"),n("h2","",txt("span","","MORE THAN"),n("br",""),txt("span","","A LICENCE."),n("br",""),txt("em","","A NEW HORIZON.")),txt("p","","One verified identity. An open world of possibilities."),link("primary","Start your journey","#signin")),n("div","editorial-stamp",txt("span","","DRIVE"),n("br",""),txt("span","","WHAT’S"),n("br",""),txt("span","","NEXT."))));
        Node steps=n("div","steps");String[][] values={{"shield","Verify your identity","Sign in and provide your consent."},{"card","Choose a service","Submit the relevant application and preferred date."},{"clock","Track your request","View temporary demonstration requests during your sign-in session."}};
        for(int i=0;i<values.length;i++){String[] v=values[i];steps.add(n("div","",n("span","",txt("span","","0"+(i+1)+" / "),IconArt.icon(v[0])),txt("h3","",t(v[1])),txt("p","",t(v[2]))));}
        content.add(n("section","section how",eyebrow(t("SIMPLE BY DESIGN")),heading("Three steps. A new direction."),steps).attr("id","how"));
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
        Node content=shell(false,false,true);
        Node track=n("div","racing-signin-track",n("span","")).attr("aria-hidden","true");
        content.add(n("section","racing-signin",decorative("racing-signin-media",video("/media/racing-signin-loop.mp4","/media/racing-signin-poster.webp")),decorative("racing-signin-speed",n("i",""),n("i",""),n("i","")),decorative("racing-signin-shade"),n("div","racing-signin-copy",n("div","racing-signin-kicker",txt("span","racing-kicker-text",t("SECURE ACCESS")),n("span","")),heading("Completing secure sign-in…"),txt("p","",t("Verifying your identity")),track).attr("role","status")).attr("aria-busy","true"));
        // Let Vaadin paint the loading view, then complete the exchange on a server event.
        UI ui=UI.getCurrent();
        if(finishPoll!=null)finishPoll.remove();
        finishPoll=ui.addPollListener(event->{
            finishPoll.remove();finishPoll=null;
            ui.setPollInterval(30000);
            finish();
        });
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
            log.info("eSignet authentication completed; driver profile rendered");
        }catch(RuntimeException e){
            PortalSession.clear(session());
            log.warn("eSignet exchange failed: stage=Driver profile rendering, reason={}",e.getClass().getSimpleName());
            renderError("Driver profile rendering failed. Please sign in again.");
        }
    }
    private void renderError(String message){screen="error";Node content=shell(false,false,false);content.add(n("section","auth-progress",heading("Sign-in could not be completed"),txt("p","",t(message)).attr("role","alert"),link("primary",t("Return to sign-in"),"/")));}
    private void renderDashboard(Map<String,Object> profile){
        suppressWelcomeIntro();
        Node content=shell(true,false,false);
        String name=Objects.toString(profile.getOrDefault("given_name",profile.getOrDefault("name",t("Resident"))));
        content.add(n("section","dashboard-top",eyebrow(t("YOUR DRIVER WORKSPACE")),n("h1","",txt("span","",t("Hello,")+" "),txt("span","gradient-text",name+".")),txt("p","",t("Manage your journey, one step at a time.")),n("span","identity-pill",IconArt.icon("shield"),txt("span","",t("Digital identity profile")))),
            new DriverProfileView(profile,profiles,this::t),
            n("section","section",n("div","section-head",n("div","",eyebrow(t("AVAILABLE SERVICES")),heading("Start an application"))),cards(this::openApplication)).attr("id","services"));
        tracker=n("div","tracker");content.add(n("section","section",n("div","section-head",n("div","",eyebrow(t("YOUR ACTIVITY")),heading("Application tracker")),button("secondary",t("Refresh"),this::refreshTracker)),tracker).attr("id","how"));
        refreshTracker();
    }
    private boolean sessionValid(){if(PortalSession.profile(session())!=null)return true;UI.getCurrent().getPage().setLocation("/");return false;}
    private void refreshTracker(){
        if(!sessionValid())return;tracker.removeAll();tracker.add(IconArt.journey());
        var apps=PortalSession.applications(session());
        if(apps.isEmpty()){
            tracker.add(n("div","empty empty-animated",
                decorative("empty-orb empty-orb-1"),
                decorative("empty-orb empty-orb-2"),
                decorative("empty-road",n("i",""),n("i",""),n("i",""),
                    decorative("empty-road-car",IconArt.icon("road"))),
                decorative("empty-sweep"),
                n("div","empty-icon-wrap",decorative("empty-ring"),decorative("empty-ring empty-ring-outer"),IconArt.icon("card")),
                txt("h3","",t("No applications yet")),
                txt("p","",t("Choose a service above to begin. Demo requests are cleared when your session ends."))));
            return;
        }
        for(var a:apps){String title=LicenceService.SERVICES.stream().filter(s->s.id().equals(a.service())).map(LicenceService.Licence::title).findFirst().orElse(a.service());
            tracker.add(n("article","application-row",n("span","service-icon",IconArt.icon("card")),n("div","",txt("strong","",t(title)),txt("small","",t(a.category())+" · Ref "+a.id())),n("div","",txt("small","",t("Preferred date")),txt("strong","",a.appointment().toString())),txt("span","status",t(a.status()))));
        }
    }
    private void openApplication(LicenceService.Licence service){
        if(!sessionValid())return;
        Dialog dialog=new Dialog();dialog.addClassName("drive-dialog");dialog.setWidth("min(560px, 92vw)");dialog.setHeaderTitle(t(service.title()));
        ComboBox<String> category=new ComboBox<>(t("Vehicle category"));category.setItems(LicenceService.CATEGORIES);category.setItemLabelGenerator(this::t);category.setRequiredIndicatorVisible(true);category.setWidthFull();
        TextField reference=new TextField(t("Existing licence reference"));reference.setMaxLength(32);reference.setWidthFull();reference.setVisible(Set.of("RENEWAL","REPLACEMENT").contains(service.id()));
        LocalDate today=LocalDate.now(ZoneOffset.UTC);DatePicker date=new DatePicker(t("Preferred appointment date"));date.setMin(today);date.setMax(today.plusDays(90));date.setWidthFull();date.setRequiredIndicatorVisible(true);
        Checkbox declaration=new Checkbox(t("I understand this is a temporary demonstration request."));
        Node error=txt("p","form-error","").attr("role","alert");
        Button submit=new Button(t("Submit request"),event->{try{if(!sessionValid())return;var row=licences.create(service.id(),category.getValue(),date.getValue(),reference.getValue(),declaration.getValue(),LocalDate.now(ZoneOffset.UTC));PortalSession.add(session(),row);dialog.close();refreshTracker();}catch(RuntimeException e){error.setText(t(e.getMessage()));}});
        submit.addClassName("primary");Button close=new Button("✕",e->dialog.close());close.getElement().setAttribute("aria-label",t("Close form"));dialog.getHeader().add(close);
        dialog.add(n("div","drive-dialog-body",eyebrow(t("NEW REQUEST")),txt("p","",t("Demo only. Requests disappear on logout or session expiry; no real licence or appointment is issued.")),category,reference,date,declaration,error));dialog.getFooter().add(submit);dialog.open();
    }
}
