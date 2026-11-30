package demo.desk;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import java.time.LocalDate;
@SpringBootApplication
public class DeskApplication {
 public static void main(String[] args) { SpringApplication.run(DeskApplication.class,args); }
 @Bean CommandLineRunner seed(DeskRepository repo) {
  return args -> { if (repo.all().isEmpty()) {
  repo.insert("1",new DeskRecord.Input("Branch order reference check","Branch billing","Reference mismatch","Logged","REPLAY-17",LocalDate.now().plusDays(2),"Compare the sample with the approved purchase reference.",1,3));
  repo.insert("2",new DeskRecord.Input("Wholesale routing sample","Wholesale billing","Routing detail","In replay","REPLAY-18",LocalDate.now().plusDays(6),"Use the test partner identifier from the billing fixture.",2,4));
  repo.insert("3",new DeskRecord.Input("Missing supply field replay","Finance review","Missing field","Replayed","REPLAY-19",LocalDate.now().plusDays(10),"All three fixture checks passed after fixing the missing sample field.",3,3));
  repo.insert("4",new DeskRecord.Input("Services reference retest","Services desk","Reference mismatch","Logged","REPLAY-21",LocalDate.now().plusDays(14),"Check the sample order against its matching line reference.",1,2));
  repo.insert("5",new DeskRecord.Input("North desk route identifier","North dispatch","Routing detail","In replay","REPLAY-22",LocalDate.now().plusDays(18),"One routing check still fails with the original example.",2,3));
  repo.insert("6",new DeskRecord.Input("Sample delivery date repair","Billing assurance","Missing field","Replayed","REPLAY-23",LocalDate.now().plusDays(22),"Verified the revised fixture contains the sample delivery date.",4,4));
  }};
 }
}
