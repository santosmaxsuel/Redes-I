
/*********************************************************************
* Autor............: Maxsuel Aparecido Lima Santos
* Matricula........: 202511587
* Inicio...........: 28/08/2026
* Ultima alteracao.: 08/12/2026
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
  @FXML private Button botaoJanelaUmBit;
  @FXML private Button botaoGoBackN;
  @FXML private Button botaoRetransmissaoSeletiva;
  @FXML private ComboBox<String> caixaPorcentagemErro;
  @FXML private ComboBox<String> caixaProtocoloMac;
  @FXML private ComboBox<Integer> caixaConcorrentes;

  private static final String[] NOMES_MAC = {
    "ALOHA PURO", 
    "SLOTTED ALOHA", 
    "CSMA NAO-PERSISTENTE", 
    "CSMA PERSISTENTE", 
    "CSMA P-PERSISTENTE", 
    "CSMA/CD"
  };
  private static int tipoDeControleDeAcessoAoMeio = -1;
  private static int estacoesConcorrentes = 2;
  
  @FXML private Label mensagemSelecao;
  @FXML private Button botaoIniciar;
  @FXML private Button botaoSair;

  private static int tipoDeCodificacao = -1;
  private static int tipoDeEnquadramento = -1;
  private static int porcentagemDeErro = 0;
  private static int tipoDeControleDeErro = -1;
  private static int tipoDeControleDeFluxo = -1;

  /*********************************************************************
  * Metodo: selecionarCodificacao
  * Funcao: registrar a codificacao escolhida pelo usuario.
  * Parametros: evento = evento gerado pelo botao selecionado.
  * Retorno: void.
  *********************************************************************/
  @FXML
  public void selecionarCodificacao(ActionEvent evento) {
    Button botaoSelecionado = (Button) evento.getSource();

    removerSelecaoCodificacao();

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

    botaoSelecionado.getStyleClass().add("botao-opcao-selecionado");
  } // Fim do metodo selecionarCodificacao

  /*********************************************************************
  * Metodo: selecionarEnquadramento
  * Funcao: registrar o tipo de enquadramento escolhido pelo usuario.
  * Parametros: evento = evento gerado pelo botao selecionado.
  * Retorno: void.
  *********************************************************************/
  @FXML
  public void selecionarEnquadramento(ActionEvent evento) {
    Button botaoSelecionado = (Button) evento.getSource();

    removerSelecaoEnquadramento();

    if (botaoSelecionado == botaoContagemCaracteres) {
      tipoDeEnquadramento = 0;
      mensagemSelecao.setText("Contagem de Caracteres selecionada");
    }
    else if (botaoSelecionado == botaoInsercaoBytes) {
      tipoDeEnquadramento = 1;
      mensagemSelecao.setText("Insercao de Bytes selecionada");
    }
    else if (botaoSelecionado == botaoInsercaoBits) {
      tipoDeEnquadramento = 2;
      mensagemSelecao.setText("Insercao de Bits selecionada");
    }
    else if (botaoSelecionado == botaoViolacaoCamadaFisica) {
      tipoDeEnquadramento = 3;
      mensagemSelecao.setText("Violacao da Camada Fisica selecionada");
    }

    botaoSelecionado.getStyleClass().add("botao-opcao-selecionado");
  } // Fim do metodo selecionarEnquadramento

  /*********************************************************************
  * Metodo: selecionarControleDeErro
  * Funcao: registrar o tipo de controle de erro escolhido pelo usuario.
  * Parametros: evento = evento gerado pelo botao selecionado.
  * Retorno: void.
  *********************************************************************/
  @FXML
  public void selecionarControleDeErro(ActionEvent evento) {
    Button botaoSelecionado = (Button) evento.getSource();

    removerSelecaoControleDeErro();

    if (botaoSelecionado == botaoParidadePar) {
      tipoDeControleDeErro = 0;
      mensagemSelecao.setText("Bit de Paridade Par selecionado");
    }
    else if (botaoSelecionado == botaoParidadeImpar) {
      tipoDeControleDeErro = 1;
      mensagemSelecao.setText("Bit de Paridade Impar selecionado");
    }
    else if (botaoSelecionado == botaoCRC) {
      tipoDeControleDeErro = 2;
      mensagemSelecao.setText("CRC-32 selecionado");
    }
    else if (botaoSelecionado == botaoHamming) {
      tipoDeControleDeErro = 3;
      mensagemSelecao.setText("Codigo de Hamming selecionado");
    }

    botaoSelecionado.getStyleClass().add("botao-opcao-selecionado");
  } // Fim do metodo selecionarControleDeErro

  /*********************************************************************
  * Metodo: selecionarControleDeFluxo
  * Funcao: selecionar um dos tres protocolos de janela deslizante.
  * Parametros: evento = botao da tela inicial.
  * Retorno: void.
  *********************************************************************/
  @FXML
  public void selecionarControleDeFluxo(ActionEvent evento) {
    Button botaoSelecionado = (Button) evento.getSource();

    botaoJanelaUmBit.getStyleClass().remove("botao-opcao-selecionado");
    botaoGoBackN.getStyleClass().remove("botao-opcao-selecionado");
    botaoRetransmissaoSeletiva.getStyleClass().remove("botao-opcao-selecionado");

    if (botaoSelecionado == botaoJanelaUmBit) {
      tipoDeControleDeFluxo = 3;
      mensagemSelecao.setText("Janela deslizante de 1 bit selecionada");
    }
    else if (botaoSelecionado == botaoGoBackN) {
      tipoDeControleDeFluxo = 4;
      mensagemSelecao.setText("Go-Back-N selecionado (janela 4, 3 bits)");
    }
    else if (botaoSelecionado == botaoRetransmissaoSeletiva) {
      tipoDeControleDeFluxo = 5;
      mensagemSelecao.setText("Retransmissao seletiva selecionada (janela 4, 3 bits)");
    }
    
    botaoSelecionado.getStyleClass().add("botao-opcao-selecionado");
  } // Fim do metodo selecionarControleDeFluxo

  /*********************************************************************
  * Metodo: removerSelecaoCodificacao
  * Funcao: retirar o estilo de selecionado dos botoes de codificacao.
  * Parametros: nenhum.
  * Retorno: void.
  *********************************************************************/
  private void removerSelecaoCodificacao() {
    botaoBinaria.getStyleClass().remove("botao-opcao-selecionado");
    botaoManchester.getStyleClass().remove("botao-opcao-selecionado");
    botaoManchesterDiferencial.getStyleClass().remove("botao-opcao-selecionado");
  } // Fim do metodo removerSelecaoCodificacao

  /*********************************************************************
  * Metodo: removerSelecaoEnquadramento
  * Funcao: retirar o estilo de selecionado dos botoes de enquadramento.
  * Parametros: nenhum.
  * Retorno: void.
  *********************************************************************/
  private void removerSelecaoEnquadramento() {
    botaoContagemCaracteres.getStyleClass().remove("botao-opcao-selecionado");
    botaoInsercaoBytes.getStyleClass().remove("botao-opcao-selecionado");
    botaoInsercaoBits.getStyleClass().remove("botao-opcao-selecionado");
    botaoViolacaoCamadaFisica.getStyleClass().remove("botao-opcao-selecionado");
  } // Fim do metodo removerSelecaoEnquadramento

  /*********************************************************************
  * Metodo: removerSelecaoControleDeErro
  * Funcao: retirar o estilo de selecionado dos botoes de controle de erro.
  * Parametros: nenhum.
  * Retorno: void.
  *********************************************************************/
  private void removerSelecaoControleDeErro() {
    botaoParidadePar.getStyleClass().remove("botao-opcao-selecionado");
    botaoParidadeImpar.getStyleClass().remove("botao-opcao-selecionado");
    botaoCRC.getStyleClass().remove("botao-opcao-selecionado");
    botaoHamming.getStyleClass().remove("botao-opcao-selecionado");
  } // Fim do metodo removerSelecaoControleDeErro


  /*********************************************************************
  * Metodo: iniciar
  * Funcao: validar as escolhas e abrir a tela principal da simulacao.
  * Parametros: evento = evento do botao iniciar.
  * Retorno: void.
  *********************************************************************/
  @FXML
  public void iniciar(ActionEvent evento) throws Exception {
    if (tipoDeCodificacao == -1) {
      mensagemSelecao.setText("Selecione uma codificacao antes de iniciar");
      return;
    }
    if (tipoDeEnquadramento == -1) {
      mensagemSelecao.setText("Selecione um enquadramento antes de iniciar");
      return;
    }
    if (tipoDeControleDeErro == -1) {
      mensagemSelecao.setText("Selecione um controle de erro antes de iniciar");
      return;
    }
    if (tipoDeControleDeFluxo == -1) {
      mensagemSelecao.setText("Selecione um protocolo de controle de fluxo");
      return;
    }
    if (tipoDeEnquadramento == 3 && tipoDeCodificacao == 0) {
      mensagemSelecao.setText("Violacao da Camada Fisica exige Manchester ou Manchester Diferencial.");
      return;
    }

    tipoDeControleDeAcessoAoMeio = caixaProtocoloMac.getSelectionModel().getSelectedIndex();
    
    if (tipoDeControleDeAcessoAoMeio < 0) {
      mensagemSelecao.setText("Selecione um protocolo de acesso ao meio");
      return;
    }
    estacoesConcorrentes = caixaConcorrentes.getValue();
    String valorSelecionado = caixaPorcentagemErro.getValue();
    porcentagemDeErro = Integer.parseInt(valorSelecionado.replace("%", ""));

    Parent raiz = FXMLLoader.load(getClass().getResource("/view/Simulacao.fxml"));
    Scene cena = new Scene(raiz);
    Stage palco = (Stage) botaoIniciar.getScene().getWindow();

    palco.setScene(cena);
    palco.centerOnScreen();
  } // Fim do metodo iniciar

  /*********************************************************************
  * Metodo: fechar
  * Funcao: fechar a aplicacao.
  * Parametros: evento = evento do botao sair.
  * Retorno: void.
  *********************************************************************/
  @FXML
  public void fechar(ActionEvent evento) {
    Stage palco = (Stage) botaoSair.getScene().getWindow();
    palco.close();
  } // Fim do metodo fechar

  /*********************************************************************
  * Metodo: getTipoDeCodificacao
  * Funcao: retornar a codificacao escolhida pelo usuario.
  * Parametros: nenhum.
  * Retorno: tipoDeCodificacao.
  *********************************************************************/
  public static int getTipoDeCodificacao() {
    return tipoDeCodificacao;
  } // Fim do metodo getTipoDeCodificacao

  /*********************************************************************
  * Metodo: getTipoDeEnquadramento
  * Funcao: retornar o enquadramento escolhido pelo usuario.
  * Parametros: nenhum.
  * Retorno: tipoDeEnquadramento.
  *********************************************************************/
  public static int getTipoDeEnquadramento() {
    return tipoDeEnquadramento;
  } // Fim do metodo getTipoDeEnquadramento

  /*********************************************************************
  * Metodo: getPorcentagemDeErro
  * Funcao: retornar a porcentagem de erro escolhida pelo usuario.
  * Parametros: nenhum.
  * Retorno: porcentagemDeErro.
  *********************************************************************/
  public static int getPorcentagemDeErro() {
    return porcentagemDeErro;
  } // Fim do metodo getPorcentagemDeErro

  /*********************************************************************
  * Metodo: getTipoDeControleDeErro
  * Funcao: retornar o controle de erro escolhido pelo usuario.
  * Parametros: nenhum.
  * Retorno: tipoDeControleDeErro.
  *********************************************************************/
  public static int getTipoDeControleDeErro() {
    return tipoDeControleDeErro;
  } // Fim do metodo getTipoDeControleDeErro

  /*********************************************************************
  * Metodo: getTipoDeControleDeFluxo
  * Funcao: informar a selecao de controle de fluxo (3, 4 ou 5).
  * Parametros: nenhum.
  * Retorno: identificador do protocolo.
  *********************************************************************/
  public static int getTipoDeControleDeFluxo() {
    return tipoDeControleDeFluxo;
  } // Fim do metodo getTipoDeControleDeFluxo

  /*********************************************************************
  * Metodo: initialize
  * Funcao: inicializar os componentes da tela.
  * Parametros: localizacao = localizacao do arquivo FXML;
  * recursos = recursos utilizados pela interface.
  * Retorno: void.
  *********************************************************************/
  @Override
  public void initialize(URL localizacao, ResourceBundle recursos) {
    for (int porcentagem = 0; porcentagem <= 100; porcentagem += 10) {
      caixaPorcentagemErro.getItems().add(porcentagem + "%");
    }

    caixaProtocoloMac.getItems().addAll(NOMES_MAC);
    caixaProtocoloMac.getSelectionModel().select(0);
    caixaConcorrentes.getItems().addAll(0, 1, 2, 3);
    caixaConcorrentes.setValue(2);
    caixaPorcentagemErro.setValue("0%");
    porcentagemDeErro = 0;
    mensagemSelecao.setText("");
  } // Fim do metodo initialize

  /*********************************************************************
  * Metodo: getTipoDeControleDeAcessoAoMeio
  * Funcao: retornar o identificador do protocolo MAC (0 a 5).
  * Parametros: nenhum.
  * Retorno: identificador selecionado.
  *********************************************************************/
  public static int getTipoDeControleDeAcessoAoMeio() {
    return tipoDeControleDeAcessoAoMeio;
  } // Fim do metodo getTipoDeControleDeAcessoAoMeio

  /*********************************************************************
  * Metodo: getEstacoesConcorrentes
  * Funcao: retornar a quantidade de emissores de trafego simulado.
  * Parametros: nenhum.
  * Retorno: quantidade de concorrentes.
  *********************************************************************/
  public static int getEstacoesConcorrentes() {
    return estacoesConcorrentes;
  } // Fim do metodo getEstacoesConcorrentes

  /*********************************************************************
  * Metodo: getNomeMac
  * Funcao: informar o nome do protocolo MAC escolhido.
  * Parametros: nenhum.
  * Retorno: nome do protocolo.
  *********************************************************************/
  public static String getNomeMac() {
    return tipoDeControleDeAcessoAoMeio < 0 ? "NAO SELECIONADO" : NOMES_MAC[tipoDeControleDeAcessoAoMeio];
  } // Fim do metodo getNomeMac

} // Fim da classe ControllerInicial
