/*********************************************************************
* Autor............: Maxsuel Aparecido Lima Santos
* Matricula........: 202511587
* Inicio...........: 28/08/2026
* Ultima alteracao.: 30/08/2026
* Nome.............: CamadaAplicacaoReceptora.java
* Funcao...........: Simular a camada de aplicacao receptora.
*********************************************************************/

package model;

public class CamadaAplicacaoReceptora {

  /*********************************************************************
  * Metodo: camadaAplicacaoReceptora
  * Funcao: transformar o quadro de bits na mensagem original.
  * Parametros: quadro = quadro recebido da camada fisica receptora.
  * Retorno: void.
  *********************************************************************/
  public void camadaAplicacaoReceptora(int[] quadro) {
    StringBuilder mensagem = new StringBuilder();

    int indiceQuadro = 0;
    int deslocamento = 31;
    int valorDoCaracter = 0;
    int quantidadeDeBitsDoCaracter = 0;

    for (int i = 0; i < quadro.length * 32; i++) {
      if (i % 32 == 0 && i != 0) { // 32, 64, 96, ...
        indiceQuadro++;
        deslocamento = 31;
      }

      int bit = (quadro[indiceQuadro] >>> deslocamento) & 1; // Mascara (1 em bits): 00000000 00000000 00000000 00000001 
      valorDoCaracter = (valorDoCaracter << 1) | bit;
      quantidadeDeBitsDoCaracter++;
      deslocamento--;

      // Identifica quando termina a mensagem, ate mesmo se tiver 1 byte apenas de 0s
      if (quantidadeDeBitsDoCaracter == 0) {
        break;
      }

      mensagem.append((char) valorDoCaracter);
      valorDoCaracter = 0;
      quantidadeDeBitsDoCaracter = 0;
    }

    AplicacaoReceptora aplicacaoReceptora = new AplicacaoReceptora();
    aplicacaoReceptora.aplicacaoReceptora(mensagem.toString());
  } // Fim do metodo camadaAplicacaoReceptora

} // Fim da classe CamadaAplicacaoReceptora
