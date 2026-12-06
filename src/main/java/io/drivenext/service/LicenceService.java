package io.drivenext.service;
import org.springframework.stereotype.Service;
import java.time.*;
import java.util.*;

@Service
public class LicenceService {
    public record Licence(String id,String title,String description,String icon,String color) {}
    public static final List<Licence> SERVICES=List.of(
        new Licence("NEW","New licence","Start your journey with a first driving licence application.","card","cyan"),
        new Licence("RENEWAL","Renew licence","Keep your driving privileges up to date.","refresh","violet"),
        new Licence("REPLACEMENT","Replace licence","Request a replacement for a lost or damaged licence.","copy","rose"),
        new Licence("LEARNER","Learner permit","Take the first step towards the open road.","book","amber"));
    public static final List<String> CATEGORIES=List.of("Motorcycle","Passenger car","Commercial vehicle");
    public record Application(String id,String service,String category,LocalDate appointment,String status) implements java.io.Serializable {}
    public Application create(String service,String category,LocalDate appointment,String reference,boolean declaration,LocalDate today) {
        if(SERVICES.stream().noneMatch(s->s.id().equals(service))||!CATEGORIES.contains(category)||!declaration)
            throw new IllegalArgumentException("Select a service and vehicle category and accept the declaration.");
        if(appointment==null||appointment.isBefore(today)) throw new IllegalArgumentException("Select a valid future appointment date.");
        if(appointment.isAfter(today.plusDays(90))) throw new IllegalArgumentException("Choose an appointment within 90 days.");
        if(Set.of("RENEWAL","REPLACEMENT").contains(service)&&(reference==null||!reference.strip().matches("[A-Za-z0-9-]{4,32}")))
            throw new IllegalArgumentException("Enter a valid existing licence reference.");
        return new Application(UUID.randomUUID().toString(),service,category,appointment,"DEMO");
    }
}
