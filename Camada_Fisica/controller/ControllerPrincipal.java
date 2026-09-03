/*********************************************************************
* Autor............: Maxsuel Aparecido Lima Santos
* Matricula........: 202511587
* Inicio...........: 28/08/2026
* Ultima alteracao.: 02/09/2026
* Nome.............: ControllerPrincipal.java
* Funcao...........: Controlar a tela principal da simulacao.
*********************************************************************/

package controller;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import model.AplicacaoReceptora;
import model.AplicacaoTransmissora;

public class ControllerPrincipal implements Initializable {

  @FXML
  private TextField campoMensagem;

  @FXML
  private Label codificacaoSelecionada;

  @FXML
  private Label textoMensagemTransmissor;

  @FXML
  private Label textoMensagemReceptor;

  @FXML
  private ImageView fundoMensagemTransmissor;

  @FXML
  private ImageView fundoMensagemReceptor;

  @FXML
  private ImageView botaoVoltar;

  @FXML
  private TextArea textoFluxoBits;

  public static AplicacaoReceptora aplicacaoReceptora;

  private static ControllerPrincipal instancia;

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

      textoFluxoBits.clear();
      textoMensagemTransmissor.setText(mensagem);
      fundoMensagemTransmissor.setVisible(true);
      textoMensagemTransmissor.setVisible(true);

      fundoMensagemReceptor.setVisible(false);
      textoMensagemReceptor.setVisible(false);

      AplicacaoTransmissora aplicacaoTransmissora = new AplicacaoTransmissora();
      aplicacaoTransmissora.aplicacaoTransmissora(mensagem);
    }
  } // Fim do metodo enviar

  /*********************************************************************
  * Metodo: voltar
  * Funcao: retornar para a tela de escolha da codificacao.
  * Parametros: evento = evento do clique do mouse.
  * Retorno: void.
  *********************************************************************/
  @FXML
  public void voltar(MouseEvent evento) throws Exception {
    Parent raiz = FXMLLoader.load(getClass().getResource("/view/TelaInicial.fxml"));

    Scene cena = new Scene(raiz);
    Stage palco = (Stage) botaoVoltar.getScene().getWindow();

    palco.setScene(cena);
    palco.centerOnScreen();
  } // Fim do metodo voltar

  /*********************************************************************
  * Metodo: initialize
  * Funcao: inicializar os elementos da tela principal.
  * Parametros: localizacao = localizacao do FXML; recursos = recursos.
  * Retorno: void.
  *********************************************************************/
  @Override
  public void initialize(URL localizacao, ResourceBundle recursos) {
    instancia = this;

    aplicacaoReceptora = new AplicacaoReceptora(textoMensagemReceptor, fundoMensagemReceptor);

    atualizarTextoCodificacao();
  } // Fim do metodo initialize

  /*********************************************************************
  * Metodo: atualizarFluxoDeBits
  * Funcao: mostrar na interface o fluxo bruto de bits codificado.
  * Parametros: fluxoDeBits = representacao textual do fluxo.
  * Retorno: void.
  *********************************************************************/
  public static void atualizarFluxoDeBits(String fluxoDeBits) {
    if (instancia != null) {
      instancia.textoFluxoBits.setText(fluxoDeBits);
    }
  } // Fim do metodo atualizarFluxoDeBits

  /*********************************************************************
  * Metodo: atualizarTextoCodificacao
  * Funcao: mostrar na tela a codificacao escolhida na tela inicial.
  * Parametros: nenhum.
  * Retorno: void.
  *********************************************************************/
  private void atualizarTextoCodificacao() {
    switch (ControllerInicial.getTipoDeCodificacao()) {
      case 0:
        codificacaoSelecionada.setText("BINARIA");
        break;
      case 1:
        codificacaoSelecionada.setText("MANCHESTER");
        break;
      case 2:
        codificacaoSelecionada.setText("MANCHESTER DIFERENCIAL");
        break;
      default:
        codificacaoSelecionada.setText("NAO SELECIONADA");
        break;
    }
  } // Fim do metodo atualizarTextoCodificacao

  /*********************************************************************
  * Metodo: aumentarBotao
  * Funcao: aumentar levemente o elemento quando o mouse passa sobre ele.
  * Parametros: evento = evento do mouse.
  * Retorno: void.
  *********************************************************************/
  @FXML
  public void aumentarBotao(MouseEvent evento) {
    Node botao = (Node) evento.getSource();
    botao.setScaleX(1.05);
    botao.setScaleY(1.05);
  } // Fim do metodo aumentarBotao

  /*********************************************************************
  * Metodo: restaurarBotao
  * Funcao: restaurar o tamanho original do elemento.
  * Parametros: evento = evento do mouse.
  * Retorno: void.
  *********************************************************************/
  @FXML
  public void restaurarBotao(MouseEvent evento) {
    Node botao = (Node) evento.getSource();
    botao.setScaleX(1.0);
    botao.setScaleY(1.0);
  } // Fim do metodo restaurarBotao

} // Fim da classe ControllerPrincipal
