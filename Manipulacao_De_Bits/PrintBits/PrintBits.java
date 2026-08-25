import java.util.Scanner;

public class PrintBits {
  public static void main(String[] args) {
    Scanner scanner = new Scanner(System.in);
    System.out.println("Please, enter an integer: ");
    int input = scanner.nextInt();

    System.out.println("\nThe integer in bits is: ");

    int displayMask = 1 << 31; // 10000000 00000000 00000000 00000000

    for (int bit = 1; bit <= 32; bit++) {
      System.out.print((input & displayMask) == 0 ? '0' : '1');
      input <<= 1; // input = input << 1;

      if (bit % 8 == 0)
        System.out.print(' ');
    }

    scanner.close(); 
  }
}
