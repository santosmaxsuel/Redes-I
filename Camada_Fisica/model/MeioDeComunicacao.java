/*********************************************************************
* Autor............: Maxsuel Aparecido Lima Santos
* Matricula........: 202511587
* Inicio...........: 28/08/2026
* Ultima alteracao.: 29/08/2026
* Nome.............: MeioDeComunicacao.java
* Funcao...........: Simular o meio de comunicacao entre transmissor e receptor.
*********************************************************************/

package model;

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

    int indiceDoFluxo = 0;
    int deslocamento = 31;

    for (int i = 0; i < fluxoBrutoDeBitsPontoA.length * 32; i++) {
      if (i % 32 == 0 && i != 0) {
        indiceDoFluxo++;
        deslocamento = 31;
      }

      int bit = (fluxoBrutoDeBitsPontoA[indiceDoFluxo] >>> deslocamento) & 1; // Transferencia de bits

      fluxoBrutoDeBitsPontoB[indiceDoFluxo] |= bit << deslocamento;

      deslocamento--;
    }

    CamadaFisicaReceptora camadaFisicaReceptora = new CamadaFisicaReceptora();
    camadaFisicaReceptora.camadaFisicaReceptora(fluxoBrutoDeBitsPontoB);
  } // Fim do metodo meioDeComunicacao

} // Fim da classe MeioDeComunicacao
