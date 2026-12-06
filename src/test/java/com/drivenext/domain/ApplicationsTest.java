package com.drivenext.domain;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;
class ApplicationsTest {
    private final LocalDate today=LocalDate.of(2026,1,1);
    @Test void createsNew(){assertEquals("DEMO",Applications.create(Applications.Service.NEW,"Passenger car",today,null,true,today).status());}
    @Test void rejectsPast(){assertThrows(IllegalArgumentException.class,()->Applications.create(Applications.Service.NEW,"Passenger car",today.minusDays(1),null,true,today));}
    @Test void rejectsAfter90Days(){assertThrows(IllegalArgumentException.class,()->Applications.create(Applications.Service.NEW,"Passenger car",today.plusDays(91),null,true,today));}
    @Test void requiresRenewalReference(){assertThrows(IllegalArgumentException.class,()->Applications.create(Applications.Service.RENEWAL,"Passenger car",today,"",true,today));}
    @Test void requiresDeclaration(){assertThrows(IllegalArgumentException.class,()->Applications.create(Applications.Service.NEW,"Passenger car",today,null,false,today));}
}