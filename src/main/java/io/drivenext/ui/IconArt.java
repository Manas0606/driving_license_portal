package io.drivenext.ui;
import com.vaadin.flow.component.Html;
import java.util.Map;

/** Only developer-authored SVG markup; never insert identity data as HTML. */
public final class IconArt {
    private IconArt(){}
    private static final Map<String,String> PATHS=Map.ofEntries(
        Map.entry("road","<path d='M8 3 3 21m13-18 5 18M12 3v4m0 5v3m0 4v2'/>"),
        Map.entry("arrow","<path d='M5 12h14m-7-7 7 7-7 7'/>"),
        Map.entry("shield","<path d='M12 22s8-4 8-11V5l-8-3-8 3v6c0 7 8 11 8 11Z'/><path d='m9 12 2 2 4-4'/>"),
        Map.entry("card","<rect x='2' y='5' width='20' height='14' rx='3'/><circle cx='8' cy='11' r='2'/><path d='M5 16c1-3 5-3 6 0m3-6h5m-5 4h5'/>"),
        Map.entry("refresh","<path d='M20 7v5h-5M4 17v-5h5'/><path d='M5 8a8 8 0 0 1 13-2l2 3M4 15l2 3a8 8 0 0 0 13-2'/>"),
        Map.entry("copy","<rect x='8' y='8' width='12' height='13' rx='2'/><path d='M16 8V5a2 2 0 0 0-2-2H5a2 2 0 0 0-2 2v10a2 2 0 0 0 2 2h3'/>"),
        Map.entry("book","<path d='M12 7c-3-3-6-4-10-3v15c4-1 7 0 10 2 3-2 6-3 10-2V4c-4-1-7 0-10 3Zm0 0v14'/>"),
        Map.entry("clock","<circle cx='12' cy='12' r='9'/><path d='M12 7v5l3 2'/>"),
        Map.entry("lock","<rect x='4' y='10' width='16' height='11' rx='2'/><path d='M8 10V6a4 4 0 0 1 8 0v4m-4 5v2'/>"));
    public static Html icon(String name){return new Html("<span class='inline-icon' aria-hidden='true'><svg viewBox='0 0 24 24' fill='none' stroke='currentColor' stroke-width='1.7' stroke-linecap='round' stroke-linejoin='round'>"+PATHS.getOrDefault(name,PATHS.get("card"))+"</svg></span>");}
    public static Html licence(){return new Html("""
        <div class="licence-motion" aria-hidden="true"><div class="licence-card-art"><div class="licence-art-title">DRIVING LICENCE</div><small>DRIVENEXT · DIGITAL IDENTITY</small><div class="licence-art-body"><div class="licence-art-photo"><svg viewBox="0 0 40 48"><circle cx="20" cy="14" r="9" fill="currentColor"/><path d="M5 42Q5 25 20 25T35 42" fill="currentColor"/></svg></div><div class="licence-art-lines"><i></i><i></i><i></i><i></i></div><div class="licence-art-chip"></div></div><div class="licence-art-scan"></div></div><div class="licence-art-shield">✓</div></div>
        """);}
    public static Html journey(){return new Html("""
        <svg class="royal-route" viewBox="0 0 240 190" aria-hidden="true"><g stroke="#b49c6925" stroke-width="1" fill="none"><path d="M10 20L230 140M10 65L230 185M55 0V190M112 0V190M171 0V190M10 150L230 20M0 190L240 55"/></g><path d="M30 150C45 105 106 146 112 92S171 31 210 51" fill="none" stroke="#b89b5c33" stroke-width="12"/><path d="M30 150C45 105 106 146 112 92S171 31 210 51" fill="none" stroke="#caaa6f" stroke-width="2"/><path class="royal-route-line" d="M30 150C45 105 106 146 112 92S171 31 210 51" fill="none" stroke="#ffedbc" stroke-width="3"/><circle cx="30" cy="150" r="6" fill="#d0b17b" stroke="#fff1c9"/><g class="royal-route-pin"><path d="M210 56S198 40 198 34a12 12 0 1 1 24 0C222 40 210 56 210 56Z" fill="#d1ad68"/><circle cx="210" cy="34" r="4" fill="#1c1810"/></g><g class="royal-route-car"><rect x="-11" y="-5" width="22" height="10" rx="3" fill="#f2d597" stroke="#fff0be"/><rect x="-4" y="-4" width="8" height="8" rx="1" fill="#302719"/><path d="M-10-3H-7M-10 3H-7" stroke="#ff795e" stroke-width="2"/><path d="M7-3H11M7 3H11" stroke="#fff" stroke-width="2"/></g></svg>
        """);}
}
