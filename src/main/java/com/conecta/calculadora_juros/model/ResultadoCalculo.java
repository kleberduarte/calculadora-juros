package com.conecta.calculadora_juros.model;

import java.util.List;

public class ResultadoCalculo {
    private double taxaJurosMensal;
    private List<Parcela> parcelas;

    public ResultadoCalculo(double taxaJurosMensal, List<Parcela> parcelas) {
        this.taxaJurosMensal = taxaJurosMensal;
        this.parcelas = parcelas;
    }

    public double getTaxaJurosMensal() {
        return taxaJurosMensal;
    }

    public List<Parcela> getParcelas() {
        return parcelas;
    }
}
