package com.example.gestioncours.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public class Cours {
    private Long id;

    @NotBlank(message = "titre obligatoire")
    private String titre;

    @NotBlank(message = "enseignant obligatoire")
    private String enseignant;

    @Positive(message = "volumeHoraire doit être > 0")
    private int volumeHoraire;

    private boolean actif;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }
    public String getEnseignant() { return enseignant; }
    public void setEnseignant(String enseignant) { this.enseignant = enseignant; }
    public int getVolumeHoraire() { return volumeHoraire; }
    public void setVolumeHoraire(int volumeHoraire) { this.volumeHoraire = volumeHoraire; }
    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }
}