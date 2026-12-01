package demo;
import java.math.BigDecimal;
import java.security.*;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.*;

public class Bank {
 public record Request(String card_number,String pin,BigDecimal amount,String type) {}
 public record Entry(String id,String card,String type,BigDecimal amount,String status,String reason,String timestamp) {}
 public record Result(String status,String reason,BigDecimal balance) {}
 private record Card(byte[] hash,BigDecimal balance) {}
 private final Map<String,Card> cards=new HashMap<>();
 private final List<Entry> history=new ArrayList<>();
 private final byte[] key=new byte[32];
 public Bank(){new SecureRandom().nextBytes(key); seed("4123456789012345","1234");seed("4222222222222222","5678");}
 private void seed(String number,String pin){cards.put(token(number),new Card(hash(pin),new BigDecimal("1000.00")));}
 static byte[] hash(String value){try{return MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));}catch(Exception e){throw new IllegalStateException(e);}}
 private String token(String number){try{Mac mac=Mac.getInstance("HmacSHA256");mac.init(new SecretKeySpec(key,"HmacSHA256"));return HexFormat.of().formatHex(mac.doFinal(number.getBytes(StandardCharsets.UTF_8)));}catch(Exception e){throw new IllegalStateException(e);}}
 static String validate(Request r){if(r==null||r.card_number()==null||!r.card_number().matches("[0-9]{16}")||r.pin()==null||r.pin().isBlank()||r.amount()==null||r.type()==null)return "Missing or invalid fields";if(r.amount().signum()<=0||r.amount().scale()>2||r.amount().compareTo(new BigDecimal("1000000000"))>0)return "Invalid amount";if(!Set.of("withdraw","topup").contains(r.type()))return "Invalid type";if(!r.card_number().startsWith("4"))return "Card range not supported";return null;}
 synchronized boolean authenticate(String n,String p){if(n==null||p==null)return false;Card c=cards.get(token(n));return c!=null&&MessageDigest.isEqual(c.hash(),hash(p));}
 synchronized Result process(Request r){String reason=validate(r);if(reason!=null)return decline(r,reason);String id=token(r.card_number());Card c=cards.get(id);if(c==null)return decline(r,"Invalid card");if(!authenticate(r.card_number(),r.pin()))return decline(r,"Invalid PIN");if(r.type().equals("withdraw")&&c.balance().compareTo(r.amount())<0)return decline(r,"Insufficient balance");BigDecimal b=r.type().equals("withdraw")?c.balance().subtract(r.amount()):c.balance().add(r.amount());cards.put(id,new Card(c.hash(),b));log(r,"SUCCESS","Approved");return new Result("SUCCESS","Approved",b);}
 synchronized Result decline(Request r,String reason){log(r,"FAILED",reason);return new Result("FAILED",reason,null);}
 private void log(Request r,String status,String reason){String n=r==null?null:r.card_number();String masked=n!=null&&n.matches("[0-9]{16}")?"************"+n.substring(12):"invalid";String id=n==null?"":token(n);history.add(new Entry(UUID.randomUUID().toString(),id+":"+masked,r!=null&&Set.of("withdraw","topup").contains(Objects.toString(r.type(),""))?r.type():"invalid",r==null?null:r.amount(),status,reason,Instant.now().toString()));}
 synchronized BigDecimal balance(String n){return cards.get(token(n)).balance();}
 synchronized List<Entry> entries(String n){String prefix=n==null?null:token(n)+":";return history.stream().filter(e->prefix==null||e.card().startsWith(prefix)).map(e->new Entry(e.id(),e.card().substring(e.card().indexOf(':')+1),e.type(),e.amount(),e.status(),e.reason(),e.timestamp())).toList();}
}
