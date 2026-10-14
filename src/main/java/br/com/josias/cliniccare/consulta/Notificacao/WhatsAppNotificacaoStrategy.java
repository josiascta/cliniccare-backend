package br.com.josias.cliniccare.consulta.Notificacao;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component("WHATSAPP")
public class WhatsAppNotificacaoStrategy implements NotificacaoStrategy{

    @Override
    public void enviarNotificacao(String destinatario, String mensagem){
        log.info("Enviando mensagem para {}", destinatario);
        log.info(mensagem);
    }
}
