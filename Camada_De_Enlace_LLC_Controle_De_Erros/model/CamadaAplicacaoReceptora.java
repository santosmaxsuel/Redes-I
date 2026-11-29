/*********************************************************************
* Autor............: Maxsuel Aparecido Lima Santos
* Matricula........: 202511587
* Inicio...........: 28/08/2026
* Ultima alteracao.: 01/11/2026
* Nome.............: CamadaAplicacaoReceptora.java
* Funcao...........: Simular a camada de aplicacao receptora.
*********************************************************************/

package model;

import controller.ControllerPrincipal;

public class CamadaAplicacaoReceptora {

  /*********************************************************************
  * Metodo: camadaAplicacaoReceptora
  * Funcao: transformar o quadro de bits na mensagem original.
  * Parametros: quadro = quadro recebido da camada fisica receptora.
  * Retorno: void.
  *********************************************************************/
  public void camadaAplicacaoReceptora(int[] quadro) {
    StringBuilder mensagem = new StringBuilder();

    int indiceDoQuadro = 0;
    int deslocamento = 31;
    int valorDoCaractere = 0;
    int quantidadeDeBitsDoCaractere = 0;

    for (int i = 0; i < quadro.length * 32; i++) {
      if (i % 32 == 0 && i != 0) {
        indiceDoQuadro++;
        deslocamento = 31;
      }

      int bit = (quadro[indiceDoQuadro] >>> deslocamento) & 1;
      valorDoCaractere = (valorDoCaractere << 1) | bit;

      quantidadeDeBitsDoCaractere++;
      deslocamento--;

      if (quantidadeDeBitsDoCaractere == 8) {
        if (valorDoCaractere == 0) {
          break;
        }

        mensagem.append((char) valorDoCaractere);
        valorDoCaractere = 0;
        quantidadeDeBitsDoCaractere = 0;
      }
    }

    if (CamadaEnlaceDadosTransmissora.estaTransmissaoAtiva()) {
      // Guarda o trecho ate que os ACKs confirmem a mensagem completa
      CamadaEnlaceDadosTransmissora.guardarParteRecebida(mensagem.toString());
    }
    else {
      ControllerPrincipal.aplicacaoReceptora.aplicacaoReceptora(mensagem.toString());
    }
  } // Fim do metodo camadaAplicacaoReceptora

} // Fim da classe CamadaAplicacaoReceptora
