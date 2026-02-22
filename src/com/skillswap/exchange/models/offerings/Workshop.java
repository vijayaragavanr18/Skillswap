package com.skillswap.exchange.models.offerings;

/**
 * A structured workshop offering with materials and agenda.
 */
public class Workshop extends SkillOffering {
    private String agenda;
    private String materialsProvided;
    private int creditCost;

    public Workshop() {
        setMaxParticipants(25);
    }

    public String getAgenda() { return agenda; }
    public void setAgenda(String agenda) { this.agenda = agenda; }

    public String getMaterialsProvided() { return materialsProvided; }
    public void setMaterialsProvided(String materialsProvided) { this.materialsProvided = materialsProvided; }

    public int getCreditCost() { return creditCost; }
    public void setCreditCost(int creditCost) { this.creditCost = creditCost; }
}
