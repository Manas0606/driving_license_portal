package com.drivenext;
import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.theme.Theme;
import com.vaadin.flow.theme.lumo.Lumo;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
@SpringBootApplication
@Theme(value="drivenext",variant=Lumo.DARK)
public class DriveNextApplication implements AppShellConfigurator {
    public static void main(String[] args) { SpringApplication.run(DriveNextApplication.class, args); }
}