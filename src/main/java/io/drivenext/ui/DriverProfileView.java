package io.drivenext.ui;

import com.vaadin.flow.component.Component;
import io.drivenext.service.ProfileService;
import java.util.*;
import java.util.function.Function;
import static io.drivenext.ui.Node.*;

public class DriverProfileView extends Node {
    public DriverProfileView(Map<String,Object> profile,ProfileService profiles,Function<String,String> t) {
        super("section","identity-card driver-profile");
        attr("aria-label",t.apply("Consented identity details"));
        add(decorative("driver-profile-scene",
            decorative("driver-profile-aura driver-profile-aura-lime"),
            decorative("driver-profile-aura driver-profile-aura-violet"),
            decorative("driver-profile-grid"),
            decorative("driver-profile-lanes",n("i",""),n("i",""),n("i",""),n("i","")),
            decorative("driver-profile-sweep")));
        var fields=profiles.fields();
        String picture=profiles.picture(profile,fields);
        Component photo=picture.isBlank()?n("div","photo-placeholder",IconArt.icon("card"),txt("small","",t.apply("No photo shared"))):n("img","").attr("src",picture).attr("alt",t.apply("Your profile photo"));
        Node stripe=decorative("driver-profile-side-stripe");for(int i=0;i<12;i++)stripe.add(n("i",""));
        add(n("aside","driver-profile-side",
            n("div","driver-profile-side-label",IconArt.icon("card"),txt("span","",t.apply("Digital identity profile"))),
            n("div","driver-profile-portrait",
                decorative("driver-profile-orbit"),decorative("driver-profile-orbit driver-profile-orbit-outer"),
                n("div","driver-profile-photo-frame",photo),
                n("span","driver-profile-photo-corner corner-tl").attr("aria-hidden","true"),
                n("span","driver-profile-photo-corner corner-br").attr("aria-hidden","true")),
            n("span","driver-profile-verified",n("span","driver-profile-verified-icon",IconArt.icon("shield")),txt("span","",t.apply("Identity profile"))),stripe));
        Node heading=n("h2","",txt("span","driver-profile-heading-text",t.apply("Driver profile")),txt("span","",".").attr("aria-hidden","true"));
        Node header=n("div","driver-profile-header",n("div","",n("div","eyebrow driver-profile-eyebrow",n("i",""),txt("span","",t.apply("YOUR PERSONAL INFORMATION"))),heading,txt("p","",t.apply("Details shared with your consent."))),
            n("div","driver-profile-secure",IconArt.icon("lock"),txt("span","",t.apply("Secure digital access"))));
        Node dl=n("dl","profile-fields driver-profile-fields");
        var display=profiles.display(profile,fields);
        for(int i=0;i<display.size();i++){
            var f=display.get(i);Node field=n("div","driver-profile-field",txt("dt","",t.apply(f.label())),txt("dd","",f.value().isBlank()?t.apply("Not shared"):f.value()),n("span","driver-profile-field-line").attr("aria-hidden","true"));
            field.getStyle().set("--field-delay",Math.min(i,10)*65+"ms");dl.add(field);
        }
        add(n("div","identity-content driver-profile-content",header,dl));
    }
}
