/*********************************************************************
* Autor............: Maxsuel Aparecido Lima Santos
* Matricula........: 202511587
* Inicio...........: 28/08/2026
* Ultima alteracao.: 28/10/2026
* Nome.............: MeioDeComunicacao.java
* Funcao...........: Simular o meio de comunicacao entre transmissor e receptor.
*********************************************************************/

package model;

import controller.ControllerInicial;
import controller.ControllerPrincipal;
import javafx.application.Platform;

import java.util.Random;

public class MeioDeComunicacao {

  private int quantidadeDeBitsValidos = -1;

  /*********************************************************************
  * Metodo: definirQuantidadeDeBitsValidos
  * Funcao: informar quantos sinais fisicos serao transmitidos.
  * Parametros: quantidadeDeBits = total de bits validos.
  * Retorno: void.
  *********************************************************************/
  public void definirQuantidadeDeBitsValidos(int quantidadeDeBits) {
    quantidadeDeBitsValidos = quantidadeDeBits;
  } // Fim do metodo definirQuantidadeDeBitsValidos

  /*********************************************************************
  * Metodo: meioDeComunicacao
  * Funcao: transmitir os bits do ponto A para o ponto B,
  *         podendo inverter cada bit conforme a porcentagem de erros.
  * Parametros: fluxoBrutoDeBits = fluxo fisico compactado.
  * Retorno: void.
  *********************************************************************/
  public void meioDeComunicacao(int[] fluxoBrutoDeBits) {
    int quantidadeDeBits = quantidadeDeBitsValidos >= 0 ? quantidadeDeBitsValidos : fluxoBrutoDeBits.length * 32;

    int[] fluxoDeBits = new int[quantidadeDeBits];

    for (int i = 0; i < quantidadeDeBits; i++) {
      fluxoDeBits[i] = (fluxoBrutoDeBits[i / 32] >>> (31 - i % 32)) & 1;
    }

    int[] fluxoBrutoDeBitsPontoB = new int[fluxoBrutoDeBits.length];
    int porcentagemDeErros = ControllerInicial.getPorcentagemDeErro();
    Random sorteador = new Random();

    ControllerPrincipal.bloquearControlesDuranteTransmissao();

    Thread transmissao = new Thread(() -> {
      char sinalAnterior = ' ';
      StringBuilder bitsRecebidos = new StringBuilder();

      for (int i = 0; i < fluxoDeBits.length; i++) {
        int indiceDoFluxo = i / 32;
        int deslocamento = 31 - (i % 32);
        int bit = fluxoDeBits[i];

        // O sorteio e feito para cada bit, e nao para cada quadro.
        if (sorteador.nextInt(100) < porcentagemDeErros) {
          bit = bit == 0 ? 1 : 0;
        }

        fluxoBrutoDeBitsPontoB[indiceDoFluxo] |= bit << deslocamento;
        bitsRecebidos.append(bit);

        char sinalAtual = bit == 1 ? 'A' : 'B';

        ControllerPrincipal.deslocarSinal();
        ControllerPrincipal.atualizarSinal(sinalAtual, sinalAnterior);

        sinalAnterior = sinalAtual;
        pausarTransmissao();
      }

      for (int i = 0; i < 8; i++) {
        ControllerPrincipal.deslocarSinal();
        pausarTransmissao();
      }

      ControllerPrincipal.atualizarQuadroRecebido(bitsRecebidos.toString());

      Platform.runLater(() -> {
        try {
          CamadaFisicaReceptora camadaFisicaReceptora = new CamadaFisicaReceptora();
          int tipoDeControleDeErro = ControllerInicial.getTipoDeControleDeErro();

          boolean verificarNoReceptor = tipoDeControleDeErro == 0 || tipoDeControleDeErro == 1 || (tipoDeControleDeErro == 2 && ControllerInicial.getTipoDeEnquadramento() != 3);

          if (verificarNoReceptor) {
            camadaFisicaReceptora.definirQuantidadeDeBitsValidos(fluxoDeBits.length);
            camadaFisicaReceptora.camadaFisicaReceptora(fluxoBrutoDeBitsPontoB);

            // O resultado vem dos algoritmos de verificacao do receptor.
            if (camadaFisicaReceptora.isErroDetectado()) {
              ControllerPrincipal.mostrarStatusProblema();
            }
            else {
              ControllerPrincipal.mostrarStatusOk();
            }
          }
          else {
            // CRC e Hamming ainda nao foram implementados.
            // Nao usar o sorteio do meio para afirmar que um erro foi detectado.
            camadaFisicaReceptora.camadaFisicaReceptora(fluxoBrutoDeBitsPontoB);
          }
        }
        finally {
          ControllerPrincipal.liberarControlesDepoisDaTransmissao();
        }
      });
    });

    transmissao.setDaemon(true);
    transmissao.start();
  } // Fim do metodo meioDeComunicacao

  /*********************************************************************
  * Metodo: pausarTransmissao
  * Funcao: aguardar o tempo definido pelo controle de velocidade.
  * Parametros: nenhum.
  * Retorno: void.
  *********************************************************************/
  private void pausarTransmissao() {
    try {
      Thread.sleep(ControllerPrincipal.getTempoEntreBits());
    }
    catch (InterruptedException excecao) {
      Thread.currentThread().interrupt();
    }
  } // Fim do metodo pausarTransmissao

} // Fim da classe MeioDeComunicacao
