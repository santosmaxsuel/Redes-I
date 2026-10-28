import model.CamadaEnlaceDadosReceptora;

public class TesteReceptor {

  public static void main(String[] args) {
    CamadaEnlaceDadosReceptora receptora = new CamadaEnlaceDadosReceptora();

    // Teste 1: Paridade par, sem erro.
    int[] quadroPar = {0xB0000000, 0x80000000};

    receptora.camadaEnlaceDadosReceptoraControleDeErroBitDeParidadePar(quadroPar);

    System.out.println("Paridade par sem erro: " + receptora.isErroDetectado());

    // Teste 2: Inverter um bit dos dados.
    quadroPar[0] ^= (1 << 31);

    receptora.camadaEnlaceDadosReceptoraControleDeErroBitDeParidadePar(quadroPar);

    System.out.println("Paridade par com erro: " + receptora.isErroDetectado());

    // Teste 3: Paridade impar, sem erro.
    int[] quadroImpar = {0xA0000000, 0x80000000};

    receptora.camadaEnlaceDadosReceptoraControleDeErroBitDeParidadeImpar(quadroImpar);

    System.out.println("Paridade impar sem erro: " + receptora.isErroDetectado());

    // Teste 4: Inverter um bit dos dados.
    quadroImpar[0] ^= (1 << 31);

    receptora.camadaEnlaceDadosReceptoraControleDeErroBitDeParidadeImpar(quadroImpar);

    System.out.println("Paridade impar com erro: " + receptora.isErroDetectado());
  }
}
