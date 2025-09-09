// Função para formatar valor como moeda brasileira (R$)
function formatarMoeda(input) {
    let valor = input.value.replace(/\D/g, "");
    valor = (parseInt(valor) / 100).toFixed(2);

    valor = valor
        .toString()
        .replace(".", ",")
        .replace(/\B(?=(\d{3})+(?!\d))/g, ".");

    input.value = valor;
}

// Função para converter texto de moeda (R$) em número float
function desformatar(valor) {
    if (!valor) return 0;
    return parseFloat(valor.replace(/\./g, "").replace(",", ".")) || 0;
}

// Função para formatar número float em moeda (R$)
function formatarMoedaNumero(num) {
    return num.toFixed(2).replace(".", ",").replace(/\B(?=(\d{3})+(?!\d))/g, ".");
}

// Atualiza o campo "Valor Financiado" com base no total, entrada e taxas
function atualizarValorFinanciado() {
    const valorTotal = desformatar(document.getElementById("valorTotal").value);
    const valorEntrada = desformatar(document.getElementById("valorEntrada").value);
    const taxasExtras = desformatar(document.getElementById("taxasExtras").value);

    const financiado = Math.max(valorTotal - valorEntrada + taxasExtras, 0);
    document.getElementById("valorFinanciado").value = formatarMoedaNumero(financiado);
}

// Aplica formatação monetária em tempo real + atualiza valor financiado
["valorTotal", "valorEntrada", "valorParcela", "taxasExtras"].forEach(id => {
    const campo = document.getElementById(id);
    campo.addEventListener("input", () => {
        formatarMoeda(campo);
        atualizarValorFinanciado();
    });
    campo.addEventListener("blur", () => {
        if (!campo.value) campo.value = "0,00";
    });
});

// Habilita/desabilita o checkbox "Parcelas Decrescentes" com base no modelo
document.getElementById("modeloCalculo").addEventListener("change", function () {
    const modelo = this.value;
    const checkbox = document.getElementById("parcelasDecrescentes");

    if (modelo === "PRICE") {
        checkbox.checked = false;
        checkbox.disabled = true;
        checkbox.closest(".form-check").classList.add("text-muted");
    } else {
        checkbox.disabled = false;
        checkbox.closest(".form-check").classList.remove("text-muted");
    }
});

// Dispara o evento de mudança no carregamento inicial (caso o valor padrão seja PRICE)
document.addEventListener("DOMContentLoaded", () => {
    document.getElementById("modeloCalculo").dispatchEvent(new Event("change"));
    atualizarValorFinanciado();
});

// Evento de envio do formulário
document.getElementById("formulario").addEventListener("submit", async function (e) {
    e.preventDefault();

    // Valor da parcela: se vazio ou 0, envia 0 para backend calcular automaticamente
    let valorParcelaRaw = document.getElementById("valorParcela").value.trim();
    let valorParcela = 0;
    if (valorParcelaRaw !== "" && valorParcelaRaw !== "0,00") {
        valorParcela = desformatar(valorParcelaRaw);
    }

    const payload = {
        valorTotal: desformatar(document.getElementById("valorTotal").value),
        valorEntrada: desformatar(document.getElementById("valorEntrada").value),
        valorParcela: valorParcela,
        qtdParcelas: parseInt(document.getElementById("qtdParcelas").value),
        taxasExtras: desformatar(document.getElementById("taxasExtras").value),
        modelo: document.getElementById("modeloCalculo").value,
        parcelasDecrescentes: document.getElementById("parcelasDecrescentes").checked
    };

    try {
        const resposta = await fetch("http://localhost:8080/api/calcularJuros", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });

        if (!resposta.ok) {
            throw new Error("Erro ao processar requisição");
        }

        const dados = await resposta.json();

        // Cria o HTML base com o resultado da taxa
        let resultadoHTML = `
            <div class="alert alert-success">
                <strong>Modelo:</strong> ${dados.modelo}<br>
                <strong>Taxa de Juros Mensal:</strong> ${(dados.taxaJurosMensal * 100).toFixed(2)}%
            </div>
        `;

        // Verifica se veio a lista de parcelas
        if (dados.parcelas && dados.parcelas.length > 0) {
            resultadoHTML += `
                <h5>Detalhamento das Parcelas</h5>
                <table class="table table-bordered table-striped">
                    <thead>
                        <tr>
                            <th>Mês</th>
                            <th>Valor da Parcela (R$)</th>
                        </tr>
                    </thead>
                    <tbody>
            `;

            dados.parcelas.forEach(parcela => {
                resultadoHTML += `
                    <tr>
                        <td>${parcela.numero}</td>
                        <td>${formatarMoedaNumero(parcela.valor)}</td>
                    </tr>
                `;
            });

            resultadoHTML += `
                    </tbody>
                </table>
            `;
        }

        document.getElementById("resultado").innerHTML = resultadoHTML;

    } catch (error) {
        document.getElementById("resultado").innerHTML = `
            <div class="alert alert-danger">
                Ocorreu um erro ao calcular os juros. Verifique os dados e tente novamente.
            </div>
        `;
        console.error("Erro:", error);
    }
});

// Evento para limpar o formulário
document.getElementById("btnLimpar").addEventListener("click", function () {
    const form = document.getElementById("formulario");
    form.reset(); // Limpa campos

    // Zera valores formatados manualmente
    document.getElementById("valorTotal").value = "0,00";
    document.getElementById("valorEntrada").value = "0,00";
    document.getElementById("valorParcela").value = "0,00";
    document.getElementById("taxasExtras").value = "0,00";
    document.getElementById("valorFinanciado").value = "0,00";

    // Reset select e checkbox manualmente
    document.getElementById("modeloCalculo").value = "TIR";
    document.getElementById("parcelasDecrescentes").checked = false;

    // Reaplica lógicas de exibição do checkbox
    document.getElementById("modeloCalculo").dispatchEvent(new Event("change"));

    // Limpa resultados
    document.getElementById("resultado").innerHTML = "";

    // Atualiza valor financiado
    atualizarValorFinanciado();

    // Foca no primeiro campo
    document.getElementById("valorTotal").focus();
});
