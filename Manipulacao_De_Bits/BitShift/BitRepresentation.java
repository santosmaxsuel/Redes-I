public class BitRepresentation {
  public static void display(int value) {
    System.out.printf("\nBit representation of %d is: \n", value);

    int displayMask = 1 << 31; // 10000000 00000000 00000000 00000000

    for (int bit = 1; bit <= 32; bit++) {
      System.out.print((value & displayMask) == 0 ? '0' : '1');
      value <<= 1; // value = value << 1;

      if (bit % 8 == 0)
        System.out.print(' ');
    }
  }
}
