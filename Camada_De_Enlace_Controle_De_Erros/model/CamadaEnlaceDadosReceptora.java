/*********************************************************************
* Autor............: Maxsuel Aparecido Lima Santos
* Matricula........: 202511587
* Inicio...........: 28/09/2026
* Ultima alteracao.: 28/10/2026
* Nome.............: CamadaEnlaceDadosReceptora.java
* Funcao...........: Simular a camada de enlace de dados receptora.
*********************************************************************/

package model;

import controller.ControllerInicial;

public class CamadaEnlaceDadosReceptora {

  private boolean erroDetectado;
  private int quantidadeDeBitsValidos = -1;
  private int[] quadroSemControleDeErro;
  private int[] quadroDesenquadrado;
 
  /*********************************************************************
  * Metodo: camadaEnlaceDadosReceptora
  * Funcao: executar as funcoes da camada de enlace receptora
  *         e encaminhar o quadro para a camada de aplicacao.
  * Parametros: quadro = quadro recebido da camada fisica.
  * Retorno: void.
  *********************************************************************/
  public void camadaEnlaceDadosReceptora(int[] quadro) {
    erroDetectado = false;
    int[] quadroRecebido = quadro;

    if (quantidadeDeBitsValidos >= 0) {
      camadaEnlaceDadosReceptoraControleDeErro(quadro);

      if (erroDetectado) {
        return;
      }

      quadroRecebido = quadroSemControleDeErro;
    }

    camadaEnlaceDadosReceptoraEnquadramento(quadroRecebido);
    camadaEnlaceDadosReceptoraControleDeFluxo(quadroDesenquadrado);

    CamadaAplicacaoReceptora camadaAplicacaoReceptora = new CamadaAplicacaoReceptora();
    camadaAplicacaoReceptora.camadaAplicacaoReceptora(quadroDesenquadrado);
  } // Fim do metodo camadaEnlaceDadosReceptora

  /*********************************************************************
  * Metodo: definirQuantidadeDeBitsValidos
  * Funcao: informar a quantidade de bits de enlace recebidos.
  * Parametros: quantidadeDeBits = quantidade de bits validos.
  * Retorno: void.
  *********************************************************************/
  public void definirQuantidadeDeBitsValidos(int quantidadeDeBits) {
    quantidadeDeBitsValidos = quantidadeDeBits;
  } // Fim do metodo definirQuantidadeDeBitsValidos

  /*********************************************************************
  * Metodo: camadaEnlaceDadosReceptoraEnquadramento
  * Funcao: escolher o algoritmo de desenquadramento.
  * Parametros: quadro = quadro recebido da camada fisica.
  * Retorno: void.
  *********************************************************************/
  public void camadaEnlaceDadosReceptoraEnquadramento(int[] quadro) {
    int tipoDeEnquadramento = ControllerInicial.getTipoDeEnquadramento();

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
  * Metodo: camadaEnlaceDadosReceptoraEnquadramentoInsercaoDeBits
  * Funcao: remover as FLAGS e os bits 0 inseridos pelo bit stuffing.
  * Parametros: quadro = quadro recebido da camada fisica.
  * Retorno: quadro desenquadrado.
  *********************************************************************/
  private int[] camadaEnlaceDadosReceptoraEnquadramentoInsercaoDeBits(int[] quadro) {
    final int FLAG = 0x7E;

    int[] quadroDesenquadrado = new int[quadro.length];
    int quantidadeTotalDeBits = quadro.length * 32;
    int indiceBitOrigem = 0;
    int indiceBitDestino = 0;
    int quantidadeDeUns = 0;

    boolean dentroDoQuadro = false;

    while (indiceBitOrigem < quantidadeTotalDeBits) {
      if (ehFlag(quadro, indiceBitOrigem, quantidadeTotalDeBits, FLAG)) {
        dentroDoQuadro = !dentroDoQuadro;

        indiceBitOrigem += 8;
        quantidadeDeUns = 0;

        continue;
      }

      if (!dentroDoQuadro) {
        indiceBitOrigem++;
        
        continue;
      }

      int bit = obterBitDoQuadro(quadro, indiceBitOrigem);

      if (bit == 1) {
        inserirBitNoQuadro(quadroDesenquadrado, indiceBitDestino, 1);

        indiceBitDestino++;
        indiceBitOrigem++;
        quantidadeDeUns++;
      }
      else {
        if (quantidadeDeUns == 5) {
          indiceBitOrigem++;
          quantidadeDeUns = 0;
        }
        else {
          inserirBitNoQuadro(quadroDesenquadrado, indiceBitDestino, 0);

          indiceBitDestino++;
          indiceBitOrigem++;
          quantidadeDeUns = 0;
        }
      }
    }

    int quantidadeDeInteiros = indiceBitDestino / 32;

    if (indiceBitDestino % 32 != 0) {
      quantidadeDeInteiros++;
    }

    int[] resultado = new int[quantidadeDeInteiros];

    for (int i = 0; i < quantidadeDeInteiros; i++) {
      resultado[i] = quadroDesenquadrado[i];
    }

    return resultado;
  } // Fim do metodo camadaEnlaceDadosReceptoraEnquadramentoInsercaoDeBits

  /*********************************************************************
  * Metodo: camadaEnlaceDadosReceptoraEnquadramentoViolacaoDaCamadaFisica
  * Funcao: remover o enquadramento por violacao da camada fisica.
  * Parametros: quadro = quadro enquadrado.
  * Retorno: quadro desenquadrado.
  *********************************************************************/
  private int[] camadaEnlaceDadosReceptoraEnquadramentoViolacaoDaCamadaFisica(int[] quadro) {
    return quadro;
  } // Fim do metodo camadaEnlaceDadosReceptoraEnquadramentoViolacaoDaCamadaFisica


  /*********************************************************************
  * Metodo: camadaEnlaceDadosReceptoraControleDeErro
  * Funcao: representar a etapa de controle de erro da camada receptora.
  * Parametros: quadro = quadro atual.
  * Retorno: void.
  *********************************************************************/
  public void camadaEnlaceDadosReceptoraControleDeErro(int[] quadro) {
    int tipoDeControleDeErro = ControllerInicial.getTipoDeControleDeErro();

    switch (tipoDeControleDeErro) {
      case 0:
      case 1:
        verificarQuadrosComParidade(quadro, tipoDeControleDeErro);
        break;

      case 2:
        // CRC-32: etapa posterior.
        break;

      case 3:
        // Codigo de Hamming: etapa posterior.
        break;
    }
  } // Fim do metodo camadaEnlaceDadosReceptoraControleDeErro

  /*********************************************************************
  * Metodo: camadaEnlaceDadosReceptoraControleDeErroBitDeParidadePar
  * Funcao: verificar o bit de paridade par recebido.
  * Parametros: quadro = dados e bit de paridade.
  * Retorno: void.
  *********************************************************************/
  public void camadaEnlaceDadosReceptoraControleDeErroBitDeParidadePar(int[] quadro) {
    verificarParidade(quadro, 0);
  } // Fim do metodo camadaEnlaceDadosReceptoraControleDeErroBitDeParidadePar
  
  /*********************************************************************
   * Metodo: camadaEnlaceDadosReceptoraControleDeErroBitDeParidadeImpar
   * Funcao: verificar o bit de paridade impar recebido.
   * Parametros: quadro = dados e bit de paridade.
   * Retorno: void.
  *********************************************************************/
 public void camadaEnlaceDadosReceptoraControleDeErroBitDeParidadeImpar(int[] quadro) {
    verificarParidade(quadro, 1);
  } // Fim do metodo camadaEnlaceDadosReceptoraControleDeErroBitDeParidadeImpar

  /*********************************************************************
  * Metodo: verificarParidade
  * Funcao: conferir o bit de paridade dos dados recebidos.
  * Parametros: quadro = dados e bit recebido;
  * tipo = 0 para paridade par e 1 para paridade impar.
  * Retorno: void.
  *********************************************************************/
  private void verificarParidade(int[] quadro, int tipo) {
    if (quadro == null || quadro.length < 2) {
      erroDetectado = true;
      return;
    }

    int paridadeCalculada = 0;

    for (int i = 0; i < quadro.length - 1; i++) {
      for (int deslocamento = 31; deslocamento >= 0; deslocamento--) {
        int bit = (quadro[i] >>> deslocamento) & 1;
        paridadeCalculada ^= bit;
      }
    }

    int bitDeParidadeRecebido = (quadro[quadro.length - 1] >>> 31) & 1;

    if (tipo == 1) {
      paridadeCalculada ^= 1;
    }

    erroDetectado = paridadeCalculada != bitDeParidadeRecebido;
  } // Fim do metodo verificarParidade

  /*********************************************************************
  * Metodo: verificarQuadrosComParidade
  * Funcao: verificar um bit de paridade para cada grupo de 32 bits
  *         e reconstruir os dados sem os bits de controle.
  * Parametros: quadro = bits recebidos; tipo = paridade par ou impar.
  * Retorno: void.
  *********************************************************************/
  private void verificarQuadrosComParidade(int[] quadro, int tipo) {
    if (quantidadeDeBitsValidos <= 0 || quantidadeDeBitsValidos % 33 != 0) {
      erroDetectado = true;
      return;
    }

    int quantidadeDeQuadros = quantidadeDeBitsValidos / 33;
    quadroSemControleDeErro = new int[quantidadeDeQuadros];

    for (int i = 0; i < quantidadeDeQuadros; i++) {
      int dados = 0;
      int inicio = i * 33;

      for (int j = 0; j < 32; j++) {
        int bit = obterBitDoQuadro(quadro, inicio + j);
        dados |= bit << (31 - j);
      }

      int paridade = obterBitDoQuadro(quadro, inicio + 32);
      int[] quadroIndividual = { dados, paridade << 31 };

      if (tipo == 0) {
        camadaEnlaceDadosReceptoraControleDeErroBitDeParidadePar(quadroIndividual);
      }
      else {
        camadaEnlaceDadosReceptoraControleDeErroBitDeParidadeImpar(quadroIndividual);
      }

      if (erroDetectado) {
        System.out.println("Quadro " + (i + 1) + " descartado por erro de paridade.");
        return;
      }

      quadroSemControleDeErro[i] = dados;
    }
  } // Fim do metodo verificarQuadrosComParidade

  /*********************************************************************
  * Metodo: camadaEnlaceDadosReceptoraControleDeFluxo
  * Funcao: representar a etapa de controle de fluxo da camada receptora.
  * Parametros: quadro = quadro atual.
  * Retorno: void.
  *********************************************************************/
  public void camadaEnlaceDadosReceptoraControleDeFluxo(int[] quadro) {

  } // Fim do metodo camadaEnlaceDadosReceptoraControleDeFluxo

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
  * Metodo: ehFlag
  * Funcao: verificar se os proximos 8 bits correspondem a FLAG 01111110.
  *********************************************************************/
  private boolean ehFlag(int[] quadro, int indiceBit, int quantidadeTotalDeBits, int flag) {
    if (indiceBit + 8 > quantidadeTotalDeBits) {
      return false;
    }

    for (int i = 0; i < 8; i++) {
      int bitDoQuadro = obterBitDoQuadro(quadro, indiceBit + i);
      int bitDaFlag = (flag >>> (7 - i)) & 1;

      if (bitDoQuadro != bitDaFlag) {
        return false;
      }
    }

    return true;
  } // Fim do metodo ehFlag

  /*********************************************************************
  * Metodo: obterBitDoQuadro
  * Funcao: obter um bit em uma determinada posicao do quadro.
  *********************************************************************/
  private int obterBitDoQuadro(int[] quadro, int indiceBit) {
    int indiceDoInteiro = indiceBit / 32;
    int posicaoNoInteiro = indiceBit % 32;
    int deslocamento = 31 - posicaoNoInteiro;

    return (quadro[indiceDoInteiro] >>> deslocamento) & 1;
  } // Fim do metodo obterBitDoQuadro

  /*********************************************************************
  * Metodo: inserirBitNoQuadro
  * Funcao: inserir um bit em determinada posicao do quadro.
  *********************************************************************/
  private void inserirBitNoQuadro(int[] quadro, int indiceBit, int bit) {
    int indiceDoInteiro = indiceBit / 32;
    int posicaoNoInteiro = indiceBit % 32;
    int deslocamento = 31 - posicaoNoInteiro;

    quadro[indiceDoInteiro] |= (bit & 1) << deslocamento;
  } // Fim do metodo inserirBitNoQuadro

  /*********************************************************************
  * Metodo: isErroDetectado
  * Funcao: informar o resultado da ultima verificacao de paridade.
  * Parametros: nenhum.
  * Retorno: true se houve erro e false caso contrario.
  *********************************************************************/
  public boolean isErroDetectado() {
    return erroDetectado;
  } // Fim do metodo isErroDetectado

} // Fim da classe CamadaEnlaceDadosReceptora
