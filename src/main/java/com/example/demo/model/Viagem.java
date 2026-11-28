package com.example.demo.model;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "viagens")
public class Viagem {
    //-----------------------------------------------------------------
    // Definição das propriedades da classe Viagem
    //-----------------------------------------------------------------
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Double cargaKg;
    private LocalDateTime dataSaida;
    private LocalDateTime dataChegadaPrevista;

    // Chegada real: só é preenchida quando a viagem é concluída.
    private LocalDateTime dataChegada;

    @Enumerated(EnumType.STRING)
    private StatusViagem status;

    // Relacionamentos N:1 (uma rota, um veículo e um motorista podem ter várias viagens)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "rota_id", nullable = false)
    private Rota rota;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "veiculo_id", nullable = false)
    private Veiculo veiculo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "motorista_id", nullable = false)
    private Motorista motorista;


    //-----------------------------------------------------------------
    //Definição do construtor e métodos getters e setters
    //-----------------------------------------------------------------
    public Viagem() {
    }

    // Id da viagem
    public Long getId() {
        return id;
    }

    //Carga transportada em kg
    public Double getCargaKg() {
        return cargaKg;
    }
    public void setCargaKg(Double cargaKg) {
        this.cargaKg = cargaKg;
    }

    //Data e hora de saída
    public LocalDateTime getDataSaida() {
        return dataSaida;
    }
    public void setDataSaida(LocalDateTime dataSaida) {
        this.dataSaida = dataSaida;
    }

    //Data e hora previstas para a chegada
    public LocalDateTime getDataChegadaPrevista() {
        return dataChegadaPrevista;
    }
    public void setDataChegadaPrevista(LocalDateTime dataChegadaPrevista) {
        this.dataChegadaPrevista = dataChegadaPrevista;
    }

    //Data e hora da chegada real
    public LocalDateTime getDataChegada() {
        return dataChegada;
    }
    public void setDataChegada(LocalDateTime dataChegada) {
        this.dataChegada = dataChegada;
    }

    //Status da viagem
    public StatusViagem getStatus() {
        return status;
    }
    public void setStatus(StatusViagem status) {
        this.status = status;
    }

    //Rota percorrida
    public Rota getRota() {
        return rota;
    }
    public void setRota(Rota rota) {
        this.rota = rota;
    }

    //Veículo utilizado
    public Veiculo getVeiculo() {
        return veiculo;
    }
    public void setVeiculo(Veiculo veiculo) {
        this.veiculo = veiculo;
    }

    //Motorista responsável
    public Motorista getMotorista() {
        return motorista;
    }
    public void setMotorista(Motorista motorista) {
        this.motorista = motorista;
    }
}
