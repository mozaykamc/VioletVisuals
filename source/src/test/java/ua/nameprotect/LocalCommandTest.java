package ua.nameprotect;

import static ua.nameprotect.LocalCommand.Action.*;

public final class LocalCommandTest {
  private static int checks;

  private static void eq(Object actual, Object expected) {
    checks++;
    if (!java.util.Objects.equals(actual, expected))
      throw new AssertionError(actual + " != " + expected);
  }

  public static void main(String[] args) {
    eq(LocalCommand.parse("/nameprotect").action(), MENU);
    eq(LocalCommand.parse("/nameprotect Bob").action(), SET);
    eq(LocalCommand.parse("/nameprotect Bob").value(), "Bob");
    eq(LocalCommand.parse("/NAMEPROTECT set New Nick").value(), "New Nick");
    eq(LocalCommand.parse("/nameprotect on").action(), ON);
    eq(LocalCommand.parse("/nameprotect OFF").action(), OFF);
    eq(LocalCommand.parse("/nameprotect toggle").action(), TOGGLE);
    eq(LocalCommand.parse("/nameprotect reset").action(), RESET);
    eq(LocalCommand.parse("/nameprotect status").action(), STATUS);
    eq(LocalCommand.parse("/nameprotect set").action(), BAD);
    eq(LocalCommand.parse("/nameprotectors"), null);
    eq(LocalCommand.parse("/say /nameprotect"), null);
    eq(LocalCommand.parse("nameprotect hi"), null);
    System.out.println("Passed " + checks + " local command routing checks.");
  }
}
