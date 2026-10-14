package br.com.josias.cliniccare.consulta.Notificacao;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component("EMAIL")
public class EmailNotificacaoStrategy implements NotificacaoStrategy{

    @Override
    public void enviarNotificacao(String destinatario, String mensagem){
        log.info("Enviando email para {}", destinatario);
        log.info(mensagem);
    }
}
