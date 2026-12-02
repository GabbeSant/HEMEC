package com.example.mvphemec.model;

import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PostPersist;
import jakarta.persistence.Transient;
import org.springframework.data.domain.Persistable;

// Com IDs fornecidos no POST, a criação precisa emitir INSERT mesmo sob concorrência.
@MappedSuperclass
public abstract class RegistroComIdAtribuido implements Persistable<Integer> {
    @Transient
    private boolean novo = true;

    @Override
    public boolean isNew() { return novo; }

    @PostLoad
    @PostPersist
    protected void marcarPersistido() { novo = false; }
}
