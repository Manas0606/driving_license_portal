package io.drivenext.service;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;
class LicenceServiceTest{
    final LicenceService service=new LicenceService();
    final LocalDate today=LocalDate.of(2026,12,4);
    @Test void acceptsValidRequest(){assertEquals("DEMO",service.create("NEW","Passenger car",today.plusDays(1),"",true,today).status());}
    @Test void rejectsBeyond90Days(){assertThrows(IllegalArgumentException.class,()->service.create("NEW","Passenger car",today.plusDays(91),"",true,today));}
    @Test void requiresReference(){assertThrows(IllegalArgumentException.class,()->service.create("RENEWAL","Motorcycle",today,"",true,today));}
    @Test void requiresDeclaration(){assertThrows(IllegalArgumentException.class,()->service.create("NEW","Motorcycle",today,"",false,today));}
}
