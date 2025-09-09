package com.conecta.calculadora_juros.service;

import com.conecta.calculadora_juros.model.Parcela;
import com.conecta.calculadora_juros.model.ResultadoCalculo;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class CalculadoraTIRService {

    private static final double TAXA_MERCADO_PADRAO = 0.02; // Fallback: 2% ao mês

    public static ResultadoCalculo calcular(double valorTotal, double entrada, double parcelaPrimeira, int n, double taxasExtras, boolean decrescente) {
        double financiado = valorTotal - entrada + taxasExtras;
        double i = 0.01;  // chute inicial taxa mensal
        double precisao = 0.0000001;

        // Se parcela não foi informada, estimar com taxa do mercado (API BCB)
        if (parcelaPrimeira <= 0) {
            i = obterTaxaJurosMercado(); // taxa do mercado atual
            parcelaPrimeira = (financiado * i) / (1 - Math.pow(1 + i, -n));
            System.out.println("Valor estimado da parcela (com taxa de mercado): " + parcelaPrimeira);
        }

        // Cálculo iterativo da TIR
        for (int iter = 0; iter < 1000; iter++) {
            double amortizacao = parcelaPrimeira - financiado * i;
            double f = 0;

            for (int k = 1; k <= n; k++) {
                double saldoDevedor = financiado - amortizacao * (k - 1);
                double parcelaAtual = decrescente
                        ? amortizacao + saldoDevedor * i
                        : parcelaPrimeira;

                f += parcelaAtual / Math.pow(1 + i, k);
            }

            f -= financiado;

            // Derivada numérica
            double delta = 0.0000001;
            double fDelta = 0;
            for (int k = 1; k <= n; k++) {
                double amortizacaoDelta = parcelaPrimeira - financiado * (i + delta);
                double saldoDevedor = financiado - amortizacaoDelta * (k - 1);
                double parcelaAtualDelta = decrescente
                        ? amortizacaoDelta + saldoDevedor * (i + delta)
                        : parcelaPrimeira;

                fDelta += parcelaAtualDelta / Math.pow(1 + i + delta, k);
            }
            fDelta -= financiado;

            double df = (fDelta - f) / delta;
            double novaI = i - f / df;

            if (Math.abs(novaI - i) < precisao) {
                i = novaI;
                break;
            }

            i = novaI;
        }

        // Geração das parcelas
        double amortizacaoFinal = parcelaPrimeira - financiado * i;
        List<Parcela> parcelas = new ArrayList<>();
        for (int k = 1; k <= n; k++) {
            double saldoDevedor = financiado - amortizacaoFinal * (k - 1);
            double valorParcela = decrescente
                    ? amortizacaoFinal + saldoDevedor * i
                    : parcelaPrimeira;
            parcelas.add(new Parcela(k, valorParcela));
        }

        return new ResultadoCalculo(i, parcelas);
    }

    // 🔁 Busca taxa de juros da API do Banco Central (CDI diária ou Selic)
    private static double obterTaxaJurosMercado() {
        try {
            URL url = new URL("https://api.bcb.gov.br/dados/serie/bcdata.sgs.4189/dados/ultimos/1?formato=json"); // CDI diário
            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod("GET");

            BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()));
            StringBuilder resposta = new StringBuilder();
            String linha;
            while ((linha = in.readLine()) != null) {
                resposta.append(linha);
            }
            in.close();
            con.disconnect();

            // Ex: [{ "data":"04/09/2025", "valor":"1.05" }]
            JSONArray jsonArray = new JSONArray(resposta.toString());
            JSONObject ultimoRegistro = jsonArray.getJSONObject(0);
            double taxaAnual = ultimoRegistro.getDouble("valor"); // % ao ano

            // Conversão anual -> mensal (equivalente composto)
            double taxaMensal = Math.pow(1 + (taxaAnual / 100), 1.0 / 12.0) - 1;

            return taxaMensal;

        } catch (Exception e) {
            System.err.println("Erro ao obter taxa do mercado. Usando padrão.");
            e.printStackTrace();
            return TAXA_MERCADO_PADRAO;
        }
    }
}
