package com.conecta.calculadora_juros.model;

public class Parcela {
    private int numero;
    private double valor;

    public Parcela(int numero, double valor) {
        this.numero = numero;
        this.valor = valor;
    }

    public int getNumero() {
        return numero;
    }

    public double getValor() {
        return valor;
    }
}
