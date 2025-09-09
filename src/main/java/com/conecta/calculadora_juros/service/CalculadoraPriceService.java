package com.conecta.calculadora_juros.service;

import com.conecta.calculadora_juros.model.Parcela;
import com.conecta.calculadora_juros.model.ResultadoCalculo;

import java.util.ArrayList;
import java.util.List;

public class CalculadoraPriceService {

    private static final double TAXA_JUROS_MENSAL_MERCADO = 0.015; // 1,5% ao mês

    public static ResultadoCalculo calcular(double valorTotal, double entrada, double parcelaEsperada, int n, double taxasExtras, boolean decrescente) {
        double financiado = valorTotal - entrada + taxasExtras;
        double i = TAXA_JUROS_MENSAL_MERCADO;
        double precisao = 0.0000001;

        if (parcelaEsperada <= 0) {
            // Calcula o valor da parcela usando a taxa do mercado
            parcelaEsperada = (financiado * i) / (1 - Math.pow(1 + i, -n));
        } else {
            // Caso tenha valor da parcela, tenta achar taxa iterativamente
            i = 0.01; // chute inicial
            for (int iter = 0; iter < 1000; iter++) {
                double pCalculada = (financiado * i) / (1 - Math.pow(1 + i, -n));
                double erro = parcelaEsperada - pCalculada;

                if (Math.abs(erro) < precisao) {
                    break;
                }

                double pMais = (financiado * (i + 0.00001)) / (1 - Math.pow(1 + i + 0.00001, -n));
                double derivada = (pMais - pCalculada) / 0.00001;

                i = i + erro / derivada;
            }
        }

        // Gerar parcelas
        List<Parcela> parcelas = new ArrayList<>();
        for (int k = 1; k <= n; k++) {
            double valorParcela;
            if (decrescente) {
                valorParcela = parcelaEsperada - ((k - 1) * 10);
                if (valorParcela < 0) valorParcela = 0;
            } else {
                valorParcela = (financiado * i) / (1 - Math.pow(1 + i, -n));
            }
            parcelas.add(new Parcela(k, valorParcela));
        }

        return new ResultadoCalculo(i, parcelas);
    }
}
