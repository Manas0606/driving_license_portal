package com.drivenext.profile;
import com.fasterxml.jackson.databind.*;
import org.springframework.stereotype.Component;
import org.springframework.core.io.ClassPathResource;
import java.nio.file.*;
import java.util.*;
import java.io.*;
@Component
public class ProfileConfig {
    public record Field(String claim,String label,boolean essential,Boolean request,List<String> aliases,String type) {
        public List<String> keys(){List<String> k=new ArrayList<>();k.add(claim);if(aliases!=null)k.addAll(aliases);return k;}
    }
    private static final Set<String> BLOCKED=Set.of("__proto__","constructor","prototype","access_token","id_token","refresh_token","client_assertion","code","state","nonce","sub","iss","aud","exp","iat","nbf","jti","sid","at_hash","c_hash","verified_claims");
    private static final List<String> ADDRESS=List.of("formatted","street_address","addressLine1","addressLine2","addressLine3","locality","city","province","region","postalCode","postal_code","country");
    private final ObjectMapper mapper;
    public ProfileConfig(ObjectMapper mapper){this.mapper=mapper;}
    public static boolean allowed(String k){return k!=null&&k.matches("[A-Za-z][A-Za-z0-9_.:#-]{0,100}")&&!BLOCKED.contains(k);}
    public List<Field> fields(){
        Path path=Path.of("config/profile-config.json");
        try(InputStream in=Files.exists(path)?Files.newInputStream(path):new ClassPathResource("config/profile-config.json").getInputStream()){
            JsonNode a=mapper.readTree(in).path("fields");if(!a.isArray()||a.size()>80)throw new IllegalArgumentException("Invalid profile fields");
            List<Field> fields=new ArrayList<>();Set<String> seen=new HashSet<>();
            for(JsonNode n:a){Field f=mapper.treeToValue(n,Field.class);if(!allowed(f.claim())||!seen.add(f.claim())||f.label()==null||f.label().isBlank()||f.label().length()>160||!f.keys().stream().allMatch(ProfileConfig::allowed)||(f.type()!=null&&!Set.of("text","address","picture").contains(f.type())))throw new IllegalArgumentException("Invalid profile field");fields.add(f);}
            return fields;
        }catch(IOException e){throw new IllegalStateException("Cannot load profile configuration",e);}
    }
    public Map<String,Object> claims(){Map<String,Object> c=new LinkedHashMap<>();for(Field f:fields())if(!Boolean.FALSE.equals(f.request()))c.put(f.claim(),Map.of("essential",f.essential()));return Map.of("userinfo",c,"id_token",Map.of());}
    public Map<String,Object> select(JsonNode info){
        Map<String,JsonNode> values=new HashMap<>();info.fields().forEachRemaining(e->values.put(e.getKey(),e.getValue()));
        for(JsonNode entry:info.path("verified_claims"))entry.path("claims").fields().forEachRemaining(e->{if(allowed(e.getKey())&&!e.getValue().isNull())values.put(e.getKey(),e.getValue());});
        Map<String,Object> result=new LinkedHashMap<>();
        for(Field f:fields())for(String k:f.keys()){
            JsonNode v=values.get(k);if(v==null||v.isNull())continue;
            if("address".equals(f.type())&&v.isObject()){Map<String,String> address=new LinkedHashMap<>();for(String a:ADDRESS)if(v.path(a).isTextual()&&v.path(a).asText().length()<=4096)address.put(a,v.path(a).asText());result.put(k,address);}
            else if(v.isTextual()&&v.asText().length()<=("picture".equals(f.type())?3500000:"address".equals(f.type())?8192:4096))result.put(k,v.asText());
            else if(!"picture".equals(f.type())&&!"address".equals(f.type())&&!k.endsWith("_verified")){
                if(v.isNumber()||v.isBoolean())result.put(k,v.asText());
                else if(v.isArray()&&v.size()<=50){List<String> list=new ArrayList<>();boolean ok=true;for(JsonNode item:v){if(!item.isTextual()||item.asText().length()>4096){ok=false;break;}list.add(item.asText());}if(ok)result.put(k,String.join(", ",list));}
            }
        }return result;
    }
    public static String value(Map<String,Object> data,Field f){
        for(String k:f.keys()){Object v=data.get(k);if(v instanceof String s&&!s.isBlank())return s;
            if("address".equals(f.type())&&v instanceof Map<?,?> m){Object formatted=m.get("formatted");if(formatted instanceof String s&&!s.isBlank())return s;Set<String> parts=new LinkedHashSet<>();for(String a:ADDRESS){Object o=m.get(a);if(o instanceof String s&&!s.isBlank())parts.add(s);}if(!parts.isEmpty())return String.join(", ",parts);}
        }return "";
    }
    public static String picture(String v){
        if(v.matches("(?i)^data:image/(jpeg|jpg|png|webp|gif);base64,[A-Za-z0-9+/=\\r\\n]+$"))return v;
        if(v.matches("^/9j/[A-Za-z0-9+/=]+$"))return "data:image/jpeg;base64,"+v;
        if(v.matches("^iVBORw0KGgo[A-Za-z0-9+/=]+$"))return "data:image/png;base64,"+v;
        return "";
    }
}