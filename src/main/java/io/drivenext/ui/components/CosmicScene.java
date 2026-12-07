package io.drivenext.ui.components;

import io.drivenext.ui.Node;
import static io.drivenext.ui.Node.*;

/** Five decorative cinematic chapters; CSS owns the timeline, not the auth flow. */
public final class CosmicScene extends Node {
    public CosmicScene(){
        super("div","ml-cosmos ml-interstellar ml-sequence");
        attr("aria-hidden","true");
        add(solarSystem(),earthOrbit(),asteroidJourney(),waterRefuel(),landing());
        Node timeline=decorative("cinema-timeline");
        for(int i=0;i<5;i++){Node tick=decorative("cinema-tick");tick.getStyle().set("--chapter",Integer.toString(i));timeline.add(tick);}
        add(timeline,decorative("cinema-frame"),decorative("cinema-crosshair"));
    }
    private static Node image(String name){
        return n("img","").attr("src","/media/mosiland-"+name+".svg").attr("alt","").attr("draggable","false");
    }
    private static Node chapter(String key,int index,String title,String detail,Node... layers){
        Node scene=decorative("cinema-chapter cinema-"+key);
        scene.getStyle().set("--chapter",Integer.toString(index));
        scene.add(layers);
        scene.add(decorative("cinema-caption",txt("span","","MOSILAND // 0"+(index+1)+" / 05"),txt("strong","",title),txt("small","",detail)));
        return scene;
    }
    private static Node solarSystem(){
        Node system=decorative("solar-system",decorative("solar-sun"),decorative("solar-corona"));
        String[] planets={"mercury","venus","earth","mars","jupiter","saturn","uranus","neptune"};
        for(int i=0;i<planets.length;i++){
            Node path=decorative("solar-orbit solar-orbit-"+planets[i]);
            Node planet=decorative("solar-body solar-"+planets[i]);
            if(i==2)planet.add(decorative("solar-earth-craft",image("piloted-ship")));
            if(i==5)planet.add(decorative("solar-saturn-ring"));
            planet.getStyle().set("--orbit",Integer.toString(i));path.add(planet);system.add(path);
        }
        return chapter("solar",0,"SOLAR SYSTEM","Eight planets in orbital motion",system,decorative("cinema-solar-flare"));
    }
    private static Node earthOrbit(){
        return chapter("earth",1,"EARTH ORBIT","Alien pilot / orbital passage",
            decorative("cinema-earth",image("earth")),
            decorative("earth-orbit-path"),
            decorative("earth-orbiting-ship",decorative("cinema-thruster"),image("piloted-ship")),
            decorative("earth-moon"),
            decorative("cinema-beacon cinema-beacon-one"),
            decorative("cinema-beacon cinema-beacon-two"));
    }
    private static Node asteroidJourney(){
        Node field=decorative("cinema-asteroids");
        for(int i=0;i<8;i++){Node rock=decorative("cinema-rock",image("asteroid"));rock.getStyle().set("--i",Integer.toString(i));rock.getStyle().set("--x",((i*29+13)%95)+"%");rock.getStyle().set("--y",((i*37+9)%85)+"%");field.add(rock);}
        Node stars=decorative("cinema-warp-lines");
        for(int i=0;i<18;i++){Node line=decorative("cinema-warp-line");line.getStyle().set("--i",Integer.toString(i));stars.add(line);}
        return chapter("warp",2,"INTERSTELLAR TRANSIT","Asteroid field / deep-space flight",
            decorative("cinema-wormhole"),stars,field,
            decorative("cinema-warp-ship",decorative("cinema-thruster"),image("piloted-ship")));
    }
    private static Node waterRefuel(){
        return chapter("water",3,"OCEAN WORLD","Docking / energy transfer",
            decorative("cinema-ocean-world",image("ocean-world")),
            decorative("cinema-ocean-surface",decorative("cinema-wave"),decorative("cinema-wave cinema-wave-two")),
            decorative("cinema-fuel-station",image("fuel-station")),
            decorative("cinema-fuel-beam",decorative("cinema-fuel-pulse"),decorative("cinema-fuel-pulse cinema-fuel-pulse-two")),
            decorative("cinema-docking-ship",decorative("cinema-thruster"),image("piloted-ship")),
            decorative("cinema-fuel-meter",txt("span","","ENERGY TRANSFER"),decorative("cinema-fuel-track",decorative("cinema-fuel-fill"))));
    }
    private static Node landing(){
        return chapter("landing",4,"MOSILAND ARRIVAL","Low-gravity research expedition",
            decorative("cinema-landing-world",image("landing-world")),
            decorative("cinema-landing-ship",decorative("cinema-thruster"),image("piloted-ship")),
            decorative("cinema-landing-dust"),
            decorative("cinema-scientist cinema-scientist-one",image("scientist")),
            decorative("cinema-scientist cinema-scientist-two",image("scientist")),
            decorative("cinema-gateway",decorative("cinema-gateway-ring"),decorative("cinema-gateway-ring cinema-gateway-inner")));
    }
}
