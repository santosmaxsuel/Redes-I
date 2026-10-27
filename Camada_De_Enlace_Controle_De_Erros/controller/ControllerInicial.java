/*********************************************************************
* Autor............: Maxsuel Aparecido Lima Santos
* Matricula........: 202511587
* Inicio...........: 28/08/2026
* Ultima alteracao.: 27/10/2026
* Nome.............: ControllerInicial.java
* Funcao...........: Controlar a tela de escolha da codificacao,
*                    enquadramento e porcentagem de erro.
*********************************************************************/

package controller;

import java.net.URL;
import java.util.ResourceBundle;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class ControllerInicial implements Initializable {

  @FXML private Button botaoBinaria;
  @FXML private Button botaoManchester;
  @FXML private Button botaoManchesterDiferencial;

  @FXML private Button botaoContagemCaracteres;
  @FXML private Button botaoInsercaoBytes;
  @FXML private Button botaoInsercaoBits;
  @FXML private Button botaoViolacaoCamadaFisica;

  @FXML private Button botaoParidadePar;
  @FXML private Button botaoParidadeImpar;
  @FXML private Button botaoCRC;
  @FXML private Button botaoHamming;

  @FXML private ComboBox<String> caixaPorcentagemErro;
  @FXML private Label mensagemSelecao;

  @FXML private Button botaoIniciar;
  @FXML private Button botaoSair;

  private static int tipoDeCodificacao = -1;
  private static int tipoDeEnquadramento = -1;
  private static int tipoDeControleDeErro = -1;
  private static int porcentagemDeErro = 0;

  /*********************************************************************
  * Metodo: selecionarCodificacao
  * Funcao: registrar a codificacao fisica escolhida.
  * Parametros: evento = clique no botao.
  * Retorno: void.
  *********************************************************************/
  @FXML
  public void selecionarCodificacao(ActionEvent evento) {
    botaoBinaria.getStyleClass().remove("botao-opcao-selecionado");
    botaoManchester.getStyleClass().remove("botao-opcao-selecionado");
    botaoManchesterDiferencial.getStyleClass().remove("botao-opcao-selecionado");

    Button botao = (Button) evento.getSource();

    if (botao == botaoBinaria) {
      tipoDeCodificacao = 0;
    }
    else if (botao == botaoManchester) {
      tipoDeCodificacao = 1;
    }
    else {
      tipoDeCodificacao = 2;
    }

    botao.getStyleClass().add("botao-opcao-selecionado");
  } // Fim do metodo selecionarCodificacao

  /*********************************************************************
  * Metodo: selecionarEnquadramento
  * Funcao: registrar o enquadramento escolhido.
  * Parametros: evento = clique no botao.
  * Retorno: void.
  *********************************************************************/
  @FXML
  public void selecionarEnquadramento(ActionEvent evento) {
    botaoContagemCaracteres.getStyleClass().remove("botao-opcao-selecionado");
    botaoInsercaoBytes.getStyleClass().remove("botao-opcao-selecionado");
    botaoInsercaoBits.getStyleClass().remove("botao-opcao-selecionado");
    botaoViolacaoCamadaFisica.getStyleClass().remove("botao-opcao-selecionado");

    Button botao = (Button) evento.getSource();

    if (botao == botaoContagemCaracteres) {
      tipoDeEnquadramento = 0;
    }
    else if (botao == botaoInsercaoBytes) {
      tipoDeEnquadramento = 1;
    }
    else if (botao == botaoInsercaoBits) {
      tipoDeEnquadramento = 2;
    }
    else {
      tipoDeEnquadramento = 3;
    }

    botao.getStyleClass().add("botao-opcao-selecionado");
  } // Fim do metodo selecionarEnquadramento

  /*********************************************************************
  * Metodo: selecionarControleDeErro
  * Funcao: registrar o algoritmo de controle de erro escolhido.
  * Parametros: evento = clique no botao.
  * Retorno: void.
  *********************************************************************/
  @FXML
  public void selecionarControleDeErro(ActionEvent evento) {
    botaoParidadePar.getStyleClass().remove("botao-opcao-selecionado");
    botaoParidadeImpar.getStyleClass().remove("botao-opcao-selecionado");
    botaoCRC.getStyleClass().remove("botao-opcao-selecionado");
    botaoHamming.getStyleClass().remove("botao-opcao-selecionado");

    Button botao = (Button) evento.getSource();

    if (botao == botaoParidadePar) {
      tipoDeControleDeErro = 0;
    }
    else if (botao == botaoParidadeImpar) {
      tipoDeControleDeErro = 1;
    }
    else if (botao == botaoCRC) {
      tipoDeControleDeErro = 2;
    }
    else {
      tipoDeControleDeErro = 3;
    }

    botao.getStyleClass().add("botao-opcao-selecionado");
  } // Fim do metodo selecionarControleDeErro

  /*********************************************************************
  * Metodo: iniciar
  * Funcao: validar as escolhas e abrir a simulacao.
  * Parametros: evento = clique no botao iniciar.
  * Retorno: void.
  *********************************************************************/
  @FXML
  public void iniciar(ActionEvent evento) throws Exception {
    if (tipoDeCodificacao < 0 ||
        tipoDeEnquadramento < 0 ||
        tipoDeControleDeErro < 0) {

      mensagemSelecao.setText(
        "Selecione codificacao, enquadramento e controle de erro."
      );
      return;
    }

    if (tipoDeEnquadramento == 3 && tipoDeCodificacao == 0) {
      mensagemSelecao.setText(
        "A violacao da camada fisica requer Manchester ou Manchester Diferencial."
      );
      return;
    }

    porcentagemDeErro = Integer.parseInt(
      caixaPorcentagemErro.getValue().replace("%", "")
    );

    Parent raiz = FXMLLoader.load(
      getClass().getResource("/view/Simulacao.fxml")
    );

    Stage palco = (Stage) botaoIniciar.getScene().getWindow();
    palco.setScene(new Scene(raiz));
    palco.centerOnScreen();
  } // Fim do metodo iniciar

  /*********************************************************************
  * Metodo: fechar
  * Funcao: fechar a aplicacao.
  * Parametros: evento = clique no botao sair.
  * Retorno: void.
  *********************************************************************/
  @FXML
  public void fechar(ActionEvent evento) {
    Stage palco = (Stage) botaoSair.getScene().getWindow();
    palco.close();
  } // Fim do metodo fechar

  public static int getTipoDeCodificacao() {
    return tipoDeCodificacao;
  }

  public static int getTipoDeEnquadramento() {
    return tipoDeEnquadramento;
  }

  public static int getTipoDeControleDeErro() {
    return tipoDeControleDeErro;
  }

  public static int getPorcentagemDeErro() {
    return porcentagemDeErro;
  }

  /*********************************************************************
  * Metodo: initialize
  * Funcao: configurar os valores iniciais da interface.
  * Parametros: localizacao e recursos = dados do JavaFX.
  * Retorno: void.
  *********************************************************************/
  @Override
  public void initialize(URL localizacao, ResourceBundle recursos) {
    tipoDeCodificacao = -1;
    tipoDeEnquadramento = -1;
    tipoDeControleDeErro = -1;
    porcentagemDeErro = 0;

    for (int i = 0; i <= 100; i += 10) {
      caixaPorcentagemErro.getItems().add(i + "%");
    }

    caixaPorcentagemErro.setValue("0%");
    mensagemSelecao.setText("");
  } // Fim do metodo initialize

} // Fim da classe ControllerInicial
