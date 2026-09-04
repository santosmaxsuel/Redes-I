/*********************************************************************
* Autor............: Maxsuel Aparecido Lima Santos
* Matricula........: 202511587
* Inicio...........: 28/08/2026
* Ultima alteracao.: 03/09/2026
* Nome.............: MeioDeComunicacao.java
* Funcao...........: Simular o meio de comunicacao entre transmissor e receptor.
*********************************************************************/

package model;

import controller.ControllerPrincipal;
import javafx.application.Platform;

public class MeioDeComunicacao {

  /*********************************************************************
  * Metodo: meioDeComunicacao
  * Funcao: transferir o fluxo bruto de bits do ponto A para o ponto B.
  * Parametros: fluxoBrutoDeBits = bits recebidos da camada fisica transmissora.
  * Retorno: void.
  *********************************************************************/
  public void meioDeComunicacao(int[] fluxoBrutoDeBits) {
    int[] fluxoBrutoDeBitsPontoA = fluxoBrutoDeBits;
    int[] fluxoBrutoDeBitsPontoB = new int[fluxoBrutoDeBits.length];

    ControllerPrincipal.bloquearControlesDuranteTransmissao();

    Thread transmissao = new Thread(() -> {
      int indiceDoFluxo = 0;
      int deslocamento = 31;
      int sinalAnterior = -1;

      for (int i = 0; i < fluxoBrutoDeBitsPontoA.length * 32; i++) {
        if (i % 32 == 0 && i != 0) {
          indiceDoFluxo++;
          deslocamento = 31;
        }

        if (i % 8 == 0) {
          int proximoGrupoDeBits = (fluxoBrutoDeBitsPontoA[indiceDoFluxo] >>> (deslocamento - 7)) & 255;

          if (proximoGrupoDeBits == 0) {
            break;
          }
        }

        int bit = (fluxoBrutoDeBitsPontoA[indiceDoFluxo] >>> deslocamento) & 1;

        fluxoBrutoDeBitsPontoB[indiceDoFluxo] |= bit << deslocamento;

        ControllerPrincipal.deslocarSinal();
        ControllerPrincipal.atualizarSinal(bit, sinalAnterior);

        sinalAnterior = bit;
        deslocamento--;

        pausarTransmissao();
      }

      for (int i = 0; i < 8; i++) {
        ControllerPrincipal.deslocarSinal();
        pausarTransmissao();
      }

      Platform.runLater(() -> {
        CamadaFisicaReceptora camadaFisicaReceptora =
            new CamadaFisicaReceptora();

        camadaFisicaReceptora.camadaFisicaReceptora(
            fluxoBrutoDeBitsPontoB);

        ControllerPrincipal.liberarControlesDepoisDaTransmissao();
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
