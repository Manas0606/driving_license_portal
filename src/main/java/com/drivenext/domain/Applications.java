package com.drivenext.domain;
import java.time.*;
import java.util.*;
public final class Applications {
    private Applications(){}
    public enum Service { NEW("New licence"), RENEWAL("Renew licence"), REPLACEMENT("Replace licence"), LEARNER("Learner permit");
        public final String label; Service(String label){this.label=label;} public boolean needsReference(){return this==RENEWAL||this==REPLACEMENT;}
    }
    public static final List<String> CATEGORIES=List.of("Motorcycle","Passenger car","Commercial vehicle");
    public record Request(UUID id,Service service,String category,LocalDate appointment,String status) implements java.io.Serializable {}
    public static Request create(Service service,String category,LocalDate date,String reference,boolean accepted,LocalDate today){
        if(service==null||category==null||!CATEGORIES.contains(category)||!accepted)throw new IllegalArgumentException("Select a service and vehicle category and accept the declaration.");
        if(date==null||date.isBefore(today)||date.isAfter(today.plusDays(90)))throw new IllegalArgumentException("Choose an appointment within 90 days.");
        if(service.needsReference()&&(reference==null||!reference.trim().matches("[A-Za-z0-9-]{4,32}")))throw new IllegalArgumentException("Enter a valid existing licence reference.");
        return new Request(UUID.randomUUID(),service,category,date,"DEMO");
    }
}