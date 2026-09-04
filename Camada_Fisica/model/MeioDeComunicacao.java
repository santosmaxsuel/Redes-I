/*********************************************************************
* Autor............: Maxsuel Aparecido Lima Santos
* Matricula........: 202511587
* Inicio...........: 28/08/2026
* Ultima alteracao.: 04/09/2026
* Nome.............: MeioDeComunicacao.java
* Funcao...........: Simular o meio de comunicacao entre transmissor e receptor.
*********************************************************************/

package model;

import controller.ControllerPrincipal;
import javafx.application.Platform;

public class MeioDeComunicacao {

  /*********************************************************************
  * Metodo: meioDeComunicacao
  * Funcao: transferir os bits e exibir os niveis fisicos A e B.
  * Parametros: fluxoBrutoDeBits = fluxo codificado em inteiros;
  * fluxoDeBits = array contendo um bit em cada posicao;
  * fluxoDeSinais = array contendo A para alto e B para baixo.
  * Retorno: void.
  *********************************************************************/
  public void meioDeComunicacao(int[] fluxoBrutoDeBits, int[] fluxoDeBits, char[] fluxoDeSinais) {
    int[] fluxoBrutoDeBitsPontoB = new int[fluxoBrutoDeBits.length];

    ControllerPrincipal.bloquearControlesDuranteTransmissao();

    Thread transmissao = new Thread(() -> {char sinalAnterior = ' ';

      for (int i = 0; i < fluxoDeBits.length; i++) {
        int indiceDoFluxo = i / 32;
        int deslocamento = 31 - (i % 32);
        int bit = fluxoDeBits[i];

        fluxoBrutoDeBitsPontoB[indiceDoFluxo] |= bit << deslocamento;

        char sinalAtual = fluxoDeSinais[i];

        ControllerPrincipal.deslocarSinal();
        ControllerPrincipal.atualizarSinal(sinalAtual, sinalAnterior);

        sinalAnterior = sinalAtual;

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
