/*********************************************************************
* Autor............: Maxsuel Aparecido Lima Santos
* Matricula........: 202511587
* Inicio...........: 28/08/2026
* Ultima alteracao.: 04/09/2026
* Nome.............: ControllerInicial.java
* Funcao...........: Controlar a tela de escolha da codificacao.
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
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

public class ControllerInicial implements Initializable {

  @FXML
  private ImageView botaoBinaria;

  @FXML
  private ImageView botaoManchester;

  @FXML
  private ImageView botaoManchesterDiferencial;

  @FXML
  private ImageView botaoIniciar;

  @FXML
  private ImageView botaoSair;

  @FXML
  private Label mensagemSelecao;

  private static int tipoDeCodificacao = -1;

  /*********************************************************************
  * Metodo: selecionarCodificacao
  * Funcao: registrar a codificacao escolhida pelo usuario.
  * Parametros: evento = evento do clique do mouse.
  * Retorno: void.
  *********************************************************************/
  @FXML
  public void selecionarCodificacao(MouseEvent evento) {
    ImageView botaoSelecionado = (ImageView) evento.getSource();

    botaoBinaria.setOpacity(0.60);
    botaoManchester.setOpacity(0.60);
    botaoManchesterDiferencial.setOpacity(0.60);

    if (botaoSelecionado == botaoBinaria) {
      tipoDeCodificacao = 0;
      mensagemSelecao.setText("Codificacao Binaria selecionada");
    }
    else if (botaoSelecionado == botaoManchester) {
      tipoDeCodificacao = 1;
      mensagemSelecao.setText("Codificacao Manchester selecionada");
    }
    else if (botaoSelecionado == botaoManchesterDiferencial) {
      tipoDeCodificacao = 2;
      mensagemSelecao.setText("Codificacao Manchester Diferencial selecionada");
    }

    botaoSelecionado.setOpacity(1.0);
  } // Fim do metodo selecionarCodificacao

  /*********************************************************************
  * Metodo: iniciar
  * Funcao: abrir a tela principal da simulacao.
  * Parametros: evento = evento do clique do mouse.
  * Retorno: void.
  *********************************************************************/
  @FXML
  public void iniciar(MouseEvent evento) throws Exception {
    if (tipoDeCodificacao == -1) {
      mensagemSelecao.setText("Selecione uma codificacao antes de iniciar");
      return;
    }

    Parent raiz = FXMLLoader.load(getClass().getResource("/view/Simulacao.fxml"));
    Scene cena = new Scene(raiz);
    Stage palco = (Stage) botaoIniciar.getScene().getWindow();

    palco.setScene(cena);
    palco.centerOnScreen();
  } // Fim do metodo iniciar

  /*********************************************************************
  * Metodo: fechar
  * Funcao: fechar a aplicacao.
  * Parametros: evento = evento do clique do mouse.
  * Retorno: void.
  *********************************************************************/
  @FXML
  public void fechar(MouseEvent evento) {
    Stage palco = (Stage) botaoSair.getScene().getWindow();
    palco.close();
  } // Fim do metodo fechar

  /*********************************************************************
  * Metodo: getTipoDeCodificacao
  * Funcao: retornar a codificacao escolhida pelo usuario.
  * Parametros: nenhum.
  * Retorno: tipoDeCodificacao = codigo da codificacao escolhida.
  *********************************************************************/
  public static int getTipoDeCodificacao() {
    return tipoDeCodificacao;
  } // Fim do metodo getTipoDeCodificacao

  /*********************************************************************
  * Metodo: initialize
  * Funcao: inicializar os elementos da tela inicial.
  * Parametros: localizacao = localizacao do FXML;
  * recursos = recursos utilizados pela interface.
  * Retorno: void.
  *********************************************************************/
  @Override
  public void initialize(URL localizacao, ResourceBundle recursos) {
    botaoBinaria.setOpacity(1.0);
    botaoManchester.setOpacity(1.0);
    botaoManchesterDiferencial.setOpacity(1.0);
  } // Fim do metodo initialize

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

} // Fim da classe ControllerInicial
