/*********************************************************************
* Autor............: Maxsuel Aparecido Lima Santos
* Matricula........: 202511587
* Inicio...........: 28/08/2026
* Ultima alteracao.: 08/12/26
* Nome.............: ControllerPrincipal.java
* Funcao...........: Controlar a tela principal da simulacao.
*********************************************************************/

package controller;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import model.CanalCompartilhado;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import model.AplicacaoReceptora;
import model.AplicacaoTransmissora;
import static util.Constantes.*;

public class ControllerPrincipal implements Initializable {

  @FXML private TextField campoMensagem;

  @FXML private Button botaoEnviar;

  @FXML private Label codificacaoSelecionada;
  @FXML private Label enquadramentoSelecionado;
  @FXML private Label porcentagemErroSelecionada;
  @FXML private Label controleDeErroSelecionado;
  @FXML private Label controleDeFluxoSelecionado;
  @FXML private Label statusTransmissao;
  @FXML private Label protocoloMacSelecionado;
  @FXML private Label resumoMac;

  private final StringBuilder historicoMac = new StringBuilder();
  private int colisoesMac, tentativasMac, acessosMac, descartesMac;
  private TextArea visualHistorico;
  private Stage janelaHistoricoMac;
  
  @FXML private Label temporizadorHostA;
  @FXML private Label textoMensagemTransmissor;
  @FXML private Label textoMensagemReceptor;

  @FXML private ImageView fundoMensagemTransmissor;
  @FXML private ImageView fundoMensagemReceptor;
  @FXML private ImageView botaoVoltar;

  @FXML private TextArea textoFluxoBits;
  @FXML private TextArea textoQuadroRecebido;

  @FXML private Slider controleVelocidade;

  @FXML private ImageView sinalAlto0;
  @FXML private ImageView sinalAlto1;
  @FXML private ImageView sinalAlto2;
  @FXML private ImageView sinalAlto3;
  @FXML private ImageView sinalAlto4;
  @FXML private ImageView sinalAlto5;
  @FXML private ImageView sinalAlto6;
  @FXML private ImageView sinalAlto7;
  
  @FXML private ImageView sinalBaixo0;
  @FXML private ImageView sinalBaixo1;
  @FXML private ImageView sinalBaixo2;
  @FXML private ImageView sinalBaixo3;
  @FXML private ImageView sinalBaixo4;
  @FXML private ImageView sinalBaixo5;
  @FXML private ImageView sinalBaixo6;
  @FXML private ImageView sinalBaixo7;

  @FXML private ImageView sinalTransicao0;
  @FXML private ImageView sinalTransicao1;
  @FXML private ImageView sinalTransicao2;
  @FXML private ImageView sinalTransicao3;
  @FXML private ImageView sinalTransicao4;
  @FXML private ImageView sinalTransicao5;
  @FXML private ImageView sinalTransicao6;

  public static AplicacaoReceptora aplicacaoReceptora;

  private static ControllerPrincipal instancia;
  private static volatile long tempoEntreBits;

  private ImageView[] sinaisAlto;
  private ImageView[] sinaisBaixo;
  private ImageView[] sinaisTransicao;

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

      int quantidadeDeLinhas = (int) Math.ceil(mensagem.length() / (double) CARACTERES_POR_LINHA);

      if (quantidadeDeLinhas > MAXIMO_DE_LINHAS) {
        System.out.println("LIMITE DE CARACTERES EXCEDIDO!");
        return;
      }

      historicoMac.setLength(0);
      colisoesMac = tentativasMac = acessosMac = descartesMac = 0;
      resumoMac.setText("MAC: aguardando");

      if (visualHistorico != null) {
        visualHistorico.clear();
      }

      campoMensagem.clear();
      textoFluxoBits.clear();
      textoQuadroRecebido.clear();

      ajustarMensagemTransmissor(mensagem, quantidadeDeLinhas);

      fundoMensagemReceptor.setVisible(false);
      textoMensagemReceptor.setVisible(false);

      limparSinal();
      ocultarTemporizadorHostA();
      mostrarStatusTransmitindo();

      AplicacaoTransmissora aplicacaoTransmissora = new AplicacaoTransmissora();
      aplicacaoTransmissora.aplicacaoTransmissora(mensagem);
    }
  } // Fim do metodo enviar

  /*********************************************************************
  * Metodo: ajustarMensagemTransmissor
  * Funcao: ajustar o balao e mostrar a mensagem no transmissor.
  * Parametros: mensagem = texto enviado;
  * quantidadeDeLinhas = quantidade de linhas do balao.
  * Retorno: void.
  *********************************************************************/
  private void ajustarMensagemTransmissor(String mensagem, int quantidadeDeLinhas) {

    double altura = Math.max(ALTURA_MINIMA_MENSAGEM, (quantidadeDeLinhas * 19.0) + 6.0);

    fundoMensagemTransmissor.setFitHeight(altura);
    fundoMensagemTransmissor.setLayoutY(BASE_INFERIOR_MENSAGEM - altura);

    textoMensagemTransmissor.setLayoutY(fundoMensagemTransmissor.getLayoutY() + 7.0);
    textoMensagemTransmissor.setPrefHeight(altura - 10.0);
    textoMensagemTransmissor.setText(mensagem);

    fundoMensagemTransmissor.setVisible(true);
    textoMensagemTransmissor.setVisible(true);
  } // Fim do metodo ajustarMensagemTransmissor

  /*********************************************************************
  * Metodo: voltar
  * Funcao: retornar para a tela de escolha da codificacao.
  * Parametros: evento = evento do clique do mouse.
  * Retorno: void.
  *********************************************************************/
  @FXML
  public void voltar(MouseEvent evento) throws Exception {
    if (janelaHistoricoMac != null) {
      janelaHistoricoMac.close();
    }

    Parent raiz = FXMLLoader.load(getClass().getResource("/view/TelaInicial.fxml"));

    Scene cena = new Scene(raiz);
    Stage palco = (Stage) botaoVoltar.getScene().getWindow();

    palco.setScene(cena);
    palco.centerOnScreen();
  } // Fim do metodo voltar

  /*********************************************************************
  * Metodo: initialize
  * Funcao: inicializar os elementos da tela principal.
  * Parametros: localizacao = localizacao do FXML;
  * recursos = recursos utilizados pela interface.
  * Retorno: void.
  *********************************************************************/
  @Override
  public void initialize(URL localizacao, ResourceBundle recursos) {

    instancia = this;

    aplicacaoReceptora = new AplicacaoReceptora(textoMensagemReceptor, fundoMensagemReceptor);

    sinaisAlto = new ImageView[] {
      sinalAlto0,
      sinalAlto1,
      sinalAlto2,
      sinalAlto3,
      sinalAlto4,
      sinalAlto5,
      sinalAlto6,
      sinalAlto7
    };

    sinaisBaixo = new ImageView[] {
      sinalBaixo0,
      sinalBaixo1,
      sinalBaixo2,
      sinalBaixo3,
      sinalBaixo4,
      sinalBaixo5,
      sinalBaixo6,
      sinalBaixo7
    };

    sinaisTransicao = new ImageView[] {
      sinalTransicao0,
      sinalTransicao1,
      sinalTransicao2,
      sinalTransicao3,
      sinalTransicao4,
      sinalTransicao5,
      sinalTransicao6
    };

    protocoloMacSelecionado.setText(ControllerInicial.getNomeMac());
    resumoMac.setText("MAC: aguardando");

    atualizarTextoCodificacao();
    atualizarTextoEnquadramento();
    atualizarTextoControleDeErro();
    atualizarTextoControleDeFluxo();
    atualizarTextoPorcentagemErro();
    atualizarStatus("AGUARDANDO","status-aguardando");

    atualizarTempoEntreBits(controleVelocidade.getValue());

    controleVelocidade.valueProperty().addListener(
      (observavel, valorAnterior, valorAtual) ->
        atualizarTempoEntreBits(
          valorAtual.doubleValue()
        )
    );

    limparSinal();
    temporizadorHostA.setVisible(false);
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
  * Metodo: atualizarQuadroRecebido
  * Funcao: mostrar os bits recebidos pelo meio de comunicacao.
  * Parametros: fluxoDeBits = representacao textual dos bits recebidos.
  * Retorno: void.
  *********************************************************************/
  public static void atualizarQuadroRecebido(String fluxoDeBits) {
    if (instancia != null) {
      Platform.runLater(() -> {
        instancia.textoQuadroRecebido.setText(fluxoDeBits);
      });
    }
  } // Fim do metodo atualizarQuadroRecebido

  /*********************************************************************
  * Metodo: atualizarTempoEntreBits
  * Funcao: calcular o intervalo entre os bits a partir do slider.
  * Parametros: velocidade = valor selecionado no slider.
  * Retorno: void.
  *********************************************************************/
  private void atualizarTempoEntreBits(double velocidade) {
    tempoEntreBits = (long) ((11.0 - velocidade) * 10.0);
  } // Fim do metodo atualizarTempoEntreBits

  /*********************************************************************
  * Metodo: getTempoEntreBits
  * Funcao: informar o intervalo atual entre os bits da transmissao.
  * Parametros: nenhum.
  * Retorno: tempo em milissegundos.
  *********************************************************************/
  public static long getTempoEntreBits() {
    return tempoEntreBits;
  } // Fim do metodo getTempoEntreBits

  /*********************************************************************
  * Metodo: bloquearControlesDuranteTransmissao
  * Funcao: impedir nova transmissao ou troca de tela durante o envio.
  * Parametros: nenhum.
  * Retorno: void.
  *********************************************************************/
  public static void bloquearControlesDuranteTransmissao() {
    if (instancia != null) {
      Platform.runLater(() -> {
        instancia.botaoEnviar.setDisable(true);
        instancia.botaoVoltar.setDisable(true);
        instancia.campoMensagem.setDisable(true);
        instancia.controleVelocidade.setDisable(true);
      });
    }
  } // Fim do metodo bloquearControlesDuranteTransmissao

  /*********************************************************************
  * Metodo: liberarControlesDepoisDaTransmissao
  * Funcao: liberar os controles quando a transmissao terminar.
  * Parametros: nenhum.
  * Retorno: void.
  *********************************************************************/
  public static void liberarControlesDepoisDaTransmissao() {
    if (instancia != null) {
      Platform.runLater(() -> {
        instancia.botaoEnviar.setDisable(false);
        instancia.botaoVoltar.setDisable(false);
        instancia.campoMensagem.setDisable(false);
        instancia.controleVelocidade.setDisable(false);
      });
    }
  } // Fim do metodo liberarControlesDepoisDaTransmissao

  /*********************************************************************
  * Metodo: deslocarSinal
  * Funcao: deslocar os sinais uma posicao em direcao ao receptor.
  * Parametros: nenhum.
  * Retorno: void.
  *********************************************************************/
  public static void deslocarSinal() {
    if (instancia != null) {
      Platform.runLater(() -> {
        for (int i = 7; i > 0; i--) {
          instancia.sinaisAlto[i].setVisible(instancia.sinaisAlto[i - 1].isVisible());
          instancia.sinaisBaixo[i].setVisible(instancia.sinaisBaixo[i - 1].isVisible());
        }

        for (int i = 6; i > 0; i--) {
          instancia.sinaisTransicao[i].setVisible(instancia.sinaisTransicao[i - 1].isVisible());
        }

        instancia.sinaisAlto[0].setVisible(false);
        instancia.sinaisBaixo[0].setVisible(false);
        instancia.sinaisTransicao[0].setVisible(false);
      });
    }
  } // Fim do metodo deslocarSinal

  /*********************************************************************
  * Metodo: atualizarSinal
  * Funcao: inserir o novo nivel fisico na primeira posicao da onda.
  * Parametros: sinalAtual = A para alto ou B para baixo;
  * sinalAnterior = nivel fisico transmitido anteriormente.
  * Retorno: void.
  *********************************************************************/
  public static void atualizarSinal(char sinalAtual, char sinalAnterior) {
    if (instancia != null) {
      Platform.runLater(() -> {
        instancia.sinaisAlto[0].setVisible(sinalAtual == 'A');
        instancia.sinaisBaixo[0].setVisible(sinalAtual == 'B');
        instancia.sinaisTransicao[0].setVisible(false);

        if (sinalAnterior != ' ' && sinalAtual != sinalAnterior) {
          instancia.sinaisTransicao[0].setVisible(true);
        }
      });
    }
  } // Fim do metodo atualizarSinal

  /*********************************************************************
  * Metodo: deslocarSinalReverso
  * Funcao: deslocar a onda do Host B para o Host A (ACK).
  * Parametros: nenhum.
  * Retorno: void.
  *********************************************************************/
  public static void deslocarSinalReverso() {
    if (instancia != null) {
      Platform.runLater(() -> {
        for (int i = 0; i < 7; i++) {
          instancia.sinaisAlto[i].setVisible(instancia.sinaisAlto[i + 1].isVisible());
          instancia.sinaisBaixo[i].setVisible(instancia.sinaisBaixo[i + 1].isVisible());
        }
        for (int i = 0; i < 6; i++) {
          instancia.sinaisTransicao[i].setVisible(instancia.sinaisTransicao[i + 1].isVisible());
        }

        instancia.sinaisAlto[7].setVisible(false);
        instancia.sinaisBaixo[7].setVisible(false);
        instancia.sinaisTransicao[6].setVisible(false);
      });
    }
  } // Fim do metodo deslocarSinalReverso

  /*********************************************************************
  * Metodo: atualizarSinalReverso
  * Funcao: inserir o nivel A/B na extremidade do Host B.
  * Parametros: sinalAtual e sinalAnterior = niveis fisicos do ACK.
  * Retorno: void.
  *********************************************************************/
  public static void atualizarSinalReverso(char sinalAtual, char sinalAnterior) {
    if (instancia != null) {
      Platform.runLater(() -> {
        instancia.sinaisAlto[7].setVisible(sinalAtual == 'A');
        instancia.sinaisBaixo[7].setVisible(sinalAtual == 'B');
        instancia.sinaisTransicao[6].setVisible(sinalAnterior != ' ' && sinalAtual != sinalAnterior);
      });
    }
  } // Fim do metodo atualizarSinalReverso

  /*********************************************************************
  * Metodo: limparSinal
  * Funcao: esconder todos os sinais existentes no meio de comunicacao.
  * Parametros: nenhum.
  * Retorno: void.
  *********************************************************************/
  public static void limparSinal() {
    if (instancia != null) {
      Platform.runLater(() -> {
        for (int i = 0; i < 8; i++) {
          instancia.sinaisAlto[i].setVisible(false);
          instancia.sinaisBaixo[i].setVisible(false);
        }

        for (int i = 0; i < 7; i++) {
          instancia.sinaisTransicao[i].setVisible(false);
        }
      });
    }
  } // Fim do metodo limparSinal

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
  * Metodo: atualizarTextoEnquadramento
  * Funcao: mostrar na tela o enquadramento escolhido na tela inicial.
  * Parametros: nenhum.
  * Retorno: void.
  *********************************************************************/
  private void atualizarTextoEnquadramento() {
    switch (ControllerInicial.getTipoDeEnquadramento()) {
      case 0:
        enquadramentoSelecionado.setText("CONTAGEM DE CARACTERES");
        break;

      case 1:
        enquadramentoSelecionado.setText("INSERCAO DE BYTES");
        break;

      case 2:
        enquadramentoSelecionado.setText("INSERCAO DE BITS");
        break;

      case 3:
        enquadramentoSelecionado.setText("VIOLACAO DA CAMADA FISICA");
        break;

      default:
        enquadramentoSelecionado.setText("NAO SELECIONADO");
        break;
    }
  } // Fim do metodo atualizarTextoEnquadramento

  /*********************************************************************
  * Metodo: atualizarTextoControleDeErro
  * Funcao: mostrar na tela o controle de erro escolhido na tela inicial.
  * Parametros: nenhum.
  * Retorno: void.
  *********************************************************************/
  private void atualizarTextoControleDeErro() {
    switch (ControllerInicial.getTipoDeControleDeErro()) {
      case 0:
        controleDeErroSelecionado.setText("BIT PARIDADE PAR");
        break;
        
      case 1:
        controleDeErroSelecionado.setText("BIT PARIDADE IMPAR");
        break;
        
      case 2:
        controleDeErroSelecionado.setText("CRC-32");
        break;
          
      case 3:
        controleDeErroSelecionado.setText("HAMMING");
        break;
        
      default:
        controleDeErroSelecionado.setText("NAO SELECIONADO");
        break;
    }
  } // Fim do metodo atualizarTextoControleDeErro

  /*********************************************************************
  * Metodo: atualizarTextoControleDeFluxo
  * Funcao: mostrar na tela o controle de fluxo escolhido na tela inicial.
  * Parametros: nenhum.
  * Retorno: void.
  *********************************************************************/
  private void atualizarTextoControleDeFluxo() {
    switch (ControllerInicial.getTipoDeControleDeFluxo()) {
      case 3:
        controleDeFluxoSelecionado.setText("JANELA DE 1 BIT");
        break;
        
      case 4:
        controleDeFluxoSelecionado.setText("GO-BACK-N");
        break;
        
      case 5:
        controleDeFluxoSelecionado.setText("RETRANSMISSAO SELETIVA");
        break;
        
      default:
        controleDeFluxoSelecionado.setText("NAO SELECIONADO");
        break;
    }
  } // Fim do metodo atualizarTextoControleDeFluxo

  /*********************************************************************
  * Metodo: atualizarTextoPorcentagemErro
  * Funcao: mostrar na tela a porcentagem de erro escolhida.
  * Parametros: nenhum.
  * Retorno: void.
  *********************************************************************/
  private void atualizarTextoPorcentagemErro() {
    int porcentagem = ControllerInicial.getPorcentagemDeErro();

    porcentagemErroSelecionada.setText(
      porcentagem + "%"
    );
  } // Fim do metodo atualizarTextoPorcentagemErro

  /*********************************************************************
  * Metodo: atualizarStatus
  * Funcao: alterar o texto e o estilo visual do status da transmissao.
  * Parametros: texto = texto que sera mostrado;
  * classeCss = classe CSS que sera utilizada.
  * Retorno: void.
  *********************************************************************/
  private void atualizarStatus(String texto, String classeCss) {
    statusTransmissao.getStyleClass().remove("status-aguardando");
    statusTransmissao.getStyleClass().remove("status-transmitindo");
    statusTransmissao.getStyleClass().remove("status-ok");
    statusTransmissao.getStyleClass().remove("status-problema");
    statusTransmissao.setText(texto);
    statusTransmissao.getStyleClass().add(classeCss);
  } // Fim do metodo atualizarStatus


  /*********************************************************************
  * Metodo: mostrarStatusEtapa
  * Funcao: exibir cada fase do Stop-and-Wait na GUI existente.
  * Parametros: texto = fase; classeCss = estilo do status.
  * Retorno: void.
  *********************************************************************/
  public static void mostrarStatusEtapa(String texto, String classeCss) {
    if (instancia != null) {
      Platform.runLater(() -> instancia.atualizarStatus(texto, classeCss));
    }
  } // Fim do metodo mostrarStatusEtapa

  /*********************************************************************
  * Metodo: mostrarTemporizadorHostA
  * Funcao: atualizar a contagem regressiva do Host A.
  * Parametros: restante = milissegundos ate o timeout.
  * Retorno: void.
  *********************************************************************/
  public static void mostrarTemporizadorHostA(long restante) {
    if (instancia != null) {
      Platform.runLater(() -> {
        instancia.temporizadorHostA.setVisible(true);
        instancia.temporizadorHostA.setText(String.format(java.util.Locale.US, "TIMER A: %.1f s", restante / 1000.0));
      });
    }
  } // Fim do metodo mostrarTemporizadorHostA

  /*********************************************************************
  * Metodo: mostrarTemporizadorHostAExpirado
  * Funcao: indicar que o prazo do Go-Back-N expirou e que a janela
  *         esta aguardando o processamento da retransmissao.
  * Parametros: nenhum.
  * Retorno: void.
  *********************************************************************/
  public static void mostrarTemporizadorHostAExpirado() {
    if (instancia != null) {
      Platform.runLater(() -> {
        instancia.temporizadorHostA.setVisible(true);
        instancia.temporizadorHostA.setText("TIMER A: EXPIRADO");
      });
    }
  } // Fim do metodo mostrarTemporizadorHostAExpirado

  /*********************************************************************
  * Metodo: ocultarTemporizadorHostA
  * Funcao: esconder a contagem quando chegar o ACK ou terminar o envio.
  * Parametros: nenhum.
  * Retorno: void.
  *********************************************************************/
  public static void ocultarTemporizadorHostA() {
    if (instancia != null) {
      Platform.runLater(() -> instancia.temporizadorHostA.setVisible(false));
    }
  } // Fim do metodo ocultarTemporizadorHostA

  /*********************************************************************
  * Metodo: mostrarStatusTransmitindo
  * Funcao: informar na interface que uma transmissao esta ocorrendo.
  * Parametros: nenhum.
  * Retorno: void.
  *********************************************************************/
  public static void mostrarStatusTransmitindo() {
    if (instancia != null) {
      Platform.runLater(() -> {
        instancia.atualizarStatus(
          "TRANSMITINDO...",
          "status-transmitindo"
        );
      });
    }
  } // Fim do metodo mostrarStatusTransmitindo

  /*********************************************************************
  * Metodo: mostrarStatusOk
  * Funcao: informar que o quadro chegou sem problema.
  * Parametros: nenhum.
  * Retorno: void.
  *********************************************************************/
  public static void mostrarStatusOk() {
    if (instancia != null) {
      Platform.runLater(() -> {
        instancia.atualizarStatus(
          "OK",
          "status-ok"
        );
      });
    }
  } // Fim do metodo mostrarStatusOk

  /*********************************************************************
  * Metodo: mostrarStatusProblema
  * Funcao: informar que ocorreu problema na transmissao.
  * Parametros: nenhum.
  * Retorno: void.
  *********************************************************************/
  public static void mostrarStatusProblema() {
    if (instancia != null) {
      Platform.runLater(() -> {
        instancia.atualizarStatus(
          "PROBLEMA",
          "status-problema"
        );
      });
    }
  } // Fim do metodo mostrarStatusProblema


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

  /*********************************************************************
  * Metodo: mostrarResultadoMac
  * Funcao: atualizar os contadores e registrar as disputas pelo meio.
  * Parametros: origem = host; resultado = eventos da disputa.
  * Retorno: void.
  *********************************************************************/
  public static void mostrarResultadoMac(String origem, CanalCompartilhado.Resultado resultado) {
    ControllerPrincipal tela = instancia;

    if (tela == null) return;

    Platform.runLater(() -> {
      if (instancia != tela) return;
      tela.acessosMac++;
      tela.colisoesMac += resultado.colisoes;
      tela.tentativasMac += resultado.tentativas;

      if (!resultado.sucesso) tela.descartesMac++;

      tela.resumoMac.setText("Colisoes: " + tela.colisoesMac + " | Acessos: " + tela.acessosMac);
      tela.historicoMac.append("\n=== ").append(origem).append(" | ")
          .append(resultado.sucesso ? "ACESSO CONCLUIDO" : "DESCARTADO")
          .append(" | tentativas: ").append(resultado.tentativas)
          .append(" | ticks: ").append(resultado.ticks)
          .append(" | escutas ocupadas: ").append(resultado.escutasOcupadas)
          .append(" | adiamentos: ").append(resultado.adiamentos)
          .append(" | JAMs: ").append(resultado.jams).append(" ===\n")
          .append(resultado.historico);

      if (tela.historicoMac.length() > 80000) tela.historicoMac.delete(0, tela.historicoMac.length() - 80000);
      if (tela.visualHistorico != null) tela.visualHistorico.setText(tela.textoHistoricoMac());
    });
  } // Fim do metodo mostrarResultadoMac

  /*********************************************************************
  * Metodo: textoHistoricoMac
  * Funcao: preparar o resumo e historico de acessos ao meio.
  * Parametros: nenhum.
  * Retorno: texto da janela de eventos.
  *********************************************************************/
  private String textoHistoricoMac() {
    return ControllerInicial.getNomeMac() 
        + " | Concorrentes: " + ControllerInicial.getEstacoesConcorrentes()
        + "\nDisputas: " + acessosMac + " | Tentativas da origem: " + tentativasMac
        + " | Colisoes do canal: " + colisoesMac + " | Descartes MAC: " + descartesMac
        + "\nTempo em ticks logicos; p = 0.5 no CSMA p-persistente.\n" + historicoMac;
  } // Fim do metodo textoHistoricoMac

  /*********************************************************************
  * Metodo: abrirHistoricoMac
  * Funcao: abrir o monitor nao modal de eventos MAC.
  * Parametros: nenhum.
  * Retorno: void.
  *********************************************************************/
  @FXML public void abrirHistoricoMac() {
    if (janelaHistoricoMac != null) { 
      janelaHistoricoMac.toFront(); return; 
    }

    TextArea area = new TextArea(textoHistoricoMac());
    
    area.setEditable(false);
    area.setWrapText(true);
    area.setStyle("-fx-font-family: monospace; -fx-font-size: 12px;");
    visualHistorico = area;

    Stage janela = new Stage();

    janelaHistoricoMac = janela;
    janela.initOwner(botaoEnviar.getScene().getWindow());
    janela.setTitle("ZapMax - Monitor MAC");
    janela.setScene(new Scene(new javafx.scene.layout.StackPane(area), 720, 480));
    janela.setOnHidden(e -> { visualHistorico = null; janelaHistoricoMac = null; });
    janela.show();
  } // Fim do metodo abrirHistoricoMac

} // Fim da classe ControllerPrincipal
