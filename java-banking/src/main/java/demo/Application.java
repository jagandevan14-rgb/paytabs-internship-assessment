package demo;
import org.springframework.boot.*;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import jakarta.servlet.http.HttpSession;
import java.util.*;

@SpringBootApplication
public class Application {
 public static void main(String[] args){SpringApplication.run(Application.class,args);}
 @Bean Bank bank(){return new Bank();}
}
@RestController @Profile("core")
class Core {
 private final Bank bank; Core(Bank bank){this.bank=bank;}
 private void check(String secret){String expected=System.getenv("BANK_INTERNAL_KEY");if(expected==null||expected.isBlank()||!expected.equals(secret))throw new org.springframework.web.server.ResponseStatusException(HttpStatus.FORBIDDEN);}
 @PostMapping("/process") Bank.Result process(@RequestHeader("X-Internal-Key") String key,@RequestBody Bank.Request r){check(key);return bank.process(r);}
 @PostMapping("/reject") Bank.Result reject(@RequestHeader("X-Internal-Key") String key,@RequestBody Bank.Request r){check(key);return bank.decline(r,Bank.validate(r)==null?"Rejected":Bank.validate(r));}
 @PostMapping("/authenticate") boolean auth(@RequestHeader("X-Internal-Key") String key,@RequestBody Map<String,String> r){check(key);return bank.authenticate(r.get("card"),r.get("pin"));}
 @GetMapping("/history") Object history(@RequestHeader("X-Internal-Key") String key,@RequestParam(required=false) String card){check(key);return bank.entries(card);}
 @GetMapping("/balance") Object balance(@RequestHeader("X-Internal-Key") String key,@RequestParam String card){check(key);return bank.balance(card);}
}
@Controller @Profile("gateway")
class Gateway {
 private final RestClient core;
 Gateway(){String key=System.getenv("BANK_INTERNAL_KEY");if(key==null||key.isBlank())throw new IllegalStateException("Set BANK_INTERNAL_KEY");core=RestClient.builder().baseUrl("http://127.0.0.1:8082").defaultHeader("X-Internal-Key",key).build();}
 @PostMapping("/transaction") @ResponseBody Bank.Result transaction(@RequestBody Bank.Request r){return core.post().uri(Bank.validate(r)==null?"/process":"/reject").body(r).retrieve().body(Bank.Result.class);}
 @GetMapping("/") String home(HttpSession s,Model m){String role=(String)s.getAttribute("role");if(role==null)return "login";String card=(String)s.getAttribute("card");m.addAttribute("role",role);m.addAttribute("lastResult",s.getAttribute("lastResult"));s.removeAttribute("lastResult");m.addAttribute("csrf",s.getAttribute("csrf"));m.addAttribute("history",core.get().uri(b-> {b.path("/history");if(card!=null)b.queryParam("card",card);return b.build();}).retrieve().body(List.class));if(card!=null)m.addAttribute("balance",core.get().uri(b->b.path("/balance").queryParam("card",card).build()).retrieve().body(java.math.BigDecimal.class));return "dashboard";}
 @PostMapping("/signin") String signin(@RequestParam String user,@RequestParam String pin,jakarta.servlet.http.HttpServletRequest req,Model m){String password=System.getenv("BANK_ADMIN_PASSWORD");boolean admin=user.equals("admin")&&password!=null&&!password.isBlank()&&password.equals(pin);boolean customer=!user.equals("admin")&&Boolean.TRUE.equals(core.post().uri("/authenticate").body(Map.of("card",user,"pin",pin)).retrieve().body(Boolean.class));if(!admin&&!customer){m.addAttribute("error","Invalid credentials");return "login";}req.getSession().invalidate();HttpSession s=req.getSession(true);s.setAttribute("role",admin?"ADMIN":"CUSTOMER");if(customer)s.setAttribute("card",user);s.setAttribute("csrf",UUID.randomUUID().toString());return "redirect:/";}
 private void csrf(HttpSession s,String token){if(!Objects.equals(s.getAttribute("csrf"),token)||s.getAttribute("csrf")==null)throw new org.springframework.web.server.ResponseStatusException(HttpStatus.FORBIDDEN);}
 @PostMapping("/topup") String topup(@RequestParam String pin,@RequestParam java.math.BigDecimal amount,@RequestParam String csrf,HttpSession s,Model m){csrf(s,csrf);if(!"CUSTOMER".equals(s.getAttribute("role")))throw new org.springframework.web.server.ResponseStatusException(HttpStatus.FORBIDDEN);Bank.Result result=transaction(new Bank.Request((String)s.getAttribute("card"),pin,amount,"topup"));s.setAttribute("lastResult",result.reason());return "redirect:/";}
 @PostMapping("/logout") String logout(@RequestParam String csrf,HttpSession s){csrf(s,csrf);s.invalidate();return "redirect:/";}
}
