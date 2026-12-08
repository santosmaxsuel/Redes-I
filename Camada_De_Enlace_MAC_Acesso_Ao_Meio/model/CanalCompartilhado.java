/*********************************************************************
* Autor............: Maxsuel Aparecido Lima Santos
* Matricula........: 202511587
* Inicio...........: 27/11/2026
* Ultima alteracao.: 08/12/2026
* Nome.............: CanalCompartilhado.java
* Funcao...........: Simular disputas pelo meio em tempo discreto.
*********************************************************************/
package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class CanalCompartilhado {
  public static final int ALOHA = 0, SLOTTED = 1, NAO_PERSISTENTE = 2, PERSISTENTE = 3, P_PERSISTENTE = 4, CSMA_CD = 5;
  private static final int DURACAO = 4;
  private static final int MAX_TENTATIVAS = 16;
  private static final int ESPERA_CONFIRMACAO = 4; // timeout MAC em ticks logicos
  private static final int LIMITE = 4096;
  private final Random random;

  private static class Estacao {
    final String nome;
    int proximo, fim = -1, tentativas;
    boolean colisao, concluida;
    Estacao(String nome, int chegada) { this.nome = nome; proximo = chegada; }
  }

  public static class Resultado {
    public final boolean sucesso;
    public final int tentativas, colisoes, escutasOcupadas, adiamentos, jams, ticks;
    public final String historico;

    Resultado(boolean sucesso, int tentativas, int colisoes, int escutasOcupadas, int adiamentos, int jams, int ticks, String historico) {
      this.sucesso = sucesso; this.tentativas = tentativas; this.colisoes = colisoes;
      this.escutasOcupadas = escutasOcupadas; this.adiamentos = adiamentos;
      this.jams = jams; this.ticks = ticks; this.historico = historico;
    }
  }

  /*********************************************************************
  * Metodo: CanalCompartilhado
  * Funcao: configurar o sorteador usado para chegadas e esperas.
  * Parametros: random = gerador de numeros pseudoaleatorios.
  * Retorno: construtor.
  *********************************************************************/
  public CanalCompartilhado(Random random) { 
    this.random = random; 
  }

  /*********************************************************************
  * Metodo: disputar
  * Funcao: executar a disputa entre a estacao principal e concorrentes.
  * Parametros: protocolo = algoritmo MAC; origem = estacao principal;
  *             chegadas = ticks de chegada dos quadros concorrentes.
  * Retorno: resultado da disputa e historico de eventos.
  *********************************************************************/
  public Resultado disputar(int protocolo, String origem, int[] chegadas) {
    if (protocolo < 0 || protocolo > 5) throw new IllegalArgumentException("MAC invalido");
    
    List<Estacao> estacoes = new ArrayList<>();
    Estacao principal = new Estacao(origem, 0);

    estacoes.add(principal);

    for (int i = 0; i < chegadas.length; i++) {
      if (chegadas[i] < 0) throw new IllegalArgumentException("Chegada invalida");
     
      estacoes.add(new Estacao("Host " + (char)('C' + i), chegadas[i]));
    }

    int colisoes = 0, ocupadas = 0, adiamentos = 0, jams = 0;
    StringBuilder log = new StringBuilder();
   
    for (int t = 0; t < LIMITE; t++) {
      // Termina transmissoes anteriores antes de avaliar novas partidas.
      for (Estacao e : estacoes) {
       
        if (e.fim != t) continue;
        e.fim = -1;
       
        if (!e.colisao) {
          e.concluida = true;
          registrar(log, t, e.nome + " concluiu sem colisao");
       
          if (e == principal) return new Resultado(true, e.tentativas, colisoes, ocupadas, adiamentos, jams, t, log.toString());
        } else if (e.tentativas >= MAX_TENTATIVAS) {
          e.concluida = true;
         
          if (e == principal) return new Resultado(false, e.tentativas, colisoes, ocupadas, adiamentos, jams, t, log.toString());
        } else {
          int espera;
         
          if (protocolo == CSMA_CD) {
            int k = Math.min(e.tentativas, 10);
            espera = random.nextInt(1 << k);
          } else {
            espera = 1 + random.nextInt(DURACAO * (1 << Math.min(e.tentativas, 5)));
          }
          // Fora do CD a origem so suspeita da perda pela ausencia de retorno.
          int esperaConfirmacao = protocolo == CSMA_CD ? 0 : ESPERA_CONFIRMACAO;
          e.proximo = t + esperaConfirmacao + espera;
       
          if (esperaConfirmacao > 0) registrar(log, t, e.nome + " sem confirmacao; timeout MAC de " + esperaConfirmacao + " ticks");
          registrar(log, t, e.nome + " backoff: " + espera + " ticks");
        }
      }

      boolean ocupado = false;
      for (Estacao e : estacoes) if (e.fim > t) ocupado = true;
     
      List<Estacao> iniciando = new ArrayList<>();
     
      for (Estacao e : estacoes) {
        if (e.concluida || e.fim >= 0 || e.proximo > t) continue;
        if (protocolo == SLOTTED && t % DURACAO != 0) continue;
        if (protocolo >= NAO_PERSISTENTE && ocupado) {
          ocupadas++;

          if (protocolo == NAO_PERSISTENTE) {
            int espera = 1 + random.nextInt(DURACAO * 2);
            e.proximo = t + espera;
            registrar(log, t, e.nome + " ocupado; nova escuta em " + espera);
          } else {
            e.proximo = t + 1;
            registrar(log, t, e.nome + " ocupado; aguarda");
          }

          continue;
        }
        if (protocolo == P_PERSISTENTE && random.nextDouble() >= 0.5) {
          adiamentos++;
          e.proximo = t + 1;
          registrar(log, t, e.nome + " adiou (1-p)");
          
          continue;
        }
        iniciando.add(e);
      }
      for (Estacao e : iniciando) {
        e.tentativas++;
        e.colisao = false;
        e.fim = t + DURACAO;

        registrar(log, t, e.nome + " iniciou (tentativa " + e.tentativas + ")");
      }
      if (!iniciando.isEmpty()) {
        List<Estacao> ativas = new ArrayList<>();
      
        for (Estacao e : estacoes) if (e.fim > t) ativas.add(e);
       
        if (ativas.size() > 1) {
          colisoes++;
          registrar(log, t, "COLISAO: " + ativas.size() + " emissores sobrepostos");
        
          for (Estacao e : ativas) {
            e.colisao = true;
            if (protocolo == CSMA_CD) e.fim = Math.min(e.fim, t + 2);
          }
          if (protocolo == CSMA_CD) {
            jams++;
            registrar(log, t, "CSMA/CD: deteccao, JAM e interrupcao antecipada");
          }
        }
      }
    }
    return new Resultado(false, principal.tentativas, colisoes, ocupadas, adiamentos, jams, LIMITE, log.toString());
  } // Fim do metodo disputar

  /*********************************************************************
  * Metodo: registrar
  * Funcao: acrescentar um evento ao historico limitado da disputa.
  * Parametros: log = historico; t = tick; texto = evento.
  * Retorno: void.
  *********************************************************************/
  private void registrar(StringBuilder log, int t, String texto) {
    if (log.length() < 14000) log.append("t=").append(t).append(" | ").append(texto).append('\n');
  } // Fim do metodo registrar
} // Fim da classe CanalCompartilhado
