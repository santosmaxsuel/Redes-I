import model.CamadaEnlaceDadosTransmissora;

public class TesteParidadeImpar {

  public static void main(String[] args) {
    CamadaEnlaceDadosTransmissora transmissora = new CamadaEnlaceDadosTransmissora();

    // 1011 seguido de 28 zeros: tres bits iguais a 1.
    int[] quadro = {0xB0000000};

    transmissora.camadaEnlaceDadosTransmissoraControleDeErroBitParidadeImpar(quadro);

    int[] resultado = transmissora.getQuadroComControleDeErro();

    int bitDeParidade = (resultado[quadro.length] >>> 31) & 1;

    System.out.println("Bit de paridade impar: " + bitDeParidade);
  }
}
