package br.com.josias.cliniccare;

import br.com.josias.cliniccare.usuario.Role;
import br.com.josias.cliniccare.usuario.Usuario;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

//@Test : Spring isso é um teste!!!
//@DisplayName: serve para deixar o teste com um nome mais legível
//@Nested : serve para organizar testes relacionados dentro de grupos, deixando a classe de testes mais estruturada e legível.
//assertEquals(valorEsperado, valorAtual) : espera que um resultado seja válido
//assertNotEquals(valorNaoEsperado, valorAtual) : oposto
//assertTrue() : verifica se uma condição é verdadeira
//assertFalse() : verifica se uma condição é falsa
//assertNull() : verifica se algo é null
//assertNotNull() : verifica se algo não é null
//assertThrows() : testando exceções
//assertThrows(EXCEÇÃO_QUE_ESPERAMOS_CLASSE, CÓDIGO_QUE_DEVE_LANÇAR_A_EXCEÇÃO_FUNCAO_LAMBDA)
//@BeforeEach : antes de cada teste
//@AfterEach : depois de cada teste
//@BeforeAll : executa uma vez antes de todos os testes da classe
//@AfterAll : executa uma vez depois de todos os testes da classe
//@Mock : criar um objeto falso que se comporte como um repository
//@InjectMocks : injetar os mocks na classe, por exemplo o service, dentro tem os repository
//@ExtendWith(MockitoExtension.class) : precisa colocar para funcionar os mocks
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.junit.jupiter.api.extension.ExtendWith;
//when(repository.findById(id ou any() <- qualquer um))
//        .thenReturn(Optional.of(usuario)); : when -> quando, thenReturn -> retorne isso
//verify(repository, times(1)) <- Verifique se repository.findById(id) foi chamado.
//times(1) : quantas vezes foi chamado o repository
//verifyNoInteractions(repository) : quero confirmar que não houve nenhuma interação
//ArgumentCaptor<Usuario> captor =
//        ArgumentCaptor.forClass(Usuario.class); : está criando um objeto que consegue
//                                              capturar o argumento enviado ao mock.
// verify(repository).save(captor.capture()); : verifique se o save foi chamado e capture o Usuario que foi passado para ele.
//        Usuario usuarioEnviado = captor.getValue(); : pega o objeto que foi capturado
//
//
public class MeuPrimeiroTeste {

    @Test
    void deveVerificarSeONomeDoUsuarioEstaCorreto(){
        //Arrange -> preparar
        Usuario usuario = new Usuario(UUID.randomUUID(), "josiasjt3@gmail.com", "123", Role.PACIENTE);

        //Act -> Executar
        String email = usuario.getEmail();

        //Assert -> Verificar
        assertEquals("josiasjt3@gmail.com", email);
    }
}
