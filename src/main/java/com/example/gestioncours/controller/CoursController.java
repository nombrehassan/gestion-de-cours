package com.example.gestioncours.controller;

import com.example.gestioncours.exception.CoursNotFoundException;
import com.example.gestioncours.model.Cours;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/cours")
public class CoursController {

    private final Map<Long, Cours> store = new ConcurrentHashMap<>();
    private final AtomicLong seq = new AtomicLong();

    @GetMapping
    public List<Cours> lister(@RequestParam(defaultValue = "0") int page,
                              @RequestParam(defaultValue = "10") int size) {
        return store.values().stream()
                .sorted(Comparator.comparing(Cours::getId))
                .skip((long) page * size)
                .limit(size)
                .toList();
    }

    @GetMapping("/{id}")
    public Cours lire(@PathVariable Long id) {
        return trouver(id);
    }

    @PostMapping
    public ResponseEntity<Cours> creer(@Valid @RequestBody Cours c) {
        c.setId(seq.incrementAndGet());
        store.put(c.getId(), c);
        return ResponseEntity.created(URI.create("/api/cours/" + c.getId())).body(c);
    }

    @PutMapping("/{id}")
    public Cours remplacer(@PathVariable Long id, @Valid @RequestBody Cours c) {
        trouver(id);
        c.setId(id);
        store.put(id, c);
        return c;
    }

    @PatchMapping(path = "/{id}", consumes = "application/json-patch+json")
    public Cours modifier(@PathVariable Long id,
                          @RequestBody List<Map<String, Object>> operations) {
        Cours existant = trouver(id);

        Cours c = new Cours();
        c.setId(id);
        c.setTitre(existant.getTitre());
        c.setEnseignant(existant.getEnseignant());
        c.setVolumeHoraire(existant.getVolumeHoraire());
        c.setActif(existant.isActif());

        for (Map<String, Object> op : operations) {
            if (!"replace".equals(op.get("op")))
                throw new IllegalArgumentException("Opération non supportée : " + op.get("op"));
            Object value = op.get("value");
            String path = String.valueOf(op.get("path"));
            switch (path) {
                case "/titre" -> c.setTitre((String) value);
                case "/enseignant" -> c.setEnseignant((String) value);
                case "/volumeHoraire" -> c.setVolumeHoraire(((Number) value).intValue());
                case "/actif" -> c.setActif((Boolean) value);
                default -> throw new IllegalArgumentException("Chemin inconnu : " + path);
            }
        }
        if (c.getVolumeHoraire() <= 0)
            throw new IllegalArgumentException("volumeHoraire doit être > 0");

        store.put(id, c);
        return c;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        trouver(id);
        store.remove(id);
    }

    private Cours trouver(Long id) {
        Cours c = store.get(id);
        if (c == null) throw new CoursNotFoundException();
        return c;
    }
}