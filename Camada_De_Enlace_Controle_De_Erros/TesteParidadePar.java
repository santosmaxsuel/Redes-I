import model.CamadaEnlaceDadosTransmissora;

public class TesteParidadePar {

  public static void main(String[] args) {
    CamadaEnlaceDadosTransmissora transmissora = new CamadaEnlaceDadosTransmissora();

    int[] quadro = {0xB0000000};

    transmissora.camadaEnlaceDadosTransmissoraControleDeErroBitParidadePar(quadro);

    int[] resultado = transmissora.getQuadroComControleDeErro();

    int bitDeParidade = (resultado[1] >>> 31) & 1;

    System.out.println("Bit de paridade: " + bitDeParidade);
    System.out.println("Inteiros do quadro: " + resultado.length);
    System.out.println("Quantidade de bits: " + transmissora.getQuantidadeDeBitsComControleDeErro());
  }
}