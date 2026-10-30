import model.CamadaEnlaceDadosReceptora;

public class TesteCRCReceptor {

  public static void main(String[] args) {
    CamadaEnlaceDadosReceptora receptora = new CamadaEnlaceDadosReceptora();

    // Quadro ABC e seu CRC-32 correto.
    int[] quadro = {
      0x04414243,
      0xD37765AF
    };

    // Teste 1: quadro sem erro.
    receptora.camadaEnlaceDadosReceptoraControleDeErroCRC(quadro);

    System.out.println("Erro detectado: " + receptora.isErroDetectado());

    // Teste 2: inverte um bit dos dados.
    quadro[0] ^= (1 << 24);

    receptora.camadaEnlaceDadosReceptoraControleDeErroCRC(quadro);

    System.out.println("Erro detectado: " +
        receptora.isErroDetectado());
  }
}
