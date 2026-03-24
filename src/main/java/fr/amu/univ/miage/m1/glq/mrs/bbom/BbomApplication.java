package fr.amu.univ.miage.m1.glq.mrs.bbom;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Big Ball of Mud: Intentionally unmaintainable order management application
 * (now refactored into n-tier architecture for educational purposes).
 */
@SpringBootApplication
public class BbomApplication {

    public static void main(String[] args) {
        SpringApplication.run(BbomApplication.class, args);
    }
}
