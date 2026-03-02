package com.mobileid.config;

import com.mobileid.document.Claim;
import com.mobileid.enums.ClaimCategory;
import com.mobileid.enums.ClaimLevel;
import com.mobileid.enums.ClaimStatus;
import com.mobileid.enums.Priority;
import com.mobileid.repository.ClaimRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component
public class ClaimDataSeeder {

    @Autowired
    private ClaimRepository claimRepository;

    // @PostConstruct  // DISABLED: Prevent seeding default test claims on startup
    public void seedClaims() {
        if (claimRepository.count() > 0) {
            System.out.println("Claims deja existantes, seeding ignore.");
            return;
        }

        Claim claim1 = new Claim();
        claim1.setId("REC-2026-001");
        claim1.setCitizen("Karim Ben Salem");
        claim1.setEmail("karim.salem@email.tn");
        claim1.setCategory(ClaimCategory.PIN_NON_RECU);
        claim1.setLevel(ClaimLevel.LEVEL_1);
        claim1.setPriority(Priority.MOYENNE);
        claim1.setStatus(ClaimStatus.EN_ATTENTE);
        claim1.setDescription("Je n'ai pas recu mon code PIN apres 48h");
        claim1.setPhone("+216 98 765 432");
        claim1.setCin("12345678");
        claim1.setAssignedTo("operator@mobileid.tn");
        claim1.setIaConfidence(92);
        claim1.setIaSuggestedLevel("LEVEL 1");

        Claim claim2 = new Claim();
        claim2.setId("REC-2026-002");
        claim2.setCitizen("Amira Gharbi");
        claim2.setEmail("amira.gharbi@email.tn");
        claim2.setCategory(ClaimCategory.TELEPHONE_INVALIDE);
        claim2.setLevel(ClaimLevel.LEVEL_1);
        claim2.setPriority(Priority.ELEVEE);
        claim2.setStatus(ClaimStatus.EN_COURS);
        claim2.setDescription("Mon numero de telephone est marque comme invalide");
        claim2.setPhone("+216 22 123 456");
        claim2.setCin("87654321");
        claim2.setAssignedTo("operator@mobileid.tn");
        claim2.setIaConfidence(88);
        claim2.setIaSuggestedLevel("LEVEL 1");

        Claim claim3 = new Claim();
        claim3.setId("REC-2026-003");
        claim3.setCitizen("Sami Abidi");
        claim3.setEmail("sami.abidi@email.tn");
        claim3.setCategory(ClaimCategory.PROBLEME_TECHNIQUE);
        claim3.setLevel(ClaimLevel.LEVEL_2);
        claim3.setPriority(Priority.URGENT);
        claim3.setStatus(ClaimStatus.EN_COURS);
        claim3.setDescription("Erreur systeme lors de la validation de mon identite");
        claim3.setPhone("+216 50 987 654");
        claim3.setCin("11223344");
        claim3.setAssignedDeveloper("developer@mobileid.tn");
        claim3.setIaConfidence(95);
        claim3.setIaSuggestedLevel("LEVEL 2");

        Claim claim4 = new Claim();
        claim4.setId("REC-2026-004");
        claim4.setCitizen("Leila Mansour");
        claim4.setEmail("leila.mansour@email.tn");
        claim4.setCategory(ClaimCategory.COMPTE_BLOQUE);
        claim4.setLevel(ClaimLevel.LEVEL_3);
        claim4.setPriority(Priority.URGENT);
        claim4.setStatus(ClaimStatus.EN_ATTENTE);
        claim4.setDescription("Compte bloque suite a plusieurs tentatives echouees");
        claim4.setPhone("+216 24 555 888");
        claim4.setCin("99887766");
        claim4.setAssignedDeveloper("developer@mobileid.tn");
        claim4.setIaConfidence(97);
        claim4.setIaSuggestedLevel("LEVEL 3");

        Claim claim5 = new Claim();
        claim5.setId("REC-2026-005");
        claim5.setCitizen("Youssef Triki");
        claim5.setEmail("youssef.triki@email.tn");
        claim5.setCategory(ClaimCategory.INFORMATIONS_ERRONEES);
        claim5.setLevel(ClaimLevel.LEVEL_1);
        claim5.setPriority(Priority.FAIBLE);
        claim5.setStatus(ClaimStatus.EN_ATTENTE);
        claim5.setDescription("Mes informations personnelles ne correspondent pas");
        claim5.setPhone("+216 26 333 777");
        claim5.setCin("55443322");
        claim5.setIaConfidence(85);
        claim5.setIaSuggestedLevel("LEVEL 1");

        Claim claim6 = new Claim();
        claim6.setId("REC-2026-006");
        claim6.setCitizen("Nadia Bouaziz");
        claim6.setEmail("nadia.bouaziz@email.tn");
        claim6.setCategory(ClaimCategory.PIN_NON_RECU);
        claim6.setLevel(ClaimLevel.LEVEL_1);
        claim6.setPriority(Priority.MOYENNE);
        claim6.setStatus(ClaimStatus.RESOLU);
        claim6.setDescription("Code PIN non recu par SMS");
        claim6.setPhone("+216 29 444 111");
        claim6.setCin("66778899");
        claim6.setResolution("PIN renvoye avec succes");
        claim6.setIaConfidence(90);
        claim6.setIaSuggestedLevel("LEVEL 1");

        claimRepository.saveAll(Arrays.asList(claim1, claim2, claim3, claim4, claim5, claim6));

        System.out.println("6 reclamations de test creees avec succes");
    }
}
