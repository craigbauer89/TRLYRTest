package com.mioestore.truelayer_test;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import com.truelayer.java.ClientCredentials;
import com.truelayer.java.Environment;
import com.truelayer.java.SigningOptions;
import com.truelayer.java.TrueLayerClient;
import com.truelayer.java.entities.CurrencyCode;
import com.truelayer.java.entities.ProviderFilter;
import com.truelayer.java.entities.User;
import com.truelayer.java.http.entities.ApiResponse;
import com.truelayer.java.payments.entities.beneficiary.Beneficiary;
import com.truelayer.java.mandates.entities.beneficiary.MerchantAccount;
import com.truelayer.java.payments.entities.CountryCode;
import com.truelayer.java.payments.entities.CreatePaymentRequest;
import com.truelayer.java.payments.entities.CreatePaymentResponse;
import com.truelayer.java.payments.entities.CustomerSegment;
import com.truelayer.java.payments.entities.ReleaseChannel;
import com.truelayer.java.payments.entities.paymentmethod.PaymentMethod;
import com.truelayer.java.payments.entities.providerselection.ProviderSelection;
/**
 * Hello world!
 */

@SpringBootApplication
public class App {
    public App() throws IOException {
    }
    
    //changed mac private key and mac kid

    //reflecting the windows change heres

    public static void main(String[] args) throws ExecutionException, InterruptedException, IOException {
        SpringApplication.run(App.class, args);

    //UW3L81DT7XAWGJGA9EKLMNUP

    TrueLayerClient client = TrueLayerClient.New()
            .environment(Environment.sandbox()) // optional: to use TL sandbox environment
            .withHttpLogs() // optional: logs HTTP traces to stdout
            .clientCredentials(
                    ClientCredentials.builder()
                            .clientId("sandbox-interview-640921")
                            .clientSecret("14606d09-8e5f-4201-af29-70e848c11b06").build())
            .signingOptions(
                    SigningOptions.builder()
                            .keyId("efc25f91-9ff6-44e8-ab52-85e66fab8937")
                            .privateKey(Files.readAllBytes(Path.of("/Users/craigbauer/ecc-keys/ec512-private-key.pem")))
                            .build())
            .build();

// build the payment request object
CreatePaymentRequest paymentRequest = CreatePaymentRequest.builder()
        .amountInMinor(101)
        .currency(CurrencyCode.EUR
        )
        .paymentMethod(PaymentMethod.bankTransfer()
                .providerSelection(ProviderSelection.userSelected()
                        .filter(ProviderFilter.builder()
                                .countries(Collections.singletonList(CountryCode.GB))
                                .releaseChannel(ReleaseChannel.GENERAL_AVAILABILITY)
                                .customerSegments(Collections.singletonList(CustomerSegment.RETAIL))
                                .providerIds(Collections.singletonList("mock-payments-gb-redirect"))
                                .build())
                        .build())
                .beneficiary(Beneficiary.merchantAccount()
                        .merchantAccountId("09e654c3-7399-8f4a-4c29-bc83d0a64ebd")
                        .build())
                .build())
        .user(User.builder()
                .name("Andrea")
                .email("craigbauer89@gmail.com")
                .build())
        .build();

// fire the request
CompletableFuture<ApiResponse<CreatePaymentResponse>> paymentResponse = client
        .payments()
        .createPayment(paymentRequest);

// wait for the response
ApiResponse<CreatePaymentResponse> payment = paymentResponse.get();
System.out.println(payment);

}

}