package br.com.josias.cliniccare.consulta.Notificacao;

public interface NotificacaoStrategy {

    void enviarNotificacao(String destinatario, String mensagem);
}
