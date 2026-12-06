package com.drivenext.ui;

import com.drivenext.auth.*;
import com.drivenext.domain.Applications;
import com.drivenext.profile.ProfileConfig;
import com.vaadin.flow.component.*;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.*;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.*;
import com.vaadin.flow.server.*;
import jakarta.servlet.http.HttpSession;
import java.time.*;
import java.util.*;

@Route("")
@RouteAlias("userprofile")
@PageTitle("DriveNext | Digital driving licence portal")
public class PortalView extends VerticalLayout {
    private final OidcService oidc;private final ProfileConfig config;private final Translations translations;
    private String locale;private PortalSession.Identity identity;
    private final Div services=new Div(), how=new Div(), signIn=new Div(), tracker=new Div();
    public PortalView(OidcService oidc,ProfileConfig config,Translations translations){
        this.oidc=oidc;this.config=config;this.translations=translations;
        HttpSession s=session();Object l=s.getAttribute(PortalSession.LOCALE);locale=l instanceof String str&&Translations.LANGUAGES.containsKey(str)?str:"en";
        identity=PortalSession.identity(s);render();
        addAttachListener(e->{e.getUI().setPollInterval(30000);e.getUI().addPollListener(p->{if(identity!=null&&!active()){identity=null;UI.getCurrent().getPage().setLocation("/");}});});
    }
    private HttpSession session(){return ((VaadinServletRequest)VaadinService.getCurrentRequest()).getHttpServletRequest().getSession();}
    private String t(String key){return translations.get(locale,key);}
    private void render(){
        removeAll();services.removeAll();how.removeAll();signIn.removeAll();tracker.removeAll();
        setPadding(false);setSpacing(false);setWidthFull();addClassName("portal");
        getElement().setAttribute("dir",locale.equals("ar")?"rtl":"ltr");
        Div bg=new Div();bg.addClassName("scene");if(identity!=null)bg.addClassName("subdued");bg.getElement().setAttribute("aria-hidden","true");add(bg);
        add(header());
        if(identity==null)landing();else dashboard();
        Div foot=new Div(new Span(t("DriveNext · A digital identity demonstration")),new Span(t("Secure digital access")),new Span(t("Not an official licensing authority")));foot.addClassName("footer");add(foot);
    }
    private Div header(){
        Image logo=new Image("/logo.png","DriveNext");logo.setWidth("46px");logo.setHeight("46px");
        Div brand=new Div(logo,new Span("driveNEXT."));brand.addClassName("brand");
        Select<String> language=new Select<>();language.setLabel(t("Language"));language.setItems(Translations.LANGUAGES.keySet());language.setItemLabelGenerator(Translations.LANGUAGES::get);language.setValue(locale);
        language.addValueChangeListener(e->{if(e.getValue()!=null){locale=e.getValue();session().setAttribute(PortalSession.LOCALE,locale);render();}});
        Anchor svc=new Anchor("#services",t("Services"));Anchor steps=new Anchor("#how",t("How it works"));
        Div nav=new Div(svc,steps,language);nav.addClassName("nav");
        if(identity!=null){Button logout=new Button(t("Sign out"),e->{HttpSession s=session();s.removeAttribute(PortalSession.IDENTITY);s.removeAttribute(PortalSession.TX);s.removeAttribute(PortalSession.ERROR);identity=null;UI.getCurrent().getPage().setLocation("/");});nav.add(logout);}
        Div bar=new Div(brand,nav);bar.addClassName("topbar");return bar;
    }
    private Div section(String id,String eyebrow,String title){Div d=new Div();d.setId(id);d.addClassName("section");d.add(kicker(eyebrow),new H2(t(title)));return d;}
    private Span kicker(String text){Span s=new Span(t(text));s.addClassName("eyebrow");return s;}
    private Anchor link(String href,String text){Anchor a=new Anchor(href,t(text));a.addClassName("action");return a;}
    private void landing(){
        Div hero=new Div();hero.addClassName("hero");Div copy=new Div();copy.addClassName("hero-copy");copy.add(kicker("THE FUTURE OF DIGITAL MOBILITY"),new H1(t("Every journey")+" "+t("begins with")+" "+t("you.")),new Paragraph(t("Apply, renew and manage your driving licence through one beautifully simple, identity-powered experience.")),link("#signin","Get on the road"),link("#services","Explore services"));hero.add(copy);add(hero);
        signIn.setId("signin");signIn.setClassName("section panel");
        Div card=new Div(kicker("SECURE ACCESS"),new H2(t("Your identity is your key.")),new Paragraph(t("Use your national digital identity to access licensing services. Your credentials stay with your identity provider.")));
        Div art=new Div(new Span("DRIVING LICENCE"),VaadinIcon.CREDIT_CARD.create(),new Span("DRIVENEXT · DIGITAL IDENTITY"));art.addClassName("licence-art");
        Image signLogo=new Image("/esignet-logo.png","");signLogo.setWidth("28px");
        Button login=new Button(t("Sign in with eSignet"),signLogo,e->start());login.addClassName("gold-button");login.setEnabled(oidc.configured());
        Div action=new Div(login,new Paragraph(t("Consent-based authentication · No portal password")));if(!oidc.configured())action.add(new Paragraph("Configure the registered client and private JWK in .env."));
        Object error=session().getAttribute(PortalSession.ERROR);if(error instanceof String s){session().removeAttribute(PortalSession.ERROR);Paragraph p=new Paragraph(t(s));p.setClassName("error");action.add(p);}
        signIn.add(card,art,action);add(signIn);serviceSection(false);
        how.setId("how");how.setClassName("section");how.add(kicker("SIMPLE BY DESIGN"),new H2(t("Three steps. A new direction.")));
        Div grid=new Div();grid.addClassName("cards");
        String[][] steps={{"Verify your identity","Sign in and provide your consent."},{"Choose a service","Submit the relevant application and preferred date."},{"Track your request","View temporary demonstration requests during your sign-in session."}};
        for(int i=0;i<steps.length;i++){Div d=new Div(kicker("0"+(i+1)),new H3(t(steps[i][0])),new Paragraph(t(steps[i][1])));d.addClassName("tile");grid.add(d);}how.add(grid);add(how);
    }
    private void start(){
        try{OidcService.Transaction tx=oidc.transaction();String url=oidc.authorizationUrl(tx,locale);HttpSession s=session();s.removeAttribute(PortalSession.IDENTITY);s.setAttribute(PortalSession.TX,tx);UI.getCurrent().getPage().setLocation(url);}
        catch(Exception e){session().setAttribute(PortalSession.ERROR,"Sign-in could not be completed. Check the provider configuration and try again.");render();}
    }
    private void serviceSection(boolean logged){
        services.setId("services");services.setClassName("section");services.add(kicker("AVAILABLE SERVICES"),new H2(t(logged?"Start an application":"Where are you headed?")));
        Div grid=new Div();grid.addClassName("cards");
        String[] desc={"Start your journey with a first driving licence application.","Keep your driving privileges up to date.","Request a replacement for a lost or damaged licence.","Take the first step towards the open road."};
        VaadinIcon[] icons={VaadinIcon.CREDIT_CARD,VaadinIcon.REFRESH,VaadinIcon.COPY,VaadinIcon.BOOK};
        int i=0;for(Applications.Service s:Applications.Service.values()){
            Div tile=new Div(icons[i].create(),new H3(t(s.label)),new Paragraph(t(desc[i])));tile.addClassName("tile");
            if(logged)tile.add(new Button(t("Get started"),e->application(s)));else tile.add(link("#signin","Get started"));grid.add(tile);i++;
        }services.add(grid);add(services);
    }
    private void dashboard(){
        Map<String,Object> data=identity.profile();
        Div intro=new Div(kicker("YOUR DRIVER WORKSPACE"),new H1(t("Hello,")+" "+String.valueOf(data.getOrDefault("name",data.getOrDefault("given_name",t("Resident"))))+"."),new Paragraph(t("Manage your journey, one step at a time.")));intro.addClassName("section");add(intro);
        Div profile=new Div();profile.addClassNames("section","profile-card");Div photo=new Div();photo.addClassName("photo");
        String image="";for(ProfileConfig.Field f:config.fields())if("picture".equals(f.type())){image=ProfileConfig.picture(ProfileConfig.value(data,f));break;}
        if(!image.isEmpty()){Image img=new Image(image,t("Your profile photo"));img.setWidth("180px");photo.add(img);}else photo.add(VaadinIcon.USER.create(),new Span(t("No photo shared")));
        Div details=new Div(kicker("YOUR PERSONAL INFORMATION"),new H2(t("Driver profile")),new Paragraph(t("Details shared with your consent.")));details.addClassName("details");
        Div fields=new Div();fields.addClassName("fields");
        for(ProfileConfig.Field f:config.fields())if(!"picture".equals(f.type())){String value=ProfileConfig.value(data,f);Div field=new Div(new Span(t(f.label())),new H4(value.isBlank()?t("Not shared"):value));field.addClassName("field");fields.add(field);}details.add(fields);profile.add(photo,details);add(profile);
        serviceSection(true);
        how.setId("how");how.setClassName("section");how.add(kicker("YOUR ACTIVITY"),new H2(t("Application tracker")),new Button(t("Refresh"),e->refreshTracker()),tracker);tracker.setClassName("tracker");refreshTracker();add(how);
    }
    private boolean active(){return identity!=null&&identity==PortalSession.identity(session())&&identity.valid();}
    private void refreshTracker(){
        if(!active()){UI.getCurrent().getPage().setLocation("/");return;}tracker.removeAll();
        if(identity.requests().isEmpty()){tracker.add(new H3(t("No applications yet")),new Paragraph(t("Choose a service above to begin. Demo requests are cleared when your session ends.")));return;}
        for(Applications.Request r:identity.requests()){Div row=new Div(new H4(t(r.service().label)),new Span(t(r.category())+" · Ref "+r.id()),new Span(t("Preferred date")+": "+r.appointment()),new Span(t(r.status())));row.addClassName("request-row");tracker.add(row);}
    }
    private void application(Applications.Service service){
        if(!active()){UI.getCurrent().getPage().setLocation("/");return;}
        Dialog dialog=new Dialog();dialog.setHeaderTitle(t(service.label));dialog.setWidth("min(480px, 95vw)");
        ComboBox<String> category=new ComboBox<>(t("Vehicle category"));category.setItems(Applications.CATEGORIES);category.setItemLabelGenerator(this::t);category.setWidthFull();
        TextField reference=new TextField(t("Existing licence reference"));reference.setMaxLength(32);reference.setVisible(service.needsReference());reference.setWidthFull();
        LocalDate today=LocalDate.now(ZoneOffset.UTC);DatePicker date=new DatePicker(t("Preferred appointment date"));date.setMin(today);date.setMax(today.plusDays(90));date.setWidthFull();
        Checkbox accepted=new Checkbox(t("I understand this is a temporary demonstration request."));Paragraph error=new Paragraph();error.addClassName("error");
        VerticalLayout form=new VerticalLayout(new Paragraph(t("Demo only. Requests disappear on logout or session expiry; no real licence or appointment is issued.")),category,reference,date,accepted,error);form.setPadding(false);dialog.add(form);
        Button submit=new Button(t("Submit request"),e->{try{if(!active())throw new IllegalStateException("Your demo session has expired. Sign in again.");identity.add(Applications.create(service,category.getValue(),date.getValue(),reference.getValue(),accepted.getValue(),LocalDate.now(ZoneOffset.UTC)));dialog.close();refreshTracker();}catch(RuntimeException ex){error.setText(t(ex.getMessage()));}});submit.addClassName("gold-button");
        dialog.getFooter().add(new Button(t("Close form"),e->dialog.close()),submit);dialog.open();
    }
}