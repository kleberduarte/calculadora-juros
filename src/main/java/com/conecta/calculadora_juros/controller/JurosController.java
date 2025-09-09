package com.conecta.calculadora_juros.controller;

import com.conecta.calculadora_juros.model.DadosEntrada;
import com.conecta.calculadora_juros.model.ResultadoCalculo;
import com.conecta.calculadora_juros.service.CalculadoraPriceService;
import com.conecta.calculadora_juros.service.CalculadoraTIRService;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class JurosController {

    @PostMapping("/calcularJuros")
    public Map<String, Object> calcularJuros(@RequestBody DadosEntrada dados) {
        ResultadoCalculo resultado;
        String modelo = dados.getModelo().toUpperCase();

        // Validação específica para PRICE
        if ("PRICE".equals(modelo) && dados.isParcelasDecrescentes()) {
            throw new IllegalArgumentException("O modelo PRICE não permite parcelas decrescentes.");
        }

        // Verifica se o valor da parcela foi informado
        double valorParcela = dados.getValorParcela();
        double financiado = dados.getValorTotal() - dados.getValorEntrada() + dados.getTaxasExtras();

        if (valorParcela <= 0) {
            double taxaMercado = obterTaxaMercadoMensal();
            valorParcela = (financiado * taxaMercado) / (1 - Math.pow(1 + taxaMercado, -dados.getQtdParcelas()));
        }

        // Seleciona o modelo de cálculo
        switch (modelo) {
            case "TIR":
                resultado = CalculadoraTIRService.calcular(
                        dados.getValorTotal(),
                        dados.getValorEntrada(),
                        valorParcela,
                        dados.getQtdParcelas(),
                        dados.getTaxasExtras(),
                        dados.isParcelasDecrescentes()
                );
                break;
            case "PRICE":
                resultado = CalculadoraPriceService.calcular(
                        dados.getValorTotal(),
                        dados.getValorEntrada(),
                        valorParcela,
                        dados.getQtdParcelas(),
                        dados.getTaxasExtras(),
                        false // PRICE não tem parcelas decrescentes
                );
                break;
            default:
                throw new IllegalArgumentException("Modelo inválido. Use TIR ou PRICE.");
        }

        // Monta a resposta
        Map<String, Object> resposta = new HashMap<>();
        resposta.put("modelo", dados.getModelo());
        resposta.put("taxaJurosMensal", resultado.getTaxaJurosMensal());
        resposta.put("parcelas", resultado.getParcelas());

        return resposta;
    }

    /**
     * Obtém a taxa de mercado atual (simulada).
     * Você pode substituir por chamada real à API do Banco Central ou outro provedor.
     */
    private double obterTaxaMercadoMensal() {
        try {
            // Simula 20% ao ano => aproximadamente 1.53% ao mês composto
            double taxaAnual = 0.20;
            return Math.pow(1 + taxaAnual, 1.0 / 12) - 1;
        } catch (Exception e) {
            // Fallback: 2% ao mês
            return 0.02;
        }
    }
}
