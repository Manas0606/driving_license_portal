package com.drivenext.ui;
import com.fasterxml.jackson.databind.*;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import java.util.*;
import java.io.*;
@Component
public class Translations {
    public static final Map<String,String> LANGUAGES;
    static {Map<String,String> m=new LinkedHashMap<>();m.put("en","English");m.put("hi","हिंदी");m.put("ar","عربى");m.put("km","ខ្មែរ");m.put("kn","ಕನ್ನಡ");m.put("ta","தமிழ்");LANGUAGES=Collections.unmodifiableMap(m);}
    private final Map<String,JsonNode> data=new HashMap<>();
    public Translations(ObjectMapper mapper){for(String code:LANGUAGES.keySet())try(InputStream in=new ClassPathResource("locales/"+code+".json").getInputStream()){data.put(code,mapper.readTree(in));}catch(IOException e){throw new IllegalStateException("Cannot load language "+code,e);}}
    public String get(String code,String key){JsonNode n=data.getOrDefault(code,data.get("en"));String value=n.path(key).asText("");return value.isBlank()?data.get("en").path(key).asText(key):value;}
}