package demo.desk;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import java.net.URI;
import java.net.http.*;
@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT,properties="spring.datasource.url=jdbc:h2:mem:desk;DB_CLOSE_DELAY=-1")
class DeskIntegrationTest {
 @LocalServerPort int port;
 HttpResponse<String> send(String method,String path,String body) throws Exception {
  var req=HttpRequest.newBuilder(URI.create("http://localhost:"+port+"/api"+path)).header("Content-Type","application/json")
   .method(method,body==null?HttpRequest.BodyPublishers.noBody():HttpRequest.BodyPublishers.ofString(body)).build();
  return HttpClient.newHttpClient().send(req,HttpResponse.BodyHandlers.ofString());
 }
 String input(String title,String stage,String ref,int amount,int target){return """
 {"title":"%s","owner":"Example team","category":"Reference mismatch","stage":"%s","context":"%s","due":"2027-03-02","notes":"The reviewer compared the source and documented the result.","amount":%d,"target":%d}
 """.formatted(title,stage,ref,amount,target);}
 @Test void healthSearchAndStage() throws Exception {
  assertEquals(200,send("GET","/health",null).statusCode());
  assertTrue(send("GET","/records?q=Branch",null).body().contains("Branch order reference check"));
  assertEquals("[]",send("GET","/records?q=not-there",null).body());
  var filtered=send("GET","/records?stage=Replayed",null).body();
  assertTrue(filtered.contains("Missing supply field replay"));
  assertFalse(filtered.contains("Branch order reference check"));
 }
 @Test void createAndFindUniqueRecord() throws Exception {
  var draft=input("Unique evidence record","Logged","REPLAY-27",2,3);
  assertEquals(201,send("POST","/records",draft).statusCode());
  assertEquals(409,send("POST","/records",draft).statusCode());
  assertTrue(send("GET","/records?q=unique",null).body().contains("Unique evidence record"));
 }
 @Test void validateAndUpdate() throws Exception {
  var blocked=send("POST","/records",input("Ineligible","Replayed","REPLAY-28",2,3));
  assertEquals(400,blocked.statusCode());
  assertTrue(blocked.body().contains("Every planned check must pass before closing the replay."));
  assertEquals(400,send("POST","/records","{}").statusCode());
  assertEquals(400,send("POST","/records",input("Bad count","Logged","REPLAY-28",31,3)).statusCode());
  assertEquals(400,send("POST","/records",input("Above source","Logged","REPLAY-28",4,3)).statusCode());
  var closed=input("Revised record","Replayed","REPLAY-18",3,3);
  assertEquals(404,send("PUT","/records/missing",closed).statusCode());
  assertEquals(200,send("PUT","/records/2",closed).statusCode());
  assertTrue(send("GET","/records?q=revised",null).body().contains("Revised record"));
 }
}
