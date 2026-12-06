package com.drivenext.profile;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class ProfileConfigTest {
    @Test void allowsOnlyConfiguredFields() throws Exception {var mapper=new ObjectMapper();var config=new ProfileConfig(mapper);var p=config.select(mapper.readTree("{\"name\":\"Example\",\"access_token\":\"secret\",\"address\":{\"city\":\"Test\",\"private\":\"no\"}}"));assertEquals("Example",p.get("name"));assertFalse(p.containsKey("access_token"));assertFalse(p.get("address").toString().contains("private"));}
    @Test void rejectsRemotePictures(){assertEquals("",ProfileConfig.picture("https://example.org/photo.png"));}
}