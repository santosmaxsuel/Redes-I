/*********************************************************************
* Autor............: Maxsuel Aparecido Lima Santos
* Matricula........: 202511587
* Inicio...........: 28/08/2026
* Ultima alteracao.: 29/08/2026
* Nome.............: ControllerPrincipal.java
* Funcao...........: Controlar a tela principal da simulacao.
*********************************************************************/

package controller;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import model.AplicacaoTransmissora;

public class ControllerPrincipal implements Initializable {

  @FXML
  private TextField campoMensagem;

  /*********************************************************************
  * Metodo: enviar
  * Funcao: iniciar o fluxo de transmissao da mensagem.
  * Parametros: evento = evento do clique do mouse.
  * Retorno: void.
  *********************************************************************/
  @FXML
  public void enviar(MouseEvent evento) {
    if (!campoMensagem.getText().isEmpty()) {
      String mensagem = campoMensagem.getText();
      campoMensagem.clear();

      AplicacaoTransmissora aplicacaoTransmissora = new AplicacaoTransmissora();

      aplicacaoTransmissora.aplicacaoTransmissora(mensagem);
    }
  }//fim do metodo enviar

  /*********************************************************************
  * Metodo: voltar
  * Funcao: retornar para a tela de escolha da codificacao.
  * Parametros: evento = evento do clique do mouse.
  * Retorno: void.
  *********************************************************************/
  @FXML
  public void voltar(MouseEvent evento) throws Exception {
    // TODO: carregar a tela inicial.
  }//fim do metodo voltar

  /*********************************************************************
  * Metodo: initialize
  * Funcao: inicializar os elementos da tela principal.
  * Parametros: localizacao = localizacao do FXML; recursos = recursos.
  * Retorno: void.
  *********************************************************************/
  @Override
  public void initialize(URL localizacao, ResourceBundle recursos) {
    // TODO: inicializar a tela.
  }//fim do metodo initialize

  @FXML
  public void aumentarBotao(MouseEvent evento) {
    // TODO: implementar efeito do botao.
  }

  @FXML
  public void restaurarBotao(MouseEvent evento) {
    // TODO: restaurar tamanho do botao.
  }

}//fim da classe ControllerPrincipal
