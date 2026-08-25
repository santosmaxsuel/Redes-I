import java.util.Scanner;

public class BitShift {
  public static void main(String[] args) {
    int choice = 0, input = 0, result = 0;
    Scanner scan = new Scanner(System.in);

    while (true) {
      System.out.println("\n\nPlease choose the shift operation: ");
      System.out.println("1 - Left Shift (<<)");
      System.out.println("2 - Signed Right Shift (>>)");
      System.out.println("3 - Unsigned Right Shift (>>>)");
      System.out.println("4 - Exit");
      choice = scan.nextInt();

      // Realiza a operação de deslocamento
      switch (choice) {
        case 1: // <<
          System.out.println("Please enter an integer to shift: ");
          input = scan.nextInt();
          result = input << 1; // Desloca para a esquerda uma posição
          System.out.printf("\n%d << 1 = %d", input, result);
          break;
        case 2: // >>
          System.out.println("Please enter an integer to shift: ");
          input = scan.nextInt();
          result = input >> 1; // Desloca para a direita com sinal uma posição
          System.out.printf("\n%d >> 1 = %d", input, result);
          break;
        case 3: // >>>
          System.out.println("Please enter an integer to shift: ");
          input = scan.nextInt();
          result = input >>> 1; // Desloca para a direita sem sinal uma posição
          System.out.printf("\n%d >>> 1 = %d", input, result);
          break;
        case 4: default:
          System.exit(0);
      }

      BitRepresentation.display(input);
      BitRepresentation.display(result);
    }
  }
}
