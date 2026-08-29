/*********************************************************************
* Autor............: Maxsuel Aparecido Lima Santos
* Matricula........: 202511587
* Inicio...........: 28/08/2026
* Ultima alteracao.: 28/08/2026
* Nome.............: ControllerInicial.java
* Funcao...........: Controlar a tela de escolha da codificacao.
*********************************************************************/

package controller;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.input.MouseEvent;

public class ControllerInicial implements Initializable {

  private static int tipoDeCodificacao = -1;

  /*********************************************************************
  * Metodo: selecionarCodificacao
  * Funcao: registrar a codificacao escolhida pelo usuario.
  * Parametros: evento = evento do clique do mouse.
  * Retorno: void.
  *********************************************************************/
  @FXML
  public void selecionarCodificacao(MouseEvent evento) {
    // TODO: implementar a selecao da codificacao.
  }//fim do metodo selecionarCodificacao

  /*********************************************************************
  * Metodo: iniciar
  * Funcao: abrir a tela principal da simulacao.
  * Parametros: evento = evento do clique do mouse.
  * Retorno: void.
  *********************************************************************/
  @FXML
  public void iniciar(MouseEvent evento) throws Exception {
    // TODO: carregar a tela principal.
  }//fim do metodo iniciar

  /*********************************************************************
  * Metodo: fechar
  * Funcao: fechar a aplicacao.
  * Parametros: evento = evento do clique do mouse.
  * Retorno: void.
  *********************************************************************/
  @FXML
  public void fechar(MouseEvent evento) {
    // TODO: fechar a aplicacao.
  }//fim do metodo fechar

  /*********************************************************************
  * Metodo: getTipoDeCodificacao
  * Funcao: retornar a codificacao escolhida pelo usuario.
  * Parametros: nenhum.
  * Retorno: tipoDeCodificacao = codigo da codificacao escolhida.
  *********************************************************************/
  public static int getTipoDeCodificacao() {
    return tipoDeCodificacao;
  }//fim do metodo getTipoDeCodificacao

  /*********************************************************************
  * Metodo: initialize
  * Funcao: inicializar os elementos da tela inicial.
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

}//fim da classe ControllerInicial
