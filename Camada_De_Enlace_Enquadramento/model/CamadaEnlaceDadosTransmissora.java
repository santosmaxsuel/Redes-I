/*********************************************************************
* Autor............: Maxsuel Aparecido Lima Santos
* Matricula........: 202511587
* Inicio...........: 28/09/2026
* Ultima alteracao.: 01/10/2026
* Nome.............: CamadaEnlaceDadosTransmissora.java
* Funcao...........: Simular a camada de enlace de dados transmissora.
*********************************************************************/

package model;

import controller.ControllerInicial;

public class CamadaEnlaceDadosTransmissora {

  private static int quantidadeDeBitsEnquadrados = 0;
    
  /*********************************************************************
  * Metodo: camadaEnlaceDadosTransmissora
  * Funcao: executar as funcoes da camada de enlace transmissora
  *         e encaminhar o quadro para a camada fisica.
  * Parametros: quadro = quadro recebido da camada de aplicacao.
  * Retorno: void.
  *********************************************************************/
  public void camadaEnlaceDadosTransmissora(int[] quadro) {
    int[] quadroEnquadrado = camadaEnlaceDadosTransmissoraEnquadramento(quadro);

    camadaEnlaceDadosTransmissoraControleDeErro(quadroEnquadrado);
    camadaEnlaceDadosTransmissoraControleDeFluxo(quadroEnquadrado);

    CamadaFisicaTransmissora camadaFisicaTransmissora = new CamadaFisicaTransmissora();
    camadaFisicaTransmissora.camadaFisicaTransmissora(quadroEnquadrado);
  } // Fim do metodo camadaEnlaceDadosTransmissora

  /*********************************************************************
  * Metodo: camadaEnlaceDadosTransmissoraEnquadramento
  * Funcao: escolher o algoritmo de enquadramento.
  * Parametros: quadro = quadro recebido da camada de aplicacao.
  * Retorno: quadro enquadrado.
  *********************************************************************/
  public int[] camadaEnlaceDadosTransmissoraEnquadramento(int[] quadro) {
    int tipoDeEnquadramento = ControllerInicial.getTipoDeEnquadramento();
    int[] quadroEnquadrado = null;

    switch (tipoDeEnquadramento) {

      case 0:
        quadroEnquadrado = camadaEnlaceDadosTransmissoraEnquadramentoContagemDeCaracteres(quadro);
        break;

      case 1:
        quadroEnquadrado = camadaEnlaceDadosTransmissoraEnquadramentoInsercaoDeBytes(quadro);
        break;

      case 2:
        quadroEnquadrado = camadaEnlaceDadosTransmissoraEnquadramentoInsercaoDeBits(quadro);
        break;

      case 3:
        quadroEnquadrado = camadaEnlaceDadosTransmissoraEnquadramentoViolacaoDaCamadaFisica(quadro);
        break;

      default:
        quadroEnquadrado = quadro;
        break;

    }

    return quadroEnquadrado;
  } // Fim do metodo camadaEnlaceDadosTransmissoraEnquadramento

  /*********************************************************************
  * Metodo: camadaEnlaceDadosTransmissoraEnquadramentoContagemDeCaracteres
  * Funcao: realizar enquadramento por contagem de caracteres.
  * Parametros: quadro = quadro original.
  * Retorno: quadro enquadrado.
  *********************************************************************/
  private int[] camadaEnlaceDadosTransmissoraEnquadramentoContagemDeCaracteres(int[] quadro) {
    final int MAXIMO_DADOS_POR_QUADRO = 3;
    int quantidadeDeCaracteres = contarCaracteres(quadro);
    int quantidadeDeQuadros = quantidadeDeCaracteres / MAXIMO_DADOS_POR_QUADRO;

    if (quantidadeDeCaracteres % MAXIMO_DADOS_POR_QUADRO != 0) {
      quantidadeDeQuadros++;
    }

    int[] quadroEnquadrado = new int[quantidadeDeQuadros];
    int indiceCaractere = 0;

    for (int i = 0; i < quantidadeDeQuadros; i++) {
      int caracteresRestantes = quantidadeDeCaracteres - indiceCaractere;
      int quantidadeDeDados = Math.min(MAXIMO_DADOS_POR_QUADRO, caracteresRestantes);
      int valorContagem = quantidadeDeDados + 1;
      
      quadroEnquadrado[i] |= valorContagem << 24;

      for (int j = 0; j < quantidadeDeDados; j++) {
        int caractere = obterCaractere(quadro, indiceCaractere);
        int deslocamento = 16 - (j * 8);

        quadroEnquadrado[i] |= caractere << deslocamento;
        indiceCaractere++;
      }
    }

    quantidadeDeBitsEnquadrados = (quantidadeDeCaracteres + quantidadeDeQuadros) * 8;

    return quadroEnquadrado;
  } // Fim do metodo camadaEnlaceDadosTransmissoraEnquadramentoContagemDeCaracteres

  /*********************************************************************
  * Metodo: contarCaracteres
  * Funcao: contar quantos caracteres validos existem no quadro.
  * Parametros: quadro = quadro recebido da aplicacao.
  * Retorno: quantidade de caracteres.
  *********************************************************************/
  private int contarCaracteres(int[] quadro) {
    int quantidade = 0;

    for (int i = 0; i < quadro.length; i++) {
      for (int j = 0; j < 4; j++) {
        int deslocamento = 24 - (j * 8);
        int caractere = (quadro[i] >>> deslocamento) & 255;

        if (caractere == 0) {
          return quantidade;
        }

        quantidade++;
      }
    }

    return quantidade;
  } // Fim do metodo contarCaracteres

  /*********************************************************************
  * Metodo: obterCaractere
  * Funcao: obter um caractere especifico armazenado no quadro.
  * Parametros: quadro = quadro original;
  * indiceCaractere = posicao do caractere desejado.
  * Retorno: valor do caractere.
  *********************************************************************/
  private int obterCaractere(int[] quadro, int indiceCaractere) {
    int indiceDoInteiro = indiceCaractere / 4;
    int posicaoNoInteiro = indiceCaractere % 4;
    int deslocamento = 24 - (posicaoNoInteiro * 8);

    return (quadro[indiceDoInteiro] >>> deslocamento) & 255;
  } // Fim do metodo obterCaractere

  /*********************************************************************
  * Metodo: camadaEnlaceDadosTransmissoraEnquadramentoInsercaoDeBytes
  * Funcao: enquadrar os dados utilizando insercao de bytes.
  *         Utiliza FLAG para delimitar os quadros e ESCAPE quando
  *         um dado for igual a FLAG ou ao proprio ESCAPE.
  * Parametros: quadro = quadro recebido da camada de aplicacao.
  * Retorno: quadro enquadrado.
  *********************************************************************/
  private int[] camadaEnlaceDadosTransmissoraEnquadramentoInsercaoDeBytes(int[] quadro) {
    final int DADOS_POR_QUADRO = 3;
    final int FLAG = 'F';
    final int ESCAPE = '|';

    int quantidadeDeCaracteres = contarCaracteres(quadro);
    int quantidadeDeQuadros = quantidadeDeCaracteres / DADOS_POR_QUADRO;

    if (quantidadeDeCaracteres % DADOS_POR_QUADRO != 0) {
      quantidadeDeQuadros++;
    }

    int quantidadeDeEscapes = 0;

    for (int i = 0; i < quantidadeDeCaracteres; i++) {
      int caractere = obterCaractere(quadro, i);
      
      if (caractere == FLAG || caractere == ESCAPE) {
        quantidadeDeEscapes++;
      }
    }

    int quantidadeDeBytes = quantidadeDeCaracteres + quantidadeDeEscapes + (quantidadeDeQuadros * 2);
    int quantidadeDeInteiros = quantidadeDeBytes / 4;

    if (quantidadeDeBytes % 4 != 0) {
      quantidadeDeInteiros++;
    }

    int[] quadroEnquadrado = new int[quantidadeDeInteiros];
    int indiceCaractere = 0;
    int indiceByteSaida = 0;

    for (int i = 0; i < quantidadeDeQuadros; i++) {
      inserirByteNoQuadro(quadroEnquadrado, indiceByteSaida, FLAG);

      indiceByteSaida++;
      int caracteresRestantes = quantidadeDeCaracteres - indiceCaractere;
      int quantidadeDeDados = Math.min(DADOS_POR_QUADRO, caracteresRestantes);

      for (int j = 0; j < quantidadeDeDados; j++) {
        int caractere = obterCaractere(quadro, indiceCaractere);

        if (caractere == FLAG || caractere == ESCAPE) {
          inserirByteNoQuadro(quadroEnquadrado, indiceByteSaida, ESCAPE);

          indiceByteSaida++;
        }

        inserirByteNoQuadro(quadroEnquadrado, indiceByteSaida, caractere);

        indiceByteSaida++;
        indiceCaractere++;
      }

      inserirByteNoQuadro(quadroEnquadrado, indiceByteSaida, FLAG);
      
      indiceByteSaida++;
    }

    quantidadeDeBitsEnquadrados = quantidadeDeBytes * 8;

    return quadroEnquadrado;
  } // Fim do metodo camadaEnlaceDadosTransmissoraEnquadramentoInsercaoDeBytes

  /*********************************************************************
  * Metodo: inserirByteNoQuadro
  * Funcao: inserir um valor de 8 bits em uma determinada posicao
  *         do quadro.
  * Parametros: quadro = quadro de destino;
  * indiceByte = posicao do grupo de 8 bits;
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
  * Metodo: camadaEnlaceDadosTransmissoraEnquadramentoInsercaoDeBits
  * Funcao: realizar enquadramento por insercao de bits.
  * Parametros: quadro = quadro original.
  * Retorno: quadro enquadrado.
  *********************************************************************/
  private int[] camadaEnlaceDadosTransmissoraEnquadramentoInsercaoDeBits(int[] quadro) {
    

    return quadro;
  } // Fim do metodo camadaEnlaceDadosTransmissoraEnquadramentoInsercaoDeBits

  /*********************************************************************
  * Metodo: camadaEnlaceDadosTransmissoraEnquadramentoViolacaoDaCamadaFisica
  * Funcao: realizar enquadramento por violacao da camada fisica.
  * Parametros: quadro = quadro original.
  * Retorno: quadro enquadrado.
  *********************************************************************/
  private int[] camadaEnlaceDadosTransmissoraEnquadramentoViolacaoDaCamadaFisica(int[] quadro) {
    quantidadeDeBitsEnquadrados = contarCaracteres(quadro) * 8;
    return quadro;
  } // Fim do metodo camadaEnlaceDadosTransmissoraEnquadramentoViolacaoDaCamadaFisica

  /*********************************************************************
  * Metodo: camadaEnlaceDadosTransmissoraControleDeErro
  * Funcao: representar a etapa de controle de erro da camada de enlace.
  * Parametros: quadro = quadro atual.
  * Retorno: void.
  *********************************************************************/
  public void camadaEnlaceDadosTransmissoraControleDeErro(int[] quadro) {
    // TO-DO
  } // Fim do metodo camadaEnlaceDadosTransmissoraControleDeErro

  /*********************************************************************
  * Metodo: camadaEnlaceDadosTransmissoraControleDeFluxo
  * Funcao: representar a etapa de controle de fluxo da camada de enlace.
  * Parametros: quadro = quadro atual.
  * Retorno: void.
  *********************************************************************/
  public void camadaEnlaceDadosTransmissoraControleDeFluxo(int[] quadro) {

  } // Fim do metodo camadaEnlaceDadosTransmissoraControleDeFluxo

  /*********************************************************************
  * Metodo: getQuantidadeDeBitsEnquadrados
  * Funcao: informar quantos bits validos existem no quadro
  *         produzido pela camada de enlace.
  * Parametros: nenhum.
  * Retorno: quantidade de bits validos.
  *********************************************************************/
  public static int getQuantidadeDeBitsEnquadrados() {
    return quantidadeDeBitsEnquadrados;
  }

} // Fim da classe CamadaEnlaceDadosTransmissora
