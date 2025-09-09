package com.conecta.calculadora_juros.model;

public class DadosEntrada {
    private double valorTotal;
    private double valorEntrada;
    private double valorParcela;
    private int qtdParcelas;
    private double taxasExtras;
    private String modelo;
    private boolean parcelasDecrescentes; // ✅ Nova flag

    // Getters e Setters
    public double getValorTotal() { return valorTotal; }
    public void setValorTotal(double valorTotal) { this.valorTotal = valorTotal; }

    public double getValorEntrada() { return valorEntrada; }
    public void setValorEntrada(double valorEntrada) { this.valorEntrada = valorEntrada; }

    public double getValorParcela() { return valorParcela; }
    public void setValorParcela(double valorParcela) { this.valorParcela = valorParcela; }

    public int getQtdParcelas() { return qtdParcelas; }
    public void setQtdParcelas(int qtdParcelas) { this.qtdParcelas = qtdParcelas; }

    public double getTaxasExtras() { return taxasExtras; }
    public void setTaxasExtras(double taxasExtras) { this.taxasExtras = taxasExtras; }

    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }

    public boolean isParcelasDecrescentes() {
        return parcelasDecrescentes;
    }

    public void setParcelasDecrescentes(boolean parcelasDecrescentes) {
        this.parcelasDecrescentes = parcelasDecrescentes;
    }
}
