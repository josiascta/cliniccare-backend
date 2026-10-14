package br.com.josias.cliniccare.consulta.Pagamento;

import org.springframework.stereotype.Component;

@Component("CARTAO")
public class CartaoPagamentoStrategy implements PagamentoStrategy{
    @Override
    public void realizarPagamento() {
        System.out.println("Realizando pagamento com cartão");
    }
}
