package demo;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
class BankTest {
 @Test void scenarios(){Bank b=new Bank();String n="4123456789012345";assertEquals("SUCCESS",b.process(new Bank.Request(n,"1234",new BigDecimal("200"),"withdraw")).status());assertEquals("SUCCESS",b.process(new Bank.Request(n,"1234",new BigDecimal("50"),"topup")).status());assertEquals(new BigDecimal("850.00"),b.balance(n));assertEquals("Invalid PIN",b.process(new Bank.Request(n,"bad",BigDecimal.ONE,"withdraw")).reason());assertEquals("Invalid card",b.process(new Bank.Request("4333333333333333","1234",BigDecimal.ONE,"withdraw")).reason());assertEquals("Insufficient balance",b.process(new Bank.Request(n,"1234",new BigDecimal("900"),"withdraw")).reason());assertEquals("Card range not supported",Bank.validate(new Bank.Request("5555555555555555","1234",BigDecimal.ONE,"withdraw")));assertEquals("Invalid amount",Bank.validate(new Bank.Request(n,"1234",BigDecimal.ONE.negate(),"withdraw")));assertEquals(4,b.entries(n).size());assertEquals(5,b.entries(null).size());assertTrue(b.entries("4222222222222222").isEmpty());}
}
