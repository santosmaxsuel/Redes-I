/*********************************************************************
* Autor............: Maxsuel Aparecido Lima Santos
* Matricula........: 202511587
* Inicio...........: 28/08/2026
* Ultima alteracao.: 28/10/2026
* Nome.............: MeioDeComunicacao.java
* Funcao...........: Simular o meio de comunicacao entre transmissor e receptor.
*********************************************************************/

package model;

import controller.ControllerPrincipal;
import javafx.application.Platform;

import controller.ControllerInicial;

import java.util.ArrayList;
import java.util.List;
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
  * Funcao: transmitir os sinais do ponto A para o ponto B,
  *         podendo provocar um problema em apenas um sinal
  *         de cada quadro, conforme a porcentagem escolhida.
  * Parametros: fluxoBrutoDeBits = fluxo fisico compactado.
  * Retorno: void.
  *********************************************************************/
  public void meioDeComunicacao(int[] fluxoBrutoDeBits) {
    int quantidadeDeBits = quantidadeDeBitsValidos >= 0 ?
        quantidadeDeBitsValidos : fluxoBrutoDeBits.length * 32;
    int[] fluxoDeBits = new int[quantidadeDeBits];

    for (int i = 0; i < quantidadeDeBits; i++) {
      fluxoDeBits[i] = (fluxoBrutoDeBits[i / 32] >>> (31 - i % 32)) & 1;
    }

    int[] fluxoBrutoDeBitsPontoB = new int[fluxoBrutoDeBits.length];

    boolean[] sinaisComProblema = escolherSinaisComProblema(fluxoDeBits);

    ControllerPrincipal.bloquearControlesDuranteTransmissao();

    Thread transmissao = new Thread(() -> {char sinalAnterior = ' ';

    StringBuilder bitsRecebidos = new StringBuilder();

    boolean ocorreuProblema = false;

      for (int i = 0; i < fluxoDeBits.length; i++) {
        int indiceDoFluxo = i / 32;
        int deslocamento = 31 - (i % 32);
        int bit = fluxoDeBits[i];

        if (sinaisComProblema[i]) {
          bit = bit == 0 ? 1 : 0;
          ocorreuProblema = true;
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

      final boolean problemaNaTransmissao = ocorreuProblema;

      Platform.runLater(() -> {
        try {
          CamadaFisicaReceptora camadaFisicaReceptora = new CamadaFisicaReceptora();

          int tipoDeControleDeErro = ControllerInicial.getTipoDeControleDeErro();

          boolean paridadeIntegrada = tipoDeControleDeErro == 0 ||
              tipoDeControleDeErro == 1;

          if (paridadeIntegrada) {
            camadaFisicaReceptora.definirQuantidadeDeBitsValidos(fluxoDeBits.length);
            camadaFisicaReceptora.camadaFisicaReceptora(fluxoBrutoDeBitsPontoB);
            boolean erroDetectado = camadaFisicaReceptora.isErroDetectado();

            if (erroDetectado) {
              ControllerPrincipal.mostrarStatusProblema();
            }
            else {
              ControllerPrincipal.mostrarStatusOk();
            }
          }
          else {
            camadaFisicaReceptora.camadaFisicaReceptora( fluxoBrutoDeBitsPontoB);

            if (problemaNaTransmissao) {
              ControllerPrincipal.mostrarStatusProblema();
            }
            else {
              ControllerPrincipal.mostrarStatusOk();
            }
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
  * Metodo: escolherSinaisComProblema
  * Funcao: escolher no maximo um sinal para sofrer problema
  *         dentro de cada quadro.
  * Parametros: fluxoDeBits = fluxo fisico transmitido.
  * Retorno: vetor indicando os sinais que serao invertidos.
  *********************************************************************/
  private boolean[] escolherSinaisComProblema(int[] fluxoDeBits) {
    boolean[] sinaisComProblema = new boolean[fluxoDeBits.length];

    int porcentagemDeErro = ControllerInicial.getPorcentagemDeErro();

    if (porcentagemDeErro == 0) {
      return sinaisComProblema;
    }

    int tipoDeEnquadramento = ControllerInicial.getTipoDeEnquadramento();

    // Para os controles de paridade, sorteia um sinal por grupo protegido.
    // Nao depende do enquadramento nem da codificacao fisica.
    int tipoDeControleDeErro = ControllerInicial.getTipoDeControleDeErro();
    if (tipoDeEnquadramento != 3 &&
        (tipoDeControleDeErro == 0 || tipoDeControleDeErro == 1)) {
      Random sorteador = new Random();
      int sinaisPorBit = ControllerInicial.getTipoDeCodificacao() == 0 ? 1 : 2;
      int sinaisPorQuadro = 33 * sinaisPorBit;

      for (int inicio = 0; inicio + sinaisPorQuadro <= fluxoDeBits.length;
          inicio += sinaisPorQuadro) {
        if (sorteador.nextInt(100) < porcentagemDeErro) {
          int sinal = inicio + sorteador.nextInt(33) * sinaisPorBit;
          sinaisComProblema[sinal] = true;
        }
      }

      return sinaisComProblema;
    }

    if (tipoDeEnquadramento == 3) {
      if (tipoDeControleDeErro == 0 || tipoDeControleDeErro == 1) {
        escolherProblemasViolacaoComParidade(fluxoDeBits, sinaisComProblema, porcentagemDeErro);
      }
      else {
        escolherProblemasViolacaoCamadaFisica(fluxoDeBits, sinaisComProblema, porcentagemDeErro);
      }
      return sinaisComProblema;
    }

    int[] bitsDeEnlace = recuperarBitsDeEnlace(fluxoDeBits);
    List<int[]> quadros = localizarQuadros(bitsDeEnlace, tipoDeEnquadramento);

    Random sorteador = new Random();
    int tipoDeCodificacao = ControllerInicial.getTipoDeCodificacao();

    int sinaisPorBit = tipoDeCodificacao == 0 ? 1 : 2;

    for (int i = 0; i < quadros.size(); i++) {
      int sorteio = sorteador.nextInt(100);

      if (sorteio < porcentagemDeErro) {
        int inicioDoQuadro = quadros.get(i)[0];
        int fimDoQuadro = quadros.get(i)[1];
        int quantidadeDeBitsDoQuadro = fimDoQuadro - inicioDoQuadro;
        int bitEscolhido = inicioDoQuadro + sorteador.nextInt(quantidadeDeBitsDoQuadro);
        int sinalEscolhido = bitEscolhido * sinaisPorBit;

        if (sinalEscolhido < sinaisComProblema.length) {
          sinaisComProblema[sinalEscolhido] = true;
        }
      }
    }

    return sinaisComProblema;

  } // Fim do metodo escolherSinaisComProblema

  /*********************************************************************
  * Metodo: recuperarBitsDeEnlace
  * Funcao: recuperar temporariamente os bits antes da codificacao
  *         fisica para localizar os limites dos quadros.
  * Parametros: fluxoDeBits = fluxo fisico.
  * Retorno: bits da camada de enlace.
  *********************************************************************/
  private int[] recuperarBitsDeEnlace(int[] fluxoDeBits) {
    int tipoDeCodificacao = ControllerInicial.getTipoDeCodificacao();

    if (tipoDeCodificacao == 0) {
      int[] resultado = new int[fluxoDeBits.length];

      for (int i = 0; i < fluxoDeBits.length; i++) {
        resultado[i] = fluxoDeBits[i];
      }

      return resultado;
    }

    int quantidadeDeBits = fluxoDeBits.length / 2;
    int[] resultado = new int[quantidadeDeBits];

    if (tipoDeCodificacao == 1) {
      for (int i = 0; i < quantidadeDeBits; i++) {
        resultado[i] = fluxoDeBits[i * 2];
      }

      return resultado;
    }

    int sinalAnterior = 1;

    for (int i = 0; i < quantidadeDeBits; i++) {
      int primeiroSinal = fluxoDeBits[i * 2];

      if (primeiroSinal == sinalAnterior) {
        resultado[i] = 1;
        sinalAnterior = 1 - sinalAnterior;        
      }
      else {
        resultado[i] = 0;
      }
    }

    return resultado;
  } // Fim do metodo recuperarBitsDeEnlace

  /*********************************************************************
  * Metodo: localizarQuadros
  * Funcao: localizar inicio e fim dos quadros conforme
  *         o algoritmo de enquadramento.
  * Parametros: bits = bits da camada de enlace;
  * tipoDeEnquadramento = enquadramento escolhido.
  * Retorno: lista contendo [inicio, fim] de cada quadro.
  *********************************************************************/
  private List<int[]> localizarQuadros(int[] bits, int tipoDeEnquadramento) {
    if (tipoDeEnquadramento == 0) {
      return localizarQuadrosContagemDeCaracteres(bits);
    }
    if (tipoDeEnquadramento == 1) {
      return localizarQuadrosInsercaoDeBytes(bits);
    }

    return localizarQuadrosInsercaoDeBits(bits);
  } // Fim do metodo localizarQuadros

  /*********************************************************************
  * Metodo: localizarQuadrosContagemDeCaracteres
  * Funcao: localizar os quadros utilizando o campo de contagem.
  *********************************************************************/
  private List<int[]> localizarQuadrosContagemDeCaracteres(int[] bits) {
    List<int[]> quadros = new ArrayList<int[]>();

    int indiceBit = 0;

    while (indiceBit + 8 <= bits.length) {
      int valorContagem = lerByte(bits, indiceBit);

      if (valorContagem == 0) {
        break;
      }

      int tamanhoDoQuadro = valorContagem * 8;
      int fimDoQuadro = indiceBit + tamanhoDoQuadro;

      if (fimDoQuadro > bits.length) {
        fimDoQuadro = bits.length;
      }

      quadros.add(new int[] { indiceBit, fimDoQuadro });

      indiceBit = fimDoQuadro;
    }

    return quadros;
  } // Fim do metodo localizarQuadrosContagemDeCaracteres

  /*********************************************************************
  * Metodo: localizarQuadrosInsercaoDeBytes
  * Funcao: localizar quadros delimitados pela FLAG 'F',
  *         respeitando o caractere ESCAPE '|'.
  *********************************************************************/
  private List<int[]> localizarQuadrosInsercaoDeBytes(int[] bits) {
    final int FLAG = 'F';
    final int ESCAPE = '|';

    List<int[]> quadros = new ArrayList<int[]>();

    boolean dentroDoQuadro = false;
    boolean proximoByteEscapado = false;

    int inicioDoQuadro = 0;

    for (int indiceBit = 0; indiceBit + 8 <= bits.length; indiceBit += 8) {
      int valor = lerByte(bits, indiceBit);

      if (!dentroDoQuadro) {
        if (valor == FLAG) {
          dentroDoQuadro = true;
          inicioDoQuadro = indiceBit;
          proximoByteEscapado = false;
        }

        continue;
      }
      if (proximoByteEscapado) {
        proximoByteEscapado =  false;
        continue;
      }
      if (valor == ESCAPE) {
        proximoByteEscapado = true;
        continue;
      }
      if (valor == FLAG) {
        quadros.add(new int[] { inicioDoQuadro, indiceBit + 8 });
        dentroDoQuadro = false;
      }
    }

    return quadros;
  } // Fim do metodo localizarQuadrosInsercaoDeBytes

  /*********************************************************************
  * Metodo: localizarQuadrosInsercaoDeBits
  * Funcao: localizar quadros delimitados por 01111110.
  *********************************************************************/
  private List<int[]> localizarQuadrosInsercaoDeBits(int[] bits) {
    final int FLAG = 0x7E;

    List<int[]> quadros = new ArrayList<int[]>();

    boolean dentroDoQuadro = false;

    int inicioDoQuadro = 0;
    int indiceBit = 0;

    while (indiceBit + 8 <= bits.length) {
      if (correspondeAFlag(bits, indiceBit, FLAG)) {
        if (!dentroDoQuadro) {
          inicioDoQuadro = indiceBit;
          dentroDoQuadro = true;
        }
        else {
          quadros.add(new int[] { inicioDoQuadro, indiceBit + 8 });
          dentroDoQuadro = false;
        }

        indiceBit += 8; // Pula os bits da FLAG
      }
      else {
        indiceBit++;
      }
    }

    return quadros;
  } // Fim do metodo localizarQuadrosInsercaoDeBits

  /*********************************************************************
  * Metodo: escolherProblemasViolacaoComParidade
  * Funcao: sortear um sinal de dados por quadro fisico, sem alterar
  *         diretamente o resultado da verificacao do receptor.
  * Parametros: fluxoDeBits = sinais a transmitir;
  * sinaisComProblema = posicoes a inverter;
  * porcentagemDeErro = probabilidade configurada.
  * Retorno: void.
  *********************************************************************/
  private void escolherProblemasViolacaoComParidade(
      int[] fluxoDeBits, boolean[] sinaisComProblema, int porcentagemDeErro) {
    Random sorteador = new Random();
    int inicio = 0;

    while (inicio + 5 <= fluxoDeBits.length) {
      // Dois sinais para abrir o quadro.
      if (fluxoDeBits[inicio] != 1 || fluxoDeBits[inicio + 1] != 1) {
        break;
      }

      int fim = inicio + 2;

      // Encontra o delimitador 11 de fechamento, sem confundi-lo
      // com os pares Manchester 01 e 10.
      while (fim + 1 < fluxoDeBits.length &&
          !(fluxoDeBits[fim] == 1 && fluxoDeBits[fim + 1] == 1)) {
        fim += 2;
      }

      if (fim + 2 >= fluxoDeBits.length) {
        break;
      }

      int paresDeDados = (fim - inicio - 2) / 2;

      if (paresDeDados > 0 && sorteador.nextInt(100) < porcentagemDeErro) {
        int sinal = inicio + 2 + sorteador.nextInt(paresDeDados) * 2;
        sinaisComProblema[sinal] = true;
      }

      // Dois sinais de fechamento e um bit de paridade.
      inicio = fim + 3;
    }
  } // Fim do metodo escolherProblemasViolacaoComParidade

  /*********************************************************************
  * Metodo: escolherProblemasViolacaoCamadaFisica
  * Funcao: aplicar a probabilidade de problema aos quadros
  *         delimitados pela violacao 11.
  *********************************************************************/
  private void escolherProblemasViolacaoCamadaFisica(int[] fluxoDeBits, boolean[] sinaisComProblema, int porcentagemDeErro) {
    List<int[]> quadros = new ArrayList<int[]>();

    boolean dentroDoQuadro = false;

    int indiceDoQuadro = 0;

    for (int i = 0; i + 1 < fluxoDeBits.length; i += 2) {
      boolean violacao = fluxoDeBits[i] == 1 && fluxoDeBits[i + 1] == 1;

      if (violacao) {
        if (!dentroDoQuadro) {
          indiceDoQuadro = i;
          dentroDoQuadro = true;
        }
        else {
          quadros.add(new int[] { indiceDoQuadro, i + 2 });
          dentroDoQuadro = false;
        }
      }
    }

    Random sorteador = new Random();

    for (int i = 0; i < quadros.size(); i++) {
      int sorteio = sorteador.nextInt(100);

      if (sorteio < porcentagemDeErro) {
        int inicio = quadros.get(i)[0];
        int fim = quadros.get(i)[1];
        int sinalEscolhido = inicio + sorteador.nextInt(fim - inicio);

        sinaisComProblema[sinalEscolhido] = true;
      }
    }
  } // Fim do metodo escolherProblemasViolacaoCamadaFisica

  /*********************************************************************
  * Metodo: lerByte
  * Funcao: transformar oito bits consecutivos em um valor inteiro.
  *********************************************************************/
  private int lerByte(int[] bits, int indiceInicial) { 
    int valor = 0;

    for (int i = 0; i < 8; i++) {
      valor = (valor << 1) | bits[indiceInicial + i];
    }

    return valor;
  } // Fim do metodo lerByte

  /*********************************************************************
  * Metodo: correspondeAFlag
  * Funcao: verificar se oito bits correspondem a FLAG informada.
  *********************************************************************/
  private boolean correspondeAFlag(int[] bits, int indiceInicial, int flag) {
    if (indiceInicial + 8 > bits.length) {
      return false;
    }

    for (int i = 0; i < 8; i++) {
      int bitDaFlag = (flag >>> (7 - i)) & 1;

      if (bits[indiceInicial + i] != bitDaFlag) {
        return false;
      }
    }

    return true;
  } // Fim do metodo correspondeAFlag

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
