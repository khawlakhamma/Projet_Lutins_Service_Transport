package org.example.projet_lutins_service_transport.entite;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

/** Zone geographique desservie par un traineau (AF, EU, AM, AS, OC). Peut etre bloquee. */
@Entity
public class Zone {

    @Id
    private String code;

    private boolean bloquee;

    protected Zone() {
        // requis par JPA
    }

    public Zone(String code) {
        this.code = code;
        this.bloquee = false;
    }

    public String getCode() {
        return code;
    }

    public boolean isBloquee() {
        return bloquee;
    }

    public void bloquer() {
        this.bloquee = true;
    }

    public void debloquer() {
        this.bloquee = false;
    }
}
