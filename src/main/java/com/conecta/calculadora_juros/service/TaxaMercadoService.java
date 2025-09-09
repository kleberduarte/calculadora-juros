package com.conecta.calculadora_juros.service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import org.json.JSONObject;

public class TaxaMercadoService {

    public static double obterTaxaJurosMercado() {
        try {
            URL url = new URL("https://api.bcb.gov.br/dados/serie/bcdata.sgs.4189/dados/ultimos/1?formato=json");
            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod("GET");

            BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()));
            StringBuilder content = new StringBuilder();
            String line;

            while ((line = in.readLine()) != null) {
                content.append(line);
            }

            in.close();
            con.disconnect();

            // Exemplo: [{ "data":"04/09/2025", "valor":"1.05" }]
            String json = content.toString().replace("[", "").replace("]", "");
            JSONObject obj = new JSONObject(json);
            double taxa = obj.getDouble("valor") / 100.0; // Convertendo de % para decimal

            return taxa;

        } catch (Exception e) {
            e.printStackTrace();
            return 0.01; // fallback
        }
    }
}
