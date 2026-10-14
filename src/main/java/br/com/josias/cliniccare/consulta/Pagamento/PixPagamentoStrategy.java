package br.com.josias.cliniccare.consulta.Pagamento;

import org.springframework.stereotype.Component;

@Component("PIX")
public class PixPagamentoStrategy implements PagamentoStrategy{

    @Override
    public void realizarPagamento() {
        System.out.println("Realizando pagamento com pix");
    }
}
