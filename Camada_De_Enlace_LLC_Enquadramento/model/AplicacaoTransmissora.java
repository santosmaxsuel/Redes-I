/*********************************************************************
* Autor............: Maxsuel Aparecido Lima Santos
* Matricula........: 202511587
* Inicio...........: 28/08/2026
* Ultima alteracao.: 29/08/2026
* Nome.............: AplicacaoTransmissora.java
* Funcao...........: Simular o funcionamento da aplicacao transmissora.
*********************************************************************/

package model;

public class AplicacaoTransmissora {

  /*********************************************************************
  * Metodo: aplicacaoTransmissora
  * Funcao: receber a mensagem enviada pelo usuario e iniciar a transmissao.
  * Parametros: mensagem = mensagem digitada pelo usuario.
  * Retorno: void.
  *********************************************************************/
  public void aplicacaoTransmissora(String mensagem) {
    CamadaAplicacaoTransmissora camadaAplicacaoTransmissora = new CamadaAplicacaoTransmissora();

    camadaAplicacaoTransmissora.camadaAplicacaoTransmissora(mensagem);
  } // Fim do metodo aplicacaoTransmissora

} // Fim da classe AplicacaoTransmissora
