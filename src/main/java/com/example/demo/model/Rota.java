package com.example.demo.model;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "rotas",
        uniqueConstraints = @UniqueConstraint(columnNames = {"origem", "destino"}))
public class Rota {
    //-----------------------------------------------------------------
    // Definição das propriedades da classe Rota
    //-----------------------------------------------------------------
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String origem;

    @Column(nullable = false)
    private String destino;

    private Double distanciaKm;
    private Double duracaoEstimadaHoras;
    private Boolean ativa;


    //-----------------------------------------------------------------
    //Definição do construtor e métodos getters e setters
    //-----------------------------------------------------------------
    public Rota() {
    }

    // Id da rota
    public UUID getId() {
        return id;
    }

    //Origem da rota
    public String getOrigem() {
        return origem;
    }
    public void setOrigem(String origem) {
        this.origem = origem;
    }

    //Destino da rota
    public String getDestino() {
        return destino;
    }
    public void setDestino(String destino) {
        this.destino = destino;
    }

    //Distância da rota em km
    public Double getDistanciaKm() {
        return distanciaKm;
    }
    public void setDistanciaKm(Double distanciaKm) {
        this.distanciaKm = distanciaKm;
    }

    //Duração estimada da rota em horas
    public Double getDuracaoEstimadaHoras() {
        return duracaoEstimadaHoras;
    }
    public void setDuracaoEstimadaHoras(Double duracaoEstimadaHoras) {
        this.duracaoEstimadaHoras = duracaoEstimadaHoras;
    }

    //Ativa
    public Boolean getAtiva() {
        return ativa;
    }
    public void setAtiva(Boolean ativa) {
        this.ativa = ativa;
    }
}
