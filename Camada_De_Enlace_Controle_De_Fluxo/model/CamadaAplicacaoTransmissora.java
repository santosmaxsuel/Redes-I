/*********************************************************************
* Autor............: Maxsuel Aparecido Lima Santos
* Matricula........: 202511587
* Inicio...........: 28/08/2026
* Ultima alteracao.: 29/09/2026
* Nome.............: CamadaAplicacaoTransmissora.java
* Funcao...........: Simular a camada de aplicacao transmissora.
*********************************************************************/

package model;

public class CamadaAplicacaoTransmissora {

  /*********************************************************************
  * Metodo: camadaAplicacaoTransmissora
  * Funcao: transformar a mensagem em um quadro manipulando bits.
  * Parametros: mensagem = mensagem recebida da aplicacao transmissora.
  * Retorno: void.
  *********************************************************************/
  public void camadaAplicacaoTransmissora(String mensagem) {
    StringBuilder mensagemBinaria = new StringBuilder();

    int quantidadeInteiros = mensagem.length() % 4 == 0 ? mensagem.length() / 4 : mensagem.length() / 4 + 1;

    int[] quadro = new int[quantidadeInteiros];

    char[] caracteres = mensagem.toCharArray();
    int mascara = 1 << 7; // Mascara para verificar o bit mais significativo: 10000000

    for (char caractere : caracteres) {
      int valor = caractere; // Caracter -> ASCII -> Binario

      for (int i = 0; i < 8; i++) {
        mensagemBinaria.append((valor & mascara) == 0 ? 0 : 1); // AND bit a bit
        valor <<= 1; // Deslocando a esquerda uma posicao os bits do caracter codificado
      }
    }

    int indiceDoQuadro = 0;
    int deslocamento = 31;

    for (int i = 0; i < mensagemBinaria.length(); i++) {
      if (i % 32 == 0 && i != 0) { // 32, 64, 96, ...
        indiceDoQuadro++;
        deslocamento = 31;
      }

      int bit = Character.getNumericValue(mensagemBinaria.charAt(i));
      quadro[indiceDoQuadro] |= bit << deslocamento; // OR bit a bit
      deslocamento--;
    }

    CamadaEnlaceDadosTransmissora camadaEnlaceDadosTransmissora = new CamadaEnlaceDadosTransmissora();
    camadaEnlaceDadosTransmissora.camadaEnlaceDadosTransmissora(quadro);
  } // Fim do metodo camadaAplicacaoTransmissora

} // Fim da classe CamadaAplicacaoTransmissora
