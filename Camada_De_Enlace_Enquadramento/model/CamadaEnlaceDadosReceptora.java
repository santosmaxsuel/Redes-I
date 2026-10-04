/*********************************************************************
* Autor............: Maxsuel Aparecido Lima Santos
* Matricula........: 202511587
* Inicio...........: 28/09/2026
* Ultima alteracao.: 04/10/2026
* Nome.............: CamadaEnlaceDadosReceptora.java
* Funcao...........: Simular a camada de enlace de dados receptora.
*********************************************************************/

package model;

import controller.ControllerInicial;

public class CamadaEnlaceDadosReceptora {
 
  /*********************************************************************
  * Metodo: camadaEnlaceDadosReceptora
  * Funcao: executar as funcoes da camada de enlace receptora
  *         e encaminhar o quadro para a camada de aplicacao.
  * Parametros: quadro = quadro recebido da camada fisica.
  * Retorno: void.
  *********************************************************************/
  public void camadaEnlaceDadosReceptora(int[] quadro) {
    int[] quadroDesenquadrado = camadaEnlaceDadosReceptoraEnquadramento(quadro);

    camadaEnlaceDadosReceptoraControleDeErro(quadroDesenquadrado);
    camadaEnlaceDadosReceptoraControleDeFluxo(quadroDesenquadrado);

    CamadaAplicacaoReceptora camadaAplicacaoReceptora = new CamadaAplicacaoReceptora();
    camadaAplicacaoReceptora.camadaAplicacaoReceptora(quadroDesenquadrado);
  }

  /*********************************************************************
  * Metodo: camadaEnlaceDadosReceptoraEnquadramento
  * Funcao: escolher o algoritmo de desenquadramento.
  * Parametros: quadro = quadro recebido da camada fisica.
  * Retorno: quadro desenquadrado.
  *********************************************************************/
  public int[] camadaEnlaceDadosReceptoraEnquadramento(int[] quadro) {
    int tipoDeEnquadramento = ControllerInicial.getTipoDeEnquadramento();

    int[] quadroDesenquadrado = null;

    switch (tipoDeEnquadramento) {
      case 0:
        quadroDesenquadrado = camadaEnlaceDadosReceptoraEnquadramentoContagemDeCaracteres(quadro);
        break;

      case 1:
        quadroDesenquadrado = camadaEnlaceDadosReceptoraEnquadramentoInsercaoDeBytes(quadro);
        break;

      case 2:
        quadroDesenquadrado = camadaEnlaceDadosReceptoraEnquadramentoInsercaoDeBits(quadro);
        break;

      case 3:
        quadroDesenquadrado = camadaEnlaceDadosReceptoraEnquadramentoViolacaoDaCamadaFisica(quadro);
        break;

      default:
        quadroDesenquadrado = quadro;
        break;
    }

    return quadroDesenquadrado;
  } // Fim do metodo camadaEnlaceDadosReceptoraEnquadramento

   /*********************************************************************
  * Metodo: camadaEnlaceDadosReceptoraEnquadramentoContagemDeCaracteres
  * Funcao: remover o enquadramento por contagem de caracteres.
  * Parametros: quadro = quadro enquadrado.
  * Retorno: quadro desenquadrado.
  *********************************************************************/
  private int[] camadaEnlaceDadosReceptoraEnquadramentoContagemDeCaracteres(int[] quadro) {
    int quantidadeDeCaracteres = 0;

    for (int i = 0; i < quadro.length; i++) {
      int valorContagem = (quadro[i] >>> 24) & 255;
      
      if (valorContagem == 0) {
        break;
      }

      quantidadeDeCaracteres += valorContagem - 1;
    }

    int quantidadeDeInteiros = quantidadeDeCaracteres / 4;

    if (quantidadeDeCaracteres % 4 != 0) {
      quantidadeDeInteiros++;
    }

    int[] quadroDesenquadrado = new int[quantidadeDeInteiros];
    int indiceCaractereDestino = 0;

    for (int i = 0; i < quadro.length; i++) {
      int valorContagem = (quadro[i] >>> 24) & 255;

      if (valorContagem == 0) {
        break;
      }

      int quantidadeDeDados = valorContagem - 1;

      // [CONTAGEM][DADO 1][DADO 2][DADO 3]
      for (int j = 0; j < quantidadeDeDados; j++) {
        int deslocamentoOrigem = 16 - (j * 8);
        int caractere = (quadro[i] >>> deslocamentoOrigem) & 255;
        int indiceDoInteiroDestino = indiceCaractereDestino / 4;
        int posicaoNoInteiroDestino = indiceCaractereDestino % 4;
        int deslocamentoDestino = 24 - (posicaoNoInteiroDestino * 8);

        quadroDesenquadrado[indiceDoInteiroDestino] |= caractere << deslocamentoDestino;
        indiceCaractereDestino++;
      }
    }

    return quadroDesenquadrado;
  } // Fim da classe camadaEnlaceDadosReceptoraEnquadramentoContagemDeCaracteres


  /*********************************************************************
  * Metodo: camadaEnlaceDadosReceptoraEnquadramentoInsercaoDeBytes
  * Funcao: remover FLAGS e ESCAPES inseridos pelo enquadramento
  *         por insercao de bytes.
  * Parametros: quadro = quadro recebido da camada fisica.
  * Retorno: quadro desenquadrado.
  *********************************************************************/
  private int[] camadaEnlaceDadosReceptoraEnquadramentoInsercaoDeBytes(int[] quadro) {
    final int FLAG = 'F';
    final int ESCAPE = '|';

    int[] quadroDesenquadrado = new int[quadro.length];
    int indiceByteDestino = 0;

    boolean proximoByteEscapado = false;

    int quantidadeDeBytes = quadro.length * 4;

    for (int i = 0; i < quantidadeDeBytes; i++) {
      int byteAtual = obterByteDoQuadro(quadro, i);

      if (byteAtual == 0) {
        break;
      }

      if (proximoByteEscapado) {
        inserirByteNoQuadro(quadroDesenquadrado, indiceByteDestino, byteAtual);

        indiceByteDestino++;
        proximoByteEscapado = false;
        continue;
      }

      if (byteAtual == ESCAPE) {
        proximoByteEscapado = true;
        continue;
      }

      if (byteAtual == FLAG) {
        continue;
      }

      inserirByteNoQuadro(quadroDesenquadrado, indiceByteDestino, byteAtual);
      indiceByteDestino++;
    }

    int quantidadeDeInteiros = indiceByteDestino / 4;

    if (indiceByteDestino % 4 != 0) {
      quantidadeDeInteiros++;
    }

    int[] resultado = new int[quantidadeDeInteiros];

    for (int i = 0; i < quantidadeDeInteiros; i++) {
      resultado[i] = quadroDesenquadrado[i];
    }

    return resultado;
  } // Fim do metodo camadaEnlaceDadosReceptoraEnquadramentoInsercaoDeBytes

  /*********************************************************************
  * Metodo: obterByteDoQuadro
  * Funcao: obter um grupo de 8 bits de uma determinada posicao.
  * Parametros: quadro = quadro recebido;
  * indiceByte = posicao desejada.
  * Retorno: valor dos 8 bits.
  *********************************************************************/
  private int obterByteDoQuadro(int[] quadro, int indiceByte) {
    int indiceDoInteiro = indiceByte / 4;
    int posicaoNoInteiro = indiceByte % 4;
    int deslocamento = 24 - (posicaoNoInteiro * 8);

    return (quadro[indiceDoInteiro] >>> deslocamento) & 255;
  } // Fim do metodo obterByteDoQuadro

  /*********************************************************************
  * Metodo: inserirByteNoQuadro
  * Funcao: inserir um valor de 8 bits em uma determinada
  *         posicao do quadro.
  * Parametros: quadro = quadro destino;
  * indiceByte = posicao desejada;
  * valor = valor que sera inserido.
  * Retorno: void.
  *********************************************************************/
  private void inserirByteNoQuadro(int[] quadro, int indiceByte, int valor) {
    int indiceDoInteiro = indiceByte / 4;
    int posicaoNoInteiro = indiceByte % 4;
    int deslocamento = 24 - (posicaoNoInteiro * 8);

    quadro[indiceDoInteiro] |= (valor & 255) << deslocamento;
  } // Fim do metodo inserirByteNoQuadro

  /*********************************************************************
  * Metodo: camadaEnlaceDadosReceptoraEnquadramentoInsercaoDeBits
  * Funcao: remover o enquadramento por insercao de bits.
  * Parametros: quadro = quadro enquadrado.
  * Retorno: quadro desenquadrado.
  *********************************************************************/
  private int[] camadaEnlaceDadosReceptoraEnquadramentoInsercaoDeBits(int[] quadro) {
    // TO-DO
    return quadro;
  } // Fim do metodo camadaEnlaceDadosReceptoraEnquadramentoInsercaoDeBits


  /*********************************************************************
  * Metodo: camadaEnlaceDadosReceptoraEnquadramentoViolacaoDaCamadaFisica
  * Funcao: remover o enquadramento por violacao da camada fisica.
  * Parametros: quadro = quadro enquadrado.
  * Retorno: quadro desenquadrado.
  *********************************************************************/
  private int[] camadaEnlaceDadosReceptoraEnquadramentoViolacaoDaCamadaFisica(int[] quadro) {
    // TO-DO
    return quadro;
  } // Fim do metodo camadaEnlaceDadosReceptoraEnquadramentoViolacaoDaCamadaFisica


  /*********************************************************************
  * Metodo: camadaEnlaceDadosReceptoraControleDeErro
  * Funcao: representar a etapa de controle de erro da camada receptora.
  * Parametros: quadro = quadro atual.
  * Retorno: void.
  *********************************************************************/
  public void camadaEnlaceDadosReceptoraControleDeErro(int[] quadro) {

  } // Fim do metodo camadaEnlaceDadosReceptoraControleDeErro


  /*********************************************************************
  * Metodo: camadaEnlaceDadosReceptoraControleDeFluxo
  * Funcao: representar a etapa de controle de fluxo da camada receptora.
  * Parametros: quadro = quadro atual.
  * Retorno: void.
  *********************************************************************/
  public void camadaEnlaceDadosReceptoraControleDeFluxo(int[] quadro) {

  } // Fim do metodo camadaEnlaceDadosReceptoraControleDeFluxo

} // Fim da classe CamadaEnlaceDadosReceptora
